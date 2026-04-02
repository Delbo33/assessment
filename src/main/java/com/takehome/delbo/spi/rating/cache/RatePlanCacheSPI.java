package com.takehome.delbo.spi.rating.cache;


import com.takehome.delbo.core.rating.model.RatePlan;
import reactor.core.publisher.Mono;

public interface RatePlanCacheSPI {

	Mono<RatePlan> getRatePlan( Long ratePlanId );
}
