package com.takehome.delbo.core.rating.model;

import lombok.Builder;
import lombok.Value;

/**
 * Business model that defines the cost of an amount of units contained between two values: startUnits, endUnits
 */
@Value
@Builder
public class Bracket {

	Long startUnits;
	Long endUnits;
	Long costPerUnit;
}
