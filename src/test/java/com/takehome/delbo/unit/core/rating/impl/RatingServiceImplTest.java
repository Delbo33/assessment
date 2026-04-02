package com.takehome.delbo.unit.core.rating.impl;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.takehome.delbo.core.rating.RatePlanEvaluator;
import com.takehome.delbo.core.rating.impl.RatingServiceImpl;
import com.takehome.delbo.core.rating.mapper.RatingCoreMapper;
import com.takehome.delbo.core.rating.model.Cdr;
import com.takehome.delbo.core.rating.model.FixedRatePlan;
import com.takehome.delbo.core.rating.model.RatePlan;
import com.takehome.delbo.core.rating.model.RatingEvaluation;
import com.takehome.delbo.core.rating.model.ServiceType;
import com.takehome.delbo.core.rating.model.Subscriber;
import com.takehome.delbo.spi.rating.cache.RatePlanCacheSPI;
import com.takehome.delbo.spi.rating.cache.SubscriberCacheSPI;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.HashMap;
import java.util.Map;

@ExtendWith( MockitoExtension.class )
class RatingServiceImplTest {

	private final Map<Class<? extends RatePlan>, RatePlanEvaluator<? extends RatePlan>> ratePlanEvaluators = new HashMap<>();
	private final String msisdn = "3912345678";
	@Mock
	private SubscriberCacheSPI subscriberCacheSPI;
	@Mock
	private RatePlanCacheSPI ratePlanCacheSPI;
	@Mock
	private RatePlanEvaluator<RatePlan> mockEvaluator;
	private RatingServiceImpl ratingService;

	@BeforeEach
	void setUp() {

		ratePlanEvaluators.put( FixedRatePlan.class, mockEvaluator );
		ratingService = new RatingServiceImpl( ratePlanEvaluators, subscriberCacheSPI, ratePlanCacheSPI,
				Mappers.getMapper( RatingCoreMapper.class ) );
	}

	@Test
	void evaluateCdr() {
		long cost = 50L;
		Cdr cdr = Cdr.builder()
				.msisdn( msisdn )
				.serviceType( ServiceType.VOICE )
				.units( 10L )
				.build();

		Subscriber subscriberBeforeDecrement = Subscriber.builder()
				.msisdn( msisdn )
				.voiceRatePlanId( 1001L )
				.credit( 5010L )
				.version( 1L )
				.build();

		Subscriber subscriberAfterDecrement = Subscriber.builder()
				.msisdn( msisdn )
				.voiceRatePlanId( 1001L )
				.credit( 5000L )
				.version( 1L )
				.build();

		RatePlan ratePlan = mock( FixedRatePlan.class );

		when( subscriberCacheSPI.getSubscriber( msisdn ) ).thenReturn( Mono.just( subscriberBeforeDecrement ) );
		when( ratePlanCacheSPI.getRatePlan( 1001L ) ).thenReturn( Mono.just( ratePlan ) );
		when( mockEvaluator.evaluateRate( ratePlan, 10L ) ).thenReturn( cost );
		when( subscriberCacheSPI.decrementCredit( msisdn, cost, 5010L, 1L ) ).thenReturn( Mono.just( subscriberAfterDecrement ) );

		StepVerifier.create( ratingService.evaluateCdr( cdr ) )
				.expectNext( RatingEvaluation.builder()
						.msisdn( msisdn )
						.cost( cost )
						.remainingBalance( 5000L )
						.build() )
				.verifyComplete();

		verify( subscriberCacheSPI ).decrementCredit( msisdn, cost, 5010L, 1L );
	}

	@Test
	void evaluateCdr_subscriberNotFound() {
		Cdr cdr = Cdr.builder()
				.msisdn( msisdn )
				.build();

		when( subscriberCacheSPI.getSubscriber( msisdn ) ).thenReturn( Mono.empty() );

		StepVerifier.create( ratingService.evaluateCdr( cdr ) )
				.expectErrorMatches( throwable -> throwable instanceof EntityNotFoundException )
				.verify();

		verifyNoInteractions( ratePlanCacheSPI );
	}

	@Test
	void evaluateCdr_ratePlanNotFound() {
		Cdr cdr = Cdr.builder()
				.msisdn( msisdn )
				.serviceType( ServiceType.DATA )
				.build();
		Subscriber subscriber = mock( Subscriber.class );

		when( subscriber.getRatePlanByService( ServiceType.DATA ) ).thenReturn( 999L );
		when( subscriberCacheSPI.getSubscriber( msisdn ) ).thenReturn( Mono.just( subscriber ) );
		when( ratePlanCacheSPI.getRatePlan( 999L ) ).thenReturn( Mono.empty() );

		StepVerifier.create( ratingService.evaluateCdr( cdr ) )
				.expectErrorMatches( throwable -> throwable instanceof EntityNotFoundException )
				.verify();
	}
}