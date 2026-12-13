package ro.p55.gdpr.erasure;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ro.p55.gdpr.erasure.ErasurePlan.Outcome;
import ro.p55.gdpr.erasure.RetentionRule.Action;

/**
 * TEST DATA, invented until the interview (Q-022, Q-023). None of these rules, systems
 * or records is real, and none goes into a migration (D-014, PATTERN-006). The 10 years
 * for invoices is the one value from the brief's twist (TW-01, "factura rămâne 10 ani"),
 * still to be confirmed at the interview.
 *
 * The scenario is the brief's exam question: a client asks for erasure; there is an
 * account, an internal note, a running contract, three invoices from 2024, older invoices,
 * an active newsletter, browsing history, and an order with two recipients, the second of
 * whom (person B) must never be touched.
 */
final class ErasureFixtures {

	static final String TEST_DATA = "TEST DATA – invented, replace after the interview (Q-022, Q-023)";

	static final String INVOICE_SOURCE = "TEST DATA – 10 years appears in the brief (TW-01), "
			+ "confirm at the interview (Q-022)";

	static final LocalDate PLAN_DATE = LocalDate.of(2026, 12, 13);

	static final String REQUESTER = "person-requester";

	static final String PERSON_B = "person-b";

	static List<RetentionRule> rules() {
		return List.of(
				new RetentionRule("crm", "account", Action.ERASE, null, null, "TEST DATA: art. 17 GDPR", TEST_DATA),
				new RetentionRule("crm", "internal_note", Action.ERASE, null, null, "TEST DATA: art. 17 GDPR",
						TEST_DATA),
				new RetentionRule("crm", "contract", Action.RETAIN, null, "contract în derulare",
						"TEST DATA: executarea contractului", TEST_DATA),
				new RetentionRule("billing", "invoice", Action.RETAIN, 10, null,
						"TEST DATA: păstrarea documentelor contabile", INVOICE_SOURCE),
				new RetentionRule("mailer", "newsletter", Action.ERASE, null, null, "TEST DATA: retragerea consimțământului",
						TEST_DATA),
				new RetentionRule("web", "browsing_history", Action.ANONYMIZE, null, null,
						"TEST DATA: statistici agregate", TEST_DATA),
				new RetentionRule("shop", "order", Action.ERASE, null, null, "TEST DATA: art. 17 GDPR", TEST_DATA));
	}

	/** A store with every person's records; the requester's are found by {@link Store#find}. */
	static Store store() {
		Store store = new Store();
		store.add("crm", "A-1", "account", LocalDate.of(2023, 5, 2), solo(REQUESTER, "email", "name", "phone"));
		store.add("crm", "A-2", "account", LocalDate.of(2023, 6, 1), solo(PERSON_B, "email", "name"));
		store.add("crm", "N-1", "internal_note", LocalDate.of(2024, 2, 10), solo(REQUESTER, "text"));
		store.add("crm", "K-1", "contract", LocalDate.of(2026, 3, 1), solo(REQUESTER, "name", "address"));
		store.add("billing", "INV-2024-001", "invoice", LocalDate.of(2024, 1, 15), solo(REQUESTER, "billing_name"));
		store.add("billing", "INV-2024-002", "invoice", LocalDate.of(2024, 5, 20), solo(REQUESTER, "billing_name"));
		store.add("billing", "INV-2024-003", "invoice", LocalDate.of(2024, 11, 3), solo(REQUESTER, "billing_name"));
		// past its 10 years (kept until 2025-06-30), only the requester
		store.add("billing", "INV-2015-007", "invoice", LocalDate.of(2015, 6, 30), solo(REQUESTER, "billing_name"));
		// past its 10 years (kept until 2026-01-15), shared with person B
		store.add("billing", "INV-2016-003", "invoice", LocalDate.of(2016, 1, 15),
				new StoredParty("inv3-payer", REQUESTER, List.of("billing_name", "billing_address")),
				new StoredParty("inv3-cobuyer", PERSON_B, List.of("cobuyer_name")));
		store.add("mailer", "SUB-1", "newsletter", LocalDate.of(2025, 9, 1), solo(REQUESTER, "email"));
		store.add("web", "H-1", "browsing_history", LocalDate.of(2026, 11, 30), solo(REQUESTER, "visitor_id"));
		// the order with two recipients
		store.add("shop", "ORD-1", "order", LocalDate.of(2026, 10, 4),
				new StoredParty("ord1-recipient-1", REQUESTER,
						List.of("recipient_1_name", "recipient_1_address", "recipient_1_phone")),
				new StoredParty("ord1-recipient-2", PERSON_B, List.of("recipient_2_name", "recipient_2_address")));
		return store;
	}

	static StoredParty solo(String person, String... fields) {
		return new StoredParty(person + "-part", person, List.of(fields));
	}

	record StoredParty(String partyRef, String person, List<String> fields) {
	}

	/**
	 * Every system's records, of every person: the test stand-in for the connectors. A
	 * person is found through their parts that are not anonymized; an anonymized part
	 * can no longer be found (T-04).
	 */
	static final class Store {

		private record StoredRecord(String system, String ref, String category, LocalDate recordedOn,
				List<StoredParty> parties, List<String> anonymized) {
		}

		private final List<StoredRecord> records = new ArrayList<>();

		void add(String system, String ref, String category, LocalDate recordedOn, StoredParty... parties) {
			records.add(new StoredRecord(system, ref, category, recordedOn, List.of(parties), new ArrayList<>()));
		}

		List<FoundRecord> find(String person) {
			List<FoundRecord> found = new ArrayList<>();
			for (StoredRecord r : records) {
				boolean matches = r.parties()
					.stream()
					.anyMatch(p -> p.person().equals(person) && !r.anonymized().contains(p.partyRef()));
				if (matches) {
					List<FoundRecord.Party> parties = r.parties()
						.stream()
						.map(p -> new FoundRecord.Party(p.partyRef(),
								p.person().equals(person) && !r.anonymized().contains(p.partyRef()), p.fields()))
						.toList();
					found.add(new FoundRecord(r.system(), r.ref(), r.category(), r.recordedOn(), parties));
				}
			}
			return found;
		}

		/** Applies a plan as a connector would; a step on a record that is gone does nothing. */
		void apply(ErasurePlan plan) {
			plan.stepsBySystem().forEach((system, steps) -> {
				for (ErasurePlan.Step step : steps) {
					if (step.outcome() == Outcome.DELETE) {
						records.removeIf(r -> r.system().equals(system) && r.ref().equals(step.recordRef()));
					}
					else if (step.outcome() == Outcome.ANONYMIZE) {
						records.stream()
							.filter(r -> r.system().equals(system) && r.ref().equals(step.recordRef()))
							.forEach(r -> step.anonymize().forEach(p -> {
								if (!r.anonymized().contains(p.partyRef())) {
									r.anonymized().add(p.partyRef());
								}
							}));
					}
				}
			});
		}

		/** A snapshot of the whole store, to compare states. */
		String snapshot() {
			return records.toString();
		}

	}

	private ErasureFixtures() {
	}

}
