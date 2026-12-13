package ro.p55.gdpr.erasure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static ro.p55.gdpr.erasure.ErasureFixtures.PERSON_B;
import static ro.p55.gdpr.erasure.ErasureFixtures.PLAN_DATE;
import static ro.p55.gdpr.erasure.ErasureFixtures.REQUESTER;
import static ro.p55.gdpr.erasure.ErasureFixtures.TEST_DATA;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import ro.p55.gdpr.erasure.ErasurePlan.Outcome;
import ro.p55.gdpr.erasure.ErasurePlan.Reason;
import ro.p55.gdpr.erasure.ErasurePlan.Step;
import ro.p55.gdpr.erasure.RetentionRule.Action;

/** The erasure planner on invented fixtures (see {@link ErasureFixtures}: TEST DATA). */
class ErasurePlannerTest {

	private static ErasurePlan planForRequester() {
		return ErasurePlanner.plan(ErasureFixtures.rules(), ErasureFixtures.store().find(REQUESTER), PLAN_DATE);
	}

	private static Step step(ErasurePlan plan, String system, String recordRef) {
		return plan.steps(system)
			.stream()
			.filter(s -> s.recordRef().equals(recordRef))
			.findFirst()
			.orElseThrow(() -> new AssertionError("no step for " + system + "/" + recordRef));
	}

	private static FoundRecord solo(String system, String ref, String category, LocalDate recordedOn) {
		return new FoundRecord(system, ref, category, recordedOn,
				List.of(new FoundRecord.Party(ref + "-part", true, List.of("name"))));
	}

	@Test
	void deletesWhatHasNoRetention() {
		ErasurePlan plan = planForRequester();

		assertThat(step(plan, "crm", "A-1").outcome()).isEqualTo(Outcome.DELETE);
		assertThat(step(plan, "crm", "N-1").outcome()).isEqualTo(Outcome.DELETE);
		assertThat(step(plan, "mailer", "SUB-1").outcome()).isEqualTo(Outcome.DELETE);
		assertThat(step(plan, "crm", "A-1").anonymize()).isEmpty();
		assertThat(step(plan, "crm", "A-1").reason()).isNull();
	}

	@Test
	void keepsInvoicesWithReasonAndDate() {
		ErasurePlan plan = planForRequester();

		for (String ref : List.of("INV-2024-001", "INV-2024-002", "INV-2024-003")) {
			Step step = step(plan, "billing", ref);
			assertThat(step.outcome()).isEqualTo(Outcome.KEEP);
			assertThat(step.reason().kind()).isEqualTo(Reason.Kind.LEGAL_RETENTION);
			assertThat(step.reason().legalBasis()).isEqualTo("TEST DATA: păstrarea documentelor contabile");
		}
		assertThat(step(plan, "billing", "INV-2024-001").reason().keptUntil()).isEqualTo(LocalDate.of(2034, 1, 15));
	}

	/** Q-022, provisional: the last day of the period is still kept; deletion starts the day after. */
	@ParameterizedTest
	@CsvSource({ "2026-12-12, KEEP", "2026-12-13, KEEP", "2026-12-14, DELETE" })
	void retentionBoundary(LocalDate planDate, Outcome expected) {
		RetentionRule invoices = ErasureFixtures.rules()
			.stream()
			.filter(r -> r.dataCategory().equals("invoice"))
			.findFirst()
			.orElseThrow();
		FoundRecord invoice = solo("billing", "INV-B", "invoice", LocalDate.of(2016, 12, 13));

		ErasurePlan plan = ErasurePlanner.plan(List.of(invoices), List.of(invoice), planDate);

		assertThat(step(plan, "billing", "INV-B").outcome()).isEqualTo(expected);
	}

	@ParameterizedTest
	@CsvSource({ "2026-02-27, KEEP", "2026-02-28, KEEP", "2026-03-01, DELETE" })
	void retentionBoundaryOnLeapDay(LocalDate planDate, Outcome expected) {
		RetentionRule invoices = new RetentionRule("billing", "invoice", Action.RETAIN, 10, null, "TEST DATA: basis",
				TEST_DATA);
		FoundRecord invoice = solo("billing", "INV-LEAP", "invoice", LocalDate.of(2016, 2, 29));

		ErasurePlan plan = ErasurePlanner.plan(List.of(invoices), List.of(invoice), planDate);

		assertThat(step(plan, "billing", "INV-LEAP").outcome()).isEqualTo(expected);
	}

	@Test
	void expiredSoloRecordIsDeleted() {
		assertThat(step(planForRequester(), "billing", "INV-2015-007").outcome()).isEqualTo(Outcome.DELETE);
	}

	@Test
	void expiredSharedRecordIsAnonymizedNotDeleted() {
		Step step = step(planForRequester(), "billing", "INV-2016-003");

		assertThat(step.outcome()).isEqualTo(Outcome.ANONYMIZE);
		assertThat(step.anonymize()).extracting(FoundRecord.Party::partyRef).containsExactly("inv3-payer");
	}

	@Test
	void sharedOrderAnonymizedOnlyForRequester() {
		Step step = step(planForRequester(), "shop", "ORD-1");

		assertThat(step.outcome()).isEqualTo(Outcome.ANONYMIZE);
		assertThat(step.anonymize()).singleElement().satisfies(part -> {
			assertThat(part.partyRef()).isEqualTo("ord1-recipient-1");
			assertThat(part.fields()).containsExactly("recipient_1_name", "recipient_1_address", "recipient_1_phone");
		});
	}

