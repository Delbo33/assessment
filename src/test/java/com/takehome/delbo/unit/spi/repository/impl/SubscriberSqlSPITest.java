package com.takehome.delbo.unit.spi.repository.impl;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.takehome.delbo.core.rating.model.Subscriber;
import com.takehome.delbo.spi.rating.mapper.RatingSPIMapper;
import com.takehome.delbo.spi.rating.repository.entity.SubscriberEntity;
import com.takehome.delbo.spi.rating.repository.impl.SubscriberSqlSPI;
import com.takehome.delbo.spi.rating.repository.jpa.SubscriberJPARepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.Query;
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
class SubscriberSqlSPITest {

	@Mock
	private SubscriberJPARepository repository;

	@Mock
	private EntityManager entityManager;

	private SubscriberSqlSPI subscriberSqlSPI;

	@BeforeEach
	void setUp() {
		subscriberSqlSPI = new SubscriberSqlSPI( repository, Mappers.getMapper( RatingSPIMapper.class ), entityManager );
	}

	@Test
	void findByMsisdn() {
		SubscriberEntity entity = getSubscriberEntity();
		when( repository.findByMsisdn( "391234567001" ) ).thenReturn( Optional.of( entity ) );

		Mono<Subscriber> result = subscriberSqlSPI.findByMsisdn( "391234567001" );

		StepVerifier.create( result )
				.expectNext( getSubscriber() )
				.verifyComplete();

		verify( repository ).findByMsisdn( "391234567001" );
	}

	@Test
	void findByMsisdn_notFound() {
		when( repository.findByMsisdn( "391234567002" ) ).thenReturn( Optional.empty() );

		Mono<Subscriber> result = subscriberSqlSPI.findByMsisdn( "391234567002" );

		StepVerifier.create( result )
				.verifyComplete();

		verify( repository ).findByMsisdn( "391234567002" );
	}

	@Test
	void save() {
		Subscriber model = getSubscriber();
		SubscriberEntity entity = getSubscriberEntity();

		when( repository.save( any( SubscriberEntity.class ) ) ).thenReturn( entity );

		Mono<Subscriber> result = subscriberSqlSPI.save( model );

		StepVerifier.create( result )
				.expectNext( model )
				.verifyComplete();
	}

	@Test
	void decrementCredit() {
		String msisdn = "391234567001";

		Query query = mock( Query.class );

		when( entityManager.createNativeQuery( anyString(), eq( SubscriberEntity.class ) ) ).thenReturn( query );
		when( query.setParameter( anyString(), any() ) ).thenReturn( query );

		SubscriberEntity entityAfterUpdate = getSubscriberEntity();
		entityAfterUpdate.setCredit( 90L );
		entityAfterUpdate.setVersion( 1L );

		when( query.getResultList() ).thenReturn( List.of( entityAfterUpdate ) );

		Mono<Subscriber> result = subscriberSqlSPI.decrementCredit( msisdn, 10L, 0L );

		StepVerifier.create( result )
				.assertNext( s -> {
					assertThat( s.getCredit() ).isEqualTo( 90L );
					assertThat( s.getVersion() ).isEqualTo( 1 );
				} )
				.verifyComplete();

		verify( entityManager ).createNativeQuery( anyString(), eq( SubscriberEntity.class ) );
	}

	@Test
	void decrementCredit_retrySuccess() {
		String msisdn = "391234567001";
		long cost = 10L;
		long initialVersion = 0L;
		long updatedVersionFromDb = 1L;

		Query failedQuery = mock( Query.class );
		when( failedQuery.setParameter( anyString(), any() ) ).thenReturn( failedQuery );
		when( failedQuery.getResultList() ).thenReturn( List.of() );

		SubscriberEntity refreshedEntity = getSubscriberEntity();
		refreshedEntity.setVersion( updatedVersionFromDb );
		when( repository.findByMsisdn( msisdn ) ).thenReturn( Optional.of( refreshedEntity ) );

		Query successQuery = mock( Query.class );
		when( successQuery.setParameter( anyString(), any() ) ).thenReturn( successQuery );

		SubscriberEntity finalEntity = getSubscriberEntity();
		finalEntity.setCredit( 90L );
		finalEntity.setVersion( updatedVersionFromDb + 1 );

		when( successQuery.getResultList() ).thenReturn( List.of( finalEntity ) );

		when( entityManager.createNativeQuery( anyString(), eq( SubscriberEntity.class ) ) )
				.thenReturn( failedQuery )
				.thenReturn( successQuery );

		Mono<Subscriber> result = subscriberSqlSPI.decrementCredit( msisdn, cost, initialVersion );

		StepVerifier.create( result )
				.assertNext( s -> {
					assert s.getCredit() == 90L;
					assert s.getVersion() == 2L;
				} )
				.verifyComplete();

		verify( repository, times( 1 ) ).findByMsisdn( msisdn );
		verify( entityManager, times( 2 ) ).createNativeQuery( anyString(), eq( SubscriberEntity.class ) );
	}

	@Test
	void decrementCredit_subscriberNotFound() {
		String msisdn = "391234567001";
		Query failedQuery = mock( Query.class );
		when( failedQuery.setParameter( anyString(), any() ) ).thenReturn( failedQuery );
		when( failedQuery.getResultList() ).thenReturn( List.of() );

		when( entityManager.createNativeQuery( anyString(), eq( SubscriberEntity.class ) ) ).thenReturn( failedQuery );
		when( repository.findByMsisdn( msisdn ) ).thenReturn( Optional.empty() );

		Mono<Subscriber> result = subscriberSqlSPI.decrementCredit( msisdn, 10L, 0L );

		StepVerifier.create( result )
				.expectError( EntityNotFoundException.class )
				.verify();
	}


	private SubscriberEntity getSubscriberEntity() {
		return SubscriberEntity.builder()
				.msisdn( "391234567001" )
				.voiceRatePlanId( 1L )
				.dataRatePlanId( 2L )
				.smsRatePlanId( 3L )
				.credit( 100L )
				.build();
	}

	private Subscriber getSubscriber() {
		return Subscriber.builder()
				.msisdn( "391234567001" )
				.voiceRatePlanId( 1L )
				.dataRatePlanId( 2L )
				.smsRatePlanId( 3L )
				.credit( 100L )
				.build();
	}
}
