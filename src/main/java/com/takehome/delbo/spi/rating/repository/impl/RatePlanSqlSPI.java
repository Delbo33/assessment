package com.takehome.delbo.spi.rating.repository.impl;

import com.takehome.delbo.core.rating.model.RatePlan;
import com.takehome.delbo.spi.rating.mapper.RatingSPIMapper;
import com.takehome.delbo.spi.rating.repository.RatePlanSPI;
import com.takehome.delbo.spi.rating.repository.jpa.RatePlanJPARepository;
import lombok.AllArgsConstructor;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@AllArgsConstructor
public class RatePlanSqlSPI implements RatePlanSPI {

	private final RatePlanJPARepository repository;
	private final RatingSPIMapper mapper;

	@Override
	public Mono<RatePlan> findById( final Long id ) {
		return Mono.fromCallable( () -> repository.findById( id ) )
				.subscribeOn( Schedulers.boundedElastic() )
				.flatMap( optional -> Mono.justOrEmpty( optional.map( mapper::toRatePlan ) ) );
	}

	@Override
	public Mono<List<RatePlan>> findAll() {
		return Mono.fromCallable( () ->
				repository.findAll()
						.stream()
						.map( mapper::toRatePlan )
						.toList()
		);
	}
}
