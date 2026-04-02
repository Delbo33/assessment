package com.takehome.delbo.core.rating.model;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

/**
 * Business model that represents a user related to a CDR
 */
@Value
@Builder
@Jacksonized
public class Subscriber {
	String msisdn;

	Long voiceRatePlanId;

	Long smsRatePlanId;

	Long dataRatePlanId;

	long credit;

	Long version;

	public Long getRatePlanByService( ServiceType type ) {
		return switch ( type ) {
			case VOICE -> getVoiceRatePlanId();
			case DATA -> getDataRatePlanId();
			case SMS -> getSmsRatePlanId();
		};
	}

}
