package com.takehome.delbo.spi.rating.repository;

import com.takehome.delbo.core.rating.model.RatePlan;
import reactor.core.publisher.Mono;

import java.util.List;

public interface RatePlanSPI {

	Mono<RatePlan> findById( Long id );

	Mono<List<RatePlan>> findAll();
}
