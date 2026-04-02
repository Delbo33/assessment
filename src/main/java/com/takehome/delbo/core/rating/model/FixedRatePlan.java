package com.takehome.delbo.core.rating.model;


import lombok.Value;
import lombok.experimental.SuperBuilder;

/**
 * Rate plan business model that defines a fixed cost
 */
@Value
@SuperBuilder
public class FixedRatePlan extends RatePlan {

	Long cost;
}
