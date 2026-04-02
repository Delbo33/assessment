package com.takehome.delbo.rest.rating.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RatingEvaluationErrorResponse {
	String code;
	String message;
}
