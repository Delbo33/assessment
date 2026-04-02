package com.takehome.delbo.rest.rating.model;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

@Value
@Builder
@Jacksonized
public class RatingEvaluationResponse {
	String msisdn;
	long cost;
	long remainingBalance;
}
