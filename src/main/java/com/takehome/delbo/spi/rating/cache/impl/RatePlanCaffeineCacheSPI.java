package com.takehome.delbo.spi.rating.cache.impl;

import com.github.benmanes.caffeine.cache.Cache;
import com.takehome.delbo.core.rating.model.RatePlan;
import com.takehome.delbo.spi.rating.cache.RatePlanCacheSPI;
import com.takehome.delbo.spi.rating.repository.RatePlanSPI;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import reactor.core.publisher.Mono;

@AllArgsConstructor
public class RatePlanCaffeineCacheSPI implements RatePlanCacheSPI {
	private final RatePlanSPI ratePlanSPI;
	private final Cache<Long, RatePlan> ratePlanCache;

	@PostConstruct
	public void preload() {
		ratePlanSPI.findAll()
				.doOnNext( ratePlans ->
						ratePlans.forEach( rp -> ratePlanCache.put( rp.getId(), rp ) )
				)
				.block();
	}

	@Override
	public Mono<RatePlan> getRatePlan( final Long ratePlanId ) {
		final RatePlan cached = ratePlanCache.getIfPresent( ratePlanId );

		if ( cached != null ) {
			return Mono.just( cached );
		}

		return ratePlanSPI.findById( ratePlanId )
				.doOnNext( rp -> ratePlanCache.put( ratePlanId, rp ) );
	}
}
