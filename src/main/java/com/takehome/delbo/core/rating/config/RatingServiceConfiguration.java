package com.takehome.delbo.core.rating.config;

import com.takehome.delbo.core.rating.RatePlanEvaluator;
import com.takehome.delbo.core.rating.RatingService;
import com.takehome.delbo.core.rating.impl.BracketRatePlanEvaluator;
import com.takehome.delbo.core.rating.impl.FixedRatePlanEvaluator;
import com.takehome.delbo.core.rating.impl.RatingServiceImpl;
import com.takehome.delbo.core.rating.mapper.RatingCoreMapper;
import com.takehome.delbo.core.rating.model.BracketsRatePlan;
import com.takehome.delbo.core.rating.model.FixedRatePlan;
import com.takehome.delbo.core.rating.model.RatePlan;
import com.takehome.delbo.spi.rating.cache.RatePlanCacheSPI;
import com.takehome.delbo.spi.rating.cache.SubscriberCacheSPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class RatingServiceConfiguration {

	@Bean
	public RatingService ratingService( FixedRatePlanEvaluator fixedRatePlanEvaluator,
			BracketRatePlanEvaluator bracketRatePlanEvaluator,
			SubscriberCacheSPI subscriberCacheSPI,
			RatePlanCacheSPI ratePlanCacheSPI,
			RatingCoreMapper mapper ) {

		final Map<Class<? extends RatePlan>, RatePlanEvaluator<? extends RatePlan>> evaluators = Map.of(
				FixedRatePlan.class, fixedRatePlanEvaluator,
				BracketsRatePlan.class, bracketRatePlanEvaluator );


		return new RatingServiceImpl( evaluators, subscriberCacheSPI, ratePlanCacheSPI, mapper );
	}

	@Bean
	public BracketRatePlanEvaluator bracketRatePlanEvaluator() {
		return new BracketRatePlanEvaluator();
	}

	@Bean
	public FixedRatePlanEvaluator baseRatePlanEvaluator() {
		return new FixedRatePlanEvaluator();
	}

}
