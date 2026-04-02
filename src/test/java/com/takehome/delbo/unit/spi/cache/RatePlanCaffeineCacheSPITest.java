package com.takehome.delbo.unit.spi.cache;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.takehome.delbo.core.rating.model.FixedRatePlan;
import com.takehome.delbo.core.rating.model.RatePlan;
import com.takehome.delbo.spi.rating.cache.impl.RatePlanCaffeineCacheSPI;
import com.takehome.delbo.spi.rating.repository.RatePlanSPI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

@ExtendWith( MockitoExtension.class )
class RatePlanCaffeineCacheSPITest {

	@Mock
	private RatePlanSPI ratePlanSPI;

	private Cache<Long, RatePlan> cache;
	private RatePlanCaffeineCacheSPI cacheSPI;

	@BeforeEach
	void setUp() {
		cache = Caffeine.newBuilder().build();
		cacheSPI = new RatePlanCaffeineCacheSPI( ratePlanSPI, cache );
	}

	@Test
	void preload() {
		FixedRatePlan plan1 = FixedRatePlan.builder().id( 1L ).cost( 100L ).build();
		FixedRatePlan plan2 = FixedRatePlan.builder().id( 2L ).cost( 200L ).build();

		when( ratePlanSPI.findAll() ).thenReturn( Mono.just( List.of( plan1, plan2 ) ) );

		cacheSPI.preload();

		assertThat( cache.getIfPresent( 1L ) ).isNotNull();
		assertThat( cache.getIfPresent( 2L ) ).isNotNull();
		verify( ratePlanSPI, times( 1 ) ).findAll();
	}

	@Test
	void getRatePlan() {
		Long planId = 1L;
		FixedRatePlan plan = FixedRatePlan.builder().id( planId ).cost( 100L ).build();
		cache.put( planId, plan );

		StepVerifier.create( cacheSPI.getRatePlan( planId ) )
				.expectNext( plan )
				.verifyComplete();

		verifyNoInteractions( ratePlanSPI );
	}

	@Test
	void getRatePlan_cacheMiss() {
		Long planId = 99L;
		FixedRatePlan plan = FixedRatePlan.builder().id( planId ).cost( 100L ).build();

		when( ratePlanSPI.findById( planId ) ).thenReturn( Mono.just( plan ) );

		Mono<RatePlan> result = cacheSPI.getRatePlan( planId );

		StepVerifier.create( result )
				.expectNext( plan )
				.verifyComplete();

		assertThat( cache.getIfPresent( planId ) ).isNotNull();
		verify( ratePlanSPI, times( 1 ) ).findById( planId );
	}

	@Test
	void getRatePlan_notFoundInSPI() {
		Long planId = 4L;
		when( ratePlanSPI.findById( planId ) ).thenReturn( Mono.empty() );

		StepVerifier.create( cacheSPI.getRatePlan( planId ) )
				.verifyComplete();

		assertThat( cache.getIfPresent( planId ) ).isNull();
	}
}
