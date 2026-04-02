package com.takehome.delbo.unit.core.rating.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.takehome.delbo.core.rating.impl.BracketRatePlanEvaluator;
import com.takehome.delbo.core.rating.model.Bracket;
import com.takehome.delbo.core.rating.model.BracketsRatePlan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

@ExtendWith( MockitoExtension.class )
class BracketRatePlanEvaluatorTest {

	private BracketRatePlanEvaluator evaluator;


	@BeforeEach
	void setUp() {
		evaluator = new BracketRatePlanEvaluator();
	}

	@Test
	void evaluateRate() {
		BracketsRatePlan bracketsRatePlan = BracketsRatePlan.builder()
				.brackets( List.of(
						Bracket.builder()
								.costPerUnit( 5L )
								.startUnits( 0L )
								.endUnits( 50L )
								.build(),
						Bracket.builder()
								.costPerUnit( 5L )
								.startUnits( 51L )
								.build()
				) )
				.build();

		assertEquals( 50L, evaluator.evaluateRate( bracketsRatePlan, 10L ) );
		assertEquals( 500L, evaluator.evaluateRate( bracketsRatePlan, 100L ) );

	}

	@Test
	void evaluateRate_withNoMatchedBracket() {
		long cdrUnits = 10L;
		BracketsRatePlan ratePlan = mock( BracketsRatePlan.class );
		when( ratePlan.getMatchedBracket( cdrUnits ) ).thenReturn( Optional.empty() );

		long actualCost = evaluator.evaluateRate( ratePlan, cdrUnits );

		assertEquals( 0L, actualCost );
	}
}