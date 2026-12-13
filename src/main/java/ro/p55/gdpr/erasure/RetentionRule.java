package ro.p55.gdpr.erasure;

import java.util.Objects;

/**
 * What happens to one category of data in one system on erasure: one row of
 * {@code retention_rules} (V3). The rules are data from the interview (D-014).
 *
 * @param retainYears for RETAIN: how many years the record is kept; {@code null} when
 *     the period is not a number of years
 * @param condition for RETAIN: a condition in words ("contract în derulare"), or
 *     {@code null}; how to check it in the data is Q-023
 */
public record RetentionRule(String systemCode, String dataCategory, Action action, Integer retainYears,
		String condition, String legalBasis, String source) {

	public enum Action {
		ERASE, ANONYMIZE, RETAIN
	}

	public RetentionRule {
		Objects.requireNonNull(systemCode, "systemCode");
		Objects.requireNonNull(dataCategory, "dataCategory");
		Objects.requireNonNull(action, "action");
		if (retainYears != null && retainYears <= 0) {
			throw new IllegalArgumentException("retainYears must be positive");
		}
		if (legalBasis == null || legalBasis.isBlank()) {
			throw new IllegalArgumentException("legalBasis is required");
		}
		if (source == null || source.isBlank()) {
			throw new IllegalArgumentException("source is required");
		}
	}

	boolean hasCondition() {
		return condition != null && !condition.isBlank();
	}

}
