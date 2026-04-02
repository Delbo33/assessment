package com.takehome.delbo.core.rating.model;

import lombok.Value;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.Optional;

/**
 * Rate plan business model that contains a list of bracket of units, each with a cost per unit
 */
@Value
@SuperBuilder
public class BracketsRatePlan extends RatePlan {

	List<Bracket> brackets;

	public Optional<Bracket> getMatchedBracket( long units ) {
		return brackets.stream()
				.filter( bracket -> bracket.getStartUnits() <= units && (bracket.getEndUnits() == null || bracket.getEndUnits() >= units) )
				.findFirst();
	}
}
