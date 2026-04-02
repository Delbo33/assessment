package com.takehome.delbo.core.rating;

import com.takehome.delbo.core.rating.model.RatePlan;

public interface RatePlanEvaluator<T extends RatePlan> {

	long evaluateRate( final T ratePlan, final long cdrUnits );
}
