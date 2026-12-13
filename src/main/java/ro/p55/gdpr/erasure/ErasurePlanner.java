package ro.p55.gdpr.erasure;

import java.time.LocalDate;
import java.util.List;

/** Builds the erasure plan from the retention rules and what the systems found. */
public final class ErasurePlanner {

	private ErasurePlanner() {
	}

	public static ErasurePlan plan(List<RetentionRule> rules, List<FoundRecord> found, LocalDate planDate) {
		throw new UnsupportedOperationException("not built yet");
	}

}
