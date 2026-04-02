package com.takehome.delbo.unit.spi.repository.impl;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.takehome.delbo.core.rating.model.Bracket;
import com.takehome.delbo.core.rating.model.BracketsRatePlan;
import com.takehome.delbo.core.rating.model.RatePlan;
import com.takehome.delbo.spi.rating.mapper.RatingSPIMapper;
import com.takehome.delbo.spi.rating.repository.entity.BracketEntity;
import com.takehome.delbo.spi.rating.repository.entity.BracketsRatePlanEntity;
import com.takehome.delbo.spi.rating.repository.entity.RatePlanEntity;
import com.takehome.delbo.spi.rating.repository.impl.RatePlanSqlSPI;
import com.takehome.delbo.spi.rating.repository.jpa.RatePlanJPARepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Optional;

@ExtendWith( MockitoExtension.class )
class RatePlanSqlSPITest {

	@Mock
	private RatePlanJPARepository repository;

	private RatePlanSqlSPI ratePlanSqlSPI;

	@BeforeEach
	void setUp() {
		ratePlanSqlSPI = new RatePlanSqlSPI( repository, Mappers.getMapper( RatingSPIMapper.class ) );
	}

	@Test
	void findById() {
		when( repository.findById( 1L ) ).thenReturn( Optional.of( getBracketsPlanEntity() ) );

		Mono<RatePlan> result = ratePlanSqlSPI.findById( 1L );

		StepVerifier.create( result )
				.expectNext( getBracketsPlan() )
				.verifyComplete();

		verify( repository ).findById( 1L );
	}

	@Test
	void findById_notFound() {
		when( repository.findById( 2L ) ).thenReturn( Optional.empty() );

		Mono<RatePlan> result = ratePlanSqlSPI.findById( 2L );

		StepVerifier.create( result )
				.verifyComplete();

		verify( repository ).findById( 2L );
	}

	@Test
	void findAll() {
		List<RatePlanEntity> entities = List.of( getBracketsPlanEntity() );
		List<RatePlan> models = List.of( getBracketsPlan() );

		when( repository.findAll() ).thenReturn( entities );


		Mono<List<RatePlan>> result = ratePlanSqlSPI.findAll();

		StepVerifier.create( result )
				.expectNext( models )
				.verifyComplete();

		verify( repository ).findAll();
	}

	private BracketsRatePlanEntity getBracketsPlanEntity() {
		return BracketsRatePlanEntity
				.builder()
				.id( 1L )
				.brackets( List.of( BracketEntity.builder()
						.costPerUnit( 10L )
						.startUnits( 50L )
						.endUnits( 100L )
						.build() ) )
				.build();
	}

	private BracketsRatePlan getBracketsPlan() {
		return BracketsRatePlan
				.builder()
				.id( 1L )
				.brackets( List.of( Bracket.builder()
						.costPerUnit( 10L )
						.startUnits( 50L )
						.endUnits( 100L )
						.build() ) )
				.build();
	}

}
