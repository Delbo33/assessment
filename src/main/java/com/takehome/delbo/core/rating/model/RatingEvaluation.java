package com.takehome.delbo.core.rating.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RatingEvaluation {
	String msisdn;
	long cost;
	long remainingBalance;
}
