package com.takehome.delbo.unit.core.rating.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.takehome.delbo.core.rating.impl.FixedRatePlanEvaluator;
import com.takehome.delbo.core.rating.model.FixedRatePlan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith( MockitoExtension.class )
class FixedRatePlanEvaluatorTest {

	private FixedRatePlanEvaluator evaluator;


	@BeforeEach
	void setUp() {
		evaluator = new FixedRatePlanEvaluator();
	}

	@Test
	void evaluateRate() {
		long fixedCost = 150L;
		FixedRatePlan ratePlan = FixedRatePlan.builder()
				.cost( fixedCost )
				.build();

		assertEquals( fixedCost, evaluator.evaluateRate( ratePlan, 500L ) );
		assertEquals( fixedCost, evaluator.evaluateRate( ratePlan, 100L ) );
	}

	@Test
	void evaluateRate_zeroCdrUnits() {
		long fixedCost = 150L;
		FixedRatePlan ratePlan = FixedRatePlan.builder()
				.cost( fixedCost )
				.build();

		assertEquals( 0L, evaluator.evaluateRate( ratePlan, 0L ) );
	}
}
