package ro.p55.gdpr.erasure;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * The erasure plan for one requester, per system (M-05): for each record found, delete
 * it, anonymize the requester's part of it, or keep it with a reason. Systems are in
 * code order and steps in record order, so the same input always gives an equal plan.
 */
public record ErasurePlan(Map<String, List<Step>> stepsBySystem) {

	public enum Outcome {
		DELETE, ANONYMIZE, KEEP
	}

	/**
	 * One record's fate.
	 *
	 * @param anonymize for ANONYMIZE: the requester's parts of the record, the only
	 *     ones to change; empty otherwise
	 * @param reason for KEEP: why; {@code null} otherwise
	 */
	public record Step(String recordRef, String dataCategory, Outcome outcome, List<FoundRecord.Party> anonymize,
			Reason reason) {

		public Step {
			Objects.requireNonNull(recordRef, "recordRef");
			Objects.requireNonNull(dataCategory, "dataCategory");
			Objects.requireNonNull(outcome, "outcome");
			anonymize = List.copyOf(anonymize);
		}
	}

	/**
	 * Why a record is kept.
	 *
	 * @param legalBasis the rule's legal basis; {@code null} for NO_RULE
	 * @param keptUntil the last day the record is kept, when the rule gives years
	 * @param condition the rule's condition, for CONDITION
	 */
	public record Reason(Kind kind, String legalBasis, LocalDate keptUntil, String condition) {

		public enum Kind {
			/** Kept for a legal period. */
			LEGAL_RETENTION,
			/** Kept while a condition holds; the responsible checks it at approval (Q-023). */
			CONDITION,
			/** No retention rule for the category: a person decides before approval. */
			NO_RULE
		}
	}

	public ErasurePlan {
		TreeMap<String, List<Step>> copy = new TreeMap<>();
		stepsBySystem.forEach((system, steps) -> copy.put(system, List.copyOf(steps)));
		stepsBySystem = Collections.unmodifiableMap(copy);
	}

	/** The steps for one system, empty when nothing was found there. */
	public List<Step> steps(String systemCode) {
		return stepsBySystem.getOrDefault(systemCode, List.of());
	}

	/** True when the plan only keeps: a second run after the plan was applied. */
	public boolean nothingToErase() {
		return stepsBySystem.values().stream().flatMap(List::stream).allMatch(s -> s.outcome() == Outcome.KEEP);
	}

	/** True when a record has no retention rule: the plan cannot be approved as it is. */
	public boolean needsDecision() {
		return stepsBySystem.values()
			.stream()
			.flatMap(List::stream)
			.anyMatch(s -> s.reason() != null && s.reason().kind() == Reason.Kind.NO_RULE);
	}

}
