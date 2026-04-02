package com.takehome.delbo.core.rating.impl;

import com.takehome.delbo.core.rating.RatePlanEvaluator;
import com.takehome.delbo.core.rating.model.Bracket;
import com.takehome.delbo.core.rating.model.BracketsRatePlan;
import lombok.NoArgsConstructor;

import java.util.Optional;

@NoArgsConstructor
public class BracketRatePlanEvaluator implements RatePlanEvaluator<BracketsRatePlan> {

	@Override
	public long evaluateRate( final BracketsRatePlan ratePlan, final long cdrUnits ) {
		final Optional<Bracket> matchedBracket = ratePlan.getMatchedBracket( cdrUnits );

		return matchedBracket
				.map( bracket -> bracket.getCostPerUnit() * cdrUnits )
				.orElse( 0L );
	}
}
