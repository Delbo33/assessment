package com.takehome.delbo.unit.spi.repository.jpa;

import static org.assertj.core.api.Assertions.assertThat;

import com.takehome.delbo.spi.rating.repository.entity.SubscriberEntity;
import com.takehome.delbo.spi.rating.repository.jpa.SubscriberJPARepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;


class SubscriberJPARepositoryTest extends AbstractJpaRepositoryTest {

	@Autowired
	private SubscriberJPARepository repository;

	@BeforeEach
	void setUp() {
		repository.save( SubscriberEntity.builder()
				.msisdn( "391234567001" )
				.voiceRatePlanId( 1L )
				.dataRatePlanId( 2L )
				.smsRatePlanId( 3L )
				.credit( 100L )
				.build() );

		repository.save( SubscriberEntity.builder()
				.msisdn( "391234567002" )
				.voiceRatePlanId( 4L )
				.dataRatePlanId( 5L )
				.smsRatePlanId( 6L )
				.credit( 50L )
				.build() );

		em.flush();
		em.clear();
	}

	@Test
	void findByMsisdn() {
		Optional<SubscriberEntity> result = repository.findByMsisdn( "391234567001" );

		assertThat( result ).isPresent();
		assertThat( result.get().getMsisdn() ).isEqualTo( "391234567001" );
		assertThat( result.get().getCredit() ).isEqualTo( 100L );
	}

	@Test
	void findByMsisdn_notFound() {
		Optional<SubscriberEntity> result = repository.findByMsisdn( "999" );

		assertThat( result ).isEmpty();
	}

	@Test
	void save() {
		SubscriberEntity entity = SubscriberEntity.builder()
				.msisdn( "391234567999" )
				.voiceRatePlanId( 1L )
				.dataRatePlanId( 2L )
				.smsRatePlanId( 3L )
				.credit( 200L )
				.build();

		repository.save( entity );

		em.flush();
		em.clear();

		Optional<SubscriberEntity> found = repository.findByMsisdn( "391234567999" );

		assertThat( found ).isPresent();
		assertThat( found.get().getCredit() ).isEqualTo( 200L );
	}
}