	@Test
	void planNeverTouchesTheOtherPerson() {
		ErasurePlan plan = planForRequester();
		List<Step> steps = plan.stepsBySystem().values().stream().flatMap(List::stream).toList();

		assertThat(steps).flatExtracting(Step::anonymize)
			.allSatisfy(part -> assertThat(part.requester()).isTrue())
			.extracting(FoundRecord.Party::partyRef)
			.doesNotContain("ord1-recipient-2", "inv3-cobuyer", PERSON_B + "-part");
		assertThat(steps).flatExtracting(Step::anonymize)
			.flatExtracting(FoundRecord.Party::fields)
			.doesNotContain("recipient_2_name", "recipient_2_address", "cobuyer_name");
		assertThat(steps).extracting(Step::recordRef).doesNotContain("A-2");
		assertThat(steps).filteredOn(s -> s.outcome() == Outcome.DELETE)
			.extracting(Step::recordRef)
			.doesNotContain("ORD-1", "INV-2016-003");
	}

	@Test
	void anonymizeRule() {
		Step step = step(planForRequester(), "web", "H-1");

		assertThat(step.outcome()).isEqualTo(Outcome.ANONYMIZE);
		assertThat(step.anonymize()).extracting(FoundRecord.Party::partyRef)
			.containsExactly(REQUESTER + "-part");
	}

	@Test
	void conditionalRetentionIsKeptWithReason() {
		Step step = step(planForRequester(), "crm", "K-1");

		assertThat(step.outcome()).isEqualTo(Outcome.KEEP);
		assertThat(step.reason().kind()).isEqualTo(Reason.Kind.CONDITION);
		assertThat(step.reason().condition()).isEqualTo("contract în derulare");
		assertThat(step.reason().legalBasis()).isEqualTo("TEST DATA: executarea contractului");
	}

	@Test
	void missingRuleIsKeptAndFlagged() {
		List<FoundRecord> found = new ArrayList<>(ErasureFixtures.store().find(REQUESTER));
		found.add(solo("crm", "X-1", "call_recording", LocalDate.of(2025, 1, 1)));

		ErasurePlan plan = ErasurePlanner.plan(ErasureFixtures.rules(), found, PLAN_DATE);

		Step step = step(plan, "crm", "X-1");
		assertThat(step.outcome()).isEqualTo(Outcome.KEEP);
		assertThat(step.reason().kind()).isEqualTo(Reason.Kind.NO_RULE);
		assertThat(plan.needsDecision()).isTrue();
		assertThat(planForRequester().needsDecision()).isFalse();
	}

	@Test
	void secondRunHasNothingToErase() {
		ErasureFixtures.Store store = ErasureFixtures.store();
		List<FoundRecord> personBBefore = store.find(PERSON_B);
		ErasurePlan first = ErasurePlanner.plan(ErasureFixtures.rules(), store.find(REQUESTER), PLAN_DATE);
		assertThat(first.nothingToErase()).isFalse();

		store.apply(first);
		String afterOnce = store.snapshot();
		ErasurePlan second = ErasurePlanner.plan(ErasureFixtures.rules(), store.find(REQUESTER), PLAN_DATE);

		assertThat(second.nothingToErase()).isTrue();
		List<Step> keptFirst = first.stepsBySystem()
			.values()
			.stream()
			.flatMap(List::stream)
			.filter(s -> s.outcome() == Outcome.KEEP)
			.toList();
		assertThat(second.stepsBySystem().values().stream().flatMap(List::stream).toList())
			.containsExactlyElementsOf(keptFirst);

		store.apply(first);
		assertThat(store.snapshot()).isEqualTo(afterOnce);
		assertThat(store.find(PERSON_B)).isEqualTo(personBBefore);
	}

	@Test
	void planIsDeterministic() {
		List<RetentionRule> rules = new ArrayList<>(ErasureFixtures.rules());
		List<FoundRecord> found = new ArrayList<>(ErasureFixtures.store().find(REQUESTER));
		Collections.shuffle(rules, new Random(7));
		Collections.shuffle(found, new Random(7));

		assertThat(ErasurePlanner.plan(rules, found, PLAN_DATE)).isEqualTo(planForRequester());
	}

	@Test
	void refusesRecordsThatAreNotTheRequesters() {
		FoundRecord othersOnly = new FoundRecord("shop", "ORD-9", "order", LocalDate.of(2026, 1, 1),
				List.of(new FoundRecord.Party("ord9-recipient", false, List.of("name"))));

		assertThatIllegalArgumentException()
			.isThrownBy(() -> ErasurePlanner.plan(ErasureFixtures.rules(), List.of(othersOnly), PLAN_DATE))
			.withMessageContaining("shop/ORD-9");
	}

	@Test
	void refusesTwoRulesForTheSameCategory() {
		List<RetentionRule> rules = new ArrayList<>(ErasureFixtures.rules());
		rules.add(new RetentionRule("shop", "order", Action.RETAIN, 5, null, "TEST DATA: basis", TEST_DATA));

		assertThatIllegalArgumentException()
			.isThrownBy(() -> ErasurePlanner.plan(rules, ErasureFixtures.store().find(REQUESTER), PLAN_DATE))
			.withMessageContaining("shop/order");
	}

	@Test
	void fixtureRulesAreMarkedAsTestData() {
		assertThat(ErasureFixtures.rules()).allSatisfy(rule -> {
			assertThat(rule.source()).startsWith("TEST DATA");
			assertThat(rule.legalBasis()).startsWith("TEST DATA");
		});
		assertThat(ErasureFixtures.rules()).filteredOn(r -> r.dataCategory().equals("invoice"))
			.singleElement()
			.satisfies(r -> assertThat(r.source()).contains("brief (TW-01)").contains("interview"));
	}

}
