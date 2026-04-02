package com.takehome.delbo.integration.rating.concurrency;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

import com.takehome.delbo.AbstractTestContainerTest;
import com.takehome.delbo.core.rating.RatingService;
import com.takehome.delbo.core.rating.model.Cdr;
import com.takehome.delbo.core.rating.model.ServiceType;
import com.takehome.delbo.spi.rating.repository.entity.FixedRatePlanEntity;
import com.takehome.delbo.spi.rating.repository.entity.SubscriberEntity;
import com.takehome.delbo.spi.rating.repository.jpa.RatePlanJPARepository;
import com.takehome.delbo.spi.rating.repository.jpa.SubscriberJPARepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.stream.Stream;

@SpringBootTest
class RatingConcurrencyIntegrationTest extends AbstractTestContainerTest {

	private final String MSISDN = "391234567890";
	@Autowired
	private RatingService ratingService;
	@Autowired
	private SubscriberJPARepository subscriberRepository;
	@Autowired
	private RatePlanJPARepository ratePlanRepository;

	@BeforeEach
	void setup() {
		FixedRatePlanEntity ratePlan = FixedRatePlanEntity.builder()
				.cost( 1L )
				.build();

		ratePlan = ratePlanRepository.save( ratePlan );

		SubscriberEntity subscriber = SubscriberEntity.builder()
				.msisdn( MSISDN )
				.voiceRatePlanId( ratePlan.getId() )
				.dataRatePlanId( ratePlan.getId() )
				.smsRatePlanId( ratePlan.getId() )
				.credit( 1000L )
				.build();

		subscriberRepository.save( subscriber );
	}

	@Test
	void evaluateConcurrentCdrs() {
		int threadSize = 100;

		List<Cdr> cdrs = Stream.generate( () -> Cdr.builder()
						.msisdn( MSISDN )
						.units( 1L )
						.serviceType( ServiceType.VOICE )
						.build() )
				.limit( threadSize )
				.toList();

		Flux.fromIterable( cdrs )
				.flatMap( cdr -> ratingService.evaluateCdr( cdr )
						.subscribeOn( Schedulers.parallel() ) )
				.collectList()
				.block();

		SubscriberEntity finalSubscriber = subscriberRepository.findByMsisdn( MSISDN ).orElseThrow();
		long expected = 1000L - threadSize;

		assertThat( finalSubscriber.getCredit() ).isEqualTo( expected );
		assertThat( finalSubscriber.getVersion() ).isEqualTo( threadSize );
	}
}
