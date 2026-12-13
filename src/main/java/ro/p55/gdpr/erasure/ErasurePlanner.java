package ro.p55.gdpr.erasure;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

import ro.p55.gdpr.erasure.ErasurePlan.Outcome;
import ro.p55.gdpr.erasure.ErasurePlan.Reason;
import ro.p55.gdpr.erasure.ErasurePlan.Step;

/**
 * Builds the erasure plan from the retention rules and what the systems found for one
 * requester (M-05, TW-01, TW-02). A pure function: no database, no clock, no I/O.
 *
 * <ul>
 * <li>A record shared with another person is never deleted: only the requester's parts
 * are anonymized.</li>
 * <li>RETAIN keeps a record until {@code recordedOn + retainYears}, that last day
 * included (Q-022, provisional); after it, the record goes as under ERASE.</li>
 * <li>RETAIN with a condition is kept, the condition named for the responsible
 * (Q-023).</li>
 * <li>A category with no rule is kept and the plan needs a decision.</li>
 * </ul>
 * Applied, a plan leaves nothing the requester can be found by except what it keeps, so
 * planning again gives only the same KEEP steps.
 */
public final class ErasurePlanner {

	private ErasurePlanner() {
	}

	public static ErasurePlan plan(List<RetentionRule> rules, List<FoundRecord> found, LocalDate planDate) {
		Objects.requireNonNull(planDate, "planDate");
		Map<String, RetentionRule> rulesByCategory = new HashMap<>();
		for (RetentionRule rule : rules) {
			String key = rule.systemCode() + "/" + rule.dataCategory();
			if (rulesByCategory.putIfAbsent(key, rule) != null) {
				throw new IllegalArgumentException("two retention rules for " + key);
			}
		}

		Map<String, List<Step>> steps = new TreeMap<>();
		for (FoundRecord record : found) {
			RetentionRule rule = rulesByCategory.get(record.systemCode() + "/" + record.dataCategory());
			steps.computeIfAbsent(record.systemCode(), s -> new ArrayList<>()).add(step(record, rule, planDate));
		}
		steps.values().forEach(list -> list.sort(Comparator.comparing(Step::recordRef)));
		return new ErasurePlan(steps);
	}

	private static Step step(FoundRecord record, RetentionRule rule, LocalDate planDate) {
		List<FoundRecord.Party> requesterParts = record.parties().stream().filter(FoundRecord.Party::requester).toList();
		if (requesterParts.isEmpty()) {
			throw new IllegalArgumentException(
					"record " + record.systemCode() + "/" + record.recordRef() + " has no part of the requester");
		}
		boolean shared = requesterParts.size() < record.parties().size();

		if (rule == null) {
			return keep(record, new Reason(Reason.Kind.NO_RULE, null, null, null));
		}
		return switch (rule.action()) {
			case ERASE -> erase(record, requesterParts, shared);
			case ANONYMIZE -> anonymize(record, requesterParts);
			case RETAIN -> retain(record, rule, requesterParts, shared, planDate);
		};
	}

	private static Step retain(FoundRecord record, RetentionRule rule, List<FoundRecord.Party> requesterParts,
			boolean shared, LocalDate planDate) {
		LocalDate keptUntil = (rule.retainYears() != null) ? record.recordedOn().plusYears(rule.retainYears()) : null;
		if (rule.hasCondition()) {
			return keep(record, new Reason(Reason.Kind.CONDITION, rule.legalBasis(), keptUntil, rule.condition()));
		}
		if (keptUntil == null || !planDate.isAfter(keptUntil)) {
			return keep(record, new Reason(Reason.Kind.LEGAL_RETENTION, rule.legalBasis(), keptUntil, null));
		}
		return erase(record, requesterParts, shared);
	}

	private static Step erase(FoundRecord record, List<FoundRecord.Party> requesterParts, boolean shared) {
		return shared ? anonymize(record, requesterParts)
				: new Step(record.recordRef(), record.dataCategory(), Outcome.DELETE, List.of(), null);
	}

	private static Step anonymize(FoundRecord record, List<FoundRecord.Party> requesterParts) {
		return new Step(record.recordRef(), record.dataCategory(), Outcome.ANONYMIZE, requesterParts, null);
	}

	private static Step keep(FoundRecord record, Reason reason) {
		return new Step(record.recordRef(), record.dataCategory(), Outcome.KEEP, List.of(), reason);
	}

}
