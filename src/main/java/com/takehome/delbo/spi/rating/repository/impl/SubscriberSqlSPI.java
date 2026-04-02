package com.takehome.delbo.spi.rating.repository.impl;

import com.takehome.delbo.core.rating.model.Subscriber;
import com.takehome.delbo.spi.rating.mapper.RatingSPIMapper;
import com.takehome.delbo.spi.rating.repository.SubscriberSPI;
import com.takehome.delbo.spi.rating.repository.entity.SubscriberEntity;
import com.takehome.delbo.spi.rating.repository.jpa.SubscriberJPARepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
public class SubscriberSqlSPI implements SubscriberSPI {

	private final SubscriberJPARepository repository;

	private final RatingSPIMapper mapper;

	private final EntityManager entityManager;

	@Override
	public Mono<Subscriber> findByMsisdn( final String msisdn ) {
		return Mono.fromCallable( () -> repository.findByMsisdn( msisdn ) )
				.subscribeOn( Schedulers.boundedElastic() )
				.flatMap( optional -> optional
						.map( entity -> Mono.just( mapper.toSubscriber( entity ) ) )
						.orElseGet( Mono::empty )
				)
				.cache();
	}

	@Override
	public Mono<Subscriber> save( final Subscriber subscriber ) {
		return Mono.fromCallable( () -> repository.save( mapper.toSubscriberEntity( subscriber ) ) )
				.subscribeOn( Schedulers.boundedElastic() )
				.map( mapper::toSubscriber );
	}

	@Override
	public Mono<Subscriber> decrementCredit( final String msisdn, final long cost, final long version ) {

		return decrement( msisdn, cost, version )
				.onErrorResume( OptimisticLockingFailureException.class, e ->
						Mono.defer( () ->
										Mono.fromCallable( () ->
												repository.findByMsisdn( msisdn )
														.orElseThrow( () -> new EntityNotFoundException( "Subscriber [%s] not found".formatted( msisdn ) ) )
										).subscribeOn( Schedulers.boundedElastic() )
								)
								.flatMap( s -> decrement( msisdn, cost, s.getVersion() ) )
								.retryWhen( Retry.backoff( 10, Duration.ofMillis( 20 ) )
										.jitter( 0.5 )
										.filter( ex -> ex instanceof OptimisticLockingFailureException ) )
				);
	}

	private Mono<Subscriber> decrement( final String msisdn, final long cost, final long version ) {
		return Mono.fromCallable( () -> executeUpdate( msisdn, cost, version ) )
				.subscribeOn( Schedulers.boundedElastic() )
				.flatMap( optional -> optional.map( subscriberEntity -> Mono.just( mapper.toSubscriber( subscriberEntity ) ) )
						.orElseGet( () -> Mono.error( new OptimisticLockingFailureException(
								"Concurrence conflict: version [%s] is no longer valid for Subscriber [%s]".formatted( version, msisdn ) ) ) ) );
	}

	private Optional<SubscriberEntity> executeUpdate( final String msisdn, final long cost, final long version ) {

		List<SubscriberEntity> result = entityManager
				.createNativeQuery( """
							UPDATE subscriber
							SET credit = credit - :cost,
							    version = version + 1
							WHERE msisdn = :msisdn
							  AND version = :version
							  AND credit >= :cost
							RETURNING msisdn, voice_rate_plan_id, data_rate_plan_id, sms_rate_plan_id, credit, version
						""", SubscriberEntity.class )
				.setParameter( "msisdn", msisdn )
				.setParameter( "cost", cost )
				.setParameter( "version", version )
				.getResultList();

		return result.stream().findFirst();
	}
}
