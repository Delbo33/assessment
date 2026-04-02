package com.takehome.delbo.core.rating.impl;

import com.takehome.delbo.core.rating.RatePlanEvaluator;
import com.takehome.delbo.core.rating.RatingService;
import com.takehome.delbo.core.rating.mapper.RatingCoreMapper;
import com.takehome.delbo.core.rating.model.Cdr;
import com.takehome.delbo.core.rating.model.RatePlan;
import com.takehome.delbo.core.rating.model.RatingEvaluation;
import com.takehome.delbo.core.rating.model.Subscriber;
import com.takehome.delbo.spi.rating.cache.RatePlanCacheSPI;
import com.takehome.delbo.spi.rating.cache.SubscriberCacheSPI;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.Map;

@AllArgsConstructor
public class RatingServiceImpl implements RatingService {
	private final Map<Class<? extends RatePlan>, RatePlanEvaluator<? extends RatePlan>> ratePlanEvaluators;
	private final SubscriberCacheSPI subscriberCacheSPI;
	private final RatePlanCacheSPI ratePlanCacheSPI;
	private final RatingCoreMapper mapper;

	@Override
	public Mono<RatingEvaluation> evaluateCdr( final Cdr cdr ) {
		return subscriberCacheSPI.getSubscriber( cdr.getMsisdn() )
				.switchIfEmpty( Mono.error( new EntityNotFoundException( "Subscriber [%s] not found".formatted( cdr.getMsisdn() ) ) ) )
				.flatMap( subscriber ->
						{
							long ratePlanId = subscriber.getRatePlanByService( cdr.getServiceType() );

							return ratePlanCacheSPI.getRatePlan( ratePlanId )
									.switchIfEmpty( Mono.error( new EntityNotFoundException( "Rate plan [%s] not found".formatted( ratePlanId ) ) ) )
									.flatMap( ratePlan -> evaluateCdr( cdr, subscriber, ratePlan ) );
						}

				);
	}

	private Mono<RatingEvaluation> evaluateCdr( final Cdr cdr, final Subscriber subscriber, final RatePlan ratePlan ) {
		long cost = evaluateRate( ratePlan, cdr.getUnits() );

		return subscriberCacheSPI.decrementCredit( cdr.getMsisdn(), cost, subscriber.getCredit(),
						subscriber.getVersion() )
				.map( updated -> mapper.toRatingEvaluation( updated, cost ) );
	}


	@SuppressWarnings( "unchecked" )
	private long evaluateRate( final RatePlan ratePlan, final long cdrUnits ) {
		return ((RatePlanEvaluator<RatePlan>) ratePlanEvaluators
				.get( ratePlan.getClass() ))
				.evaluateRate( ratePlan, cdrUnits );
	}
}
