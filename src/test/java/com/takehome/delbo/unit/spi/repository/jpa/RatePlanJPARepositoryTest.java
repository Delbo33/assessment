package com.takehome.delbo.unit.spi.repository.jpa;


import static org.assertj.core.api.Assertions.assertThat;

import com.takehome.delbo.spi.rating.repository.entity.BracketEntity;
import com.takehome.delbo.spi.rating.repository.entity.BracketsRatePlanEntity;
import com.takehome.delbo.spi.rating.repository.entity.FixedRatePlanEntity;
import com.takehome.delbo.spi.rating.repository.entity.RatePlanEntity;
import com.takehome.delbo.spi.rating.repository.jpa.RatePlanJPARepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

import java.util.List;
import java.util.Optional;


@AutoConfigureTestDatabase( replace = AutoConfigureTestDatabase.Replace.NONE )
class RatePlanJPARepositoryTest extends AbstractJpaRepositoryTest {

	@Autowired
	private RatePlanJPARepository repository;

	private FixedRatePlanEntity savedBase;
	private BracketsRatePlanEntity savedBrackets;

	@BeforeEach
	void setUp() {

		FixedRatePlanEntity base = FixedRatePlanEntity.builder()
				.cost( 10L )
				.build();

		BracketsRatePlanEntity brackets = BracketsRatePlanEntity.builder()
				.brackets( List.of(
						BracketEntity.builder()
								.startUnits( 0L )
								.endUnits( 50L )
								.costPerUnit( 5L )
								.build(),
						BracketEntity.builder()
								.startUnits( 50L )
								.endUnits( 100L )
								.costPerUnit( 10L )
								.build()
				) )
				.build();

		savedBase = repository.save( base );
		savedBrackets = repository.save( brackets );

		em.flush();
		em.clear();
	}

	@Test
	void findById_baseRatePlan() {
		Optional<RatePlanEntity> result = repository.findById( savedBase.getId() );

		assertThat( result ).isPresent();
		assertThat( result.get() ).isInstanceOf( FixedRatePlanEntity.class );

		FixedRatePlanEntity base = (FixedRatePlanEntity) result.get();
		assertThat( base.getCost() ).isEqualTo( 10L );
	}

	@Test
	void findById_bracketsRatePlan() {
		Optional<RatePlanEntity> result = repository.findById( savedBrackets.getId() );

		assertThat( result ).isPresent();
		assertThat( result.get() ).isInstanceOf( BracketsRatePlanEntity.class );

		BracketsRatePlanEntity brackets = (BracketsRatePlanEntity) result.get();
		assertThat( brackets.getBrackets() ).hasSize( 2 );
	}

	@Test
	void findById_notFound() {
		Optional<RatePlanEntity> result = repository.findById( 999L );
		assertThat( result ).isEmpty();
	}

	@Test
	void findAll() {
		List<RatePlanEntity> result = repository.findAll();
		assertThat( result ).hasSize( 2 );
	}
}