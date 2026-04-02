package com.takehome.delbo.core.rating.impl;

import com.takehome.delbo.core.rating.RatePlanEvaluator;
import com.takehome.delbo.core.rating.model.FixedRatePlan;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class FixedRatePlanEvaluator implements RatePlanEvaluator<FixedRatePlan> {
	@Override
	public long evaluateRate( final FixedRatePlan rateRule, final long cdrUnits ) {
		return cdrUnits != 0
				? rateRule.getCost()
				: 0L;
	}
}
