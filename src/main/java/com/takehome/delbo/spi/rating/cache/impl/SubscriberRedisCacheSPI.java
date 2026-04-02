package com.takehome.delbo.spi.rating.cache.impl;

import com.takehome.delbo.core.rating.exception.InsufficientCreditException;
import com.takehome.delbo.core.rating.model.Subscriber;
import com.takehome.delbo.spi.rating.cache.SubscriberCacheSPI;
import com.takehome.delbo.spi.rating.repository.SubscriberSPI;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import reactor.core.publisher.Mono;

@AllArgsConstructor
public class SubscriberRedisCacheSPI implements SubscriberCacheSPI {

	private final ReactiveRedisTemplate<String, Subscriber> redisTemplate;
	private final SubscriberSPI subscriberSPI;

	@Value( "${cache.redis.subscriber-prefix:subscriber:}" )
	private String subscriberPrefix;

	private String key( String msisdn ) {
		return subscriberPrefix + msisdn;
	}

	@Override
	public Mono<Subscriber> getSubscriber( String msisdn ) {
		return redisTemplate.opsForValue().get( key( msisdn ) )
				.switchIfEmpty(
						subscriberSPI.findByMsisdn( msisdn )
								.flatMap( sub -> redisTemplate.opsForValue().set( key( msisdn ), sub )
										.thenReturn( sub ) ) );
	}

	@Override
	public Mono<Subscriber> decrementCredit( String msisdn, long cost, long credit, long version ) {
		if ( isInsufficientCredit( cost, credit ) ) {
			return subscriberSPI.findByMsisdn( msisdn )
					.flatMap( subscriber -> {
						if ( isInsufficientCredit( cost, subscriber.getCredit() ) ) {
							return Mono.error( new InsufficientCreditException( msisdn ) );
						}
						return decrementCredit( msisdn, cost, subscriber.getVersion() );
					} );
		}
		return decrementCredit( msisdn, cost, version );

	}

	private boolean isInsufficientCredit( final long cost, final long credit ) {
		return cost > credit;
	}

	private Mono<Subscriber> decrementCredit( String msisdn, long cost, long version ) {
		return subscriberSPI.decrementCredit( msisdn, cost, version )
				.flatMap( subscriber ->
						redisTemplate.opsForValue()
								.set( key( msisdn ), subscriber )
								.thenReturn( subscriber ) );
	}


}
