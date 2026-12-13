package ro.p55.gdpr.erasure;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * One record a system found for the requester. It carries references and field names
 * only, never personal values, so nothing built from it can leak a value (D-005).
 *
 * @param recordRef the system's own id of the record
 * @param recordedOn the date a retention period counts from (provisional: Q-022)
 * @param parties the people in the record; a shared record (an order with two
 *     recipients) has more than one, and only the requester's are ever touched
 */
public record FoundRecord(String systemCode, String recordRef, String dataCategory, LocalDate recordedOn,
		List<Party> parties) {

	/**
	 * One person's part of a record.
	 *
	 * @param requester whether this part matched the requester's identifiers
	 * @param fields the names of the fields that hold this person's data
	 */
	public record Party(String partyRef, boolean requester, List<String> fields) {

		public Party {
			Objects.requireNonNull(partyRef, "partyRef");
			fields = List.copyOf(fields);
		}
	}

	public FoundRecord {
		Objects.requireNonNull(systemCode, "systemCode");
		Objects.requireNonNull(recordRef, "recordRef");
		Objects.requireNonNull(dataCategory, "dataCategory");
		Objects.requireNonNull(recordedOn, "recordedOn");
		parties = List.copyOf(parties);
	}

}
