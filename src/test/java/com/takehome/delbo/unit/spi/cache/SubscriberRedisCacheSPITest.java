package com.takehome.delbo.unit.spi.cache;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.takehome.delbo.AbstractTestContainerTest;
import com.takehome.delbo.core.rating.exception.InsufficientCreditException;
import com.takehome.delbo.core.rating.model.Subscriber;
import com.takehome.delbo.spi.rating.cache.impl.SubscriberRedisCacheSPI;
import com.takehome.delbo.spi.rating.repository.SubscriberSPI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith( MockitoExtension.class )
class SubscriberRedisCacheSPITest extends AbstractTestContainerTest {

	@Mock
	private SubscriberSPI subscriberSPI;

	private ReactiveRedisTemplate<String, Subscriber> redisTemplate;
	private SubscriberRedisCacheSPI cacheSPI;

	@BeforeEach
	void setUp() {
		String redisHost = redis.getHost();
		Integer redisPort = redis.getMappedPort( 6379 );

		LettuceConnectionFactory factory = new LettuceConnectionFactory( redisHost, redisPort );
		factory.afterPropertiesSet();

		Jackson2JsonRedisSerializer<Subscriber> serializer = new Jackson2JsonRedisSerializer<>( Subscriber.class );
		RedisSerializationContext<String, Subscriber> context = RedisSerializationContext
				.<String, Subscriber> newSerializationContext( new StringRedisSerializer() )
				.value( serializer )
				.build();

		this.redisTemplate = new ReactiveRedisTemplate<>( factory, context );

		this.cacheSPI = new SubscriberRedisCacheSPI( redisTemplate, subscriberSPI, "subscriber:" );

		redisTemplate.execute( conn -> conn.serverCommands().flushAll() ).blockLast();
	}

	@Test
	void getSubscriber_cacheMiss_shouldSaveInRedis() {
		String msisdn = "3900011122";
		Subscriber sub = Subscriber.builder()
				.msisdn( msisdn )
				.credit( 500L )
				.version( 1L )
				.build();

		when( subscriberSPI.findByMsisdn( msisdn ) ).thenReturn( Mono.just( sub ) );

		Mono<Subscriber> result = cacheSPI.getSubscriber( msisdn );

		StepVerifier.create( result )
				.expectNext( sub )
				.verifyComplete();

		StepVerifier.create( redisTemplate.opsForValue().get( "subscriber:" + msisdn ) )
				.expectNext( sub )
				.verifyComplete();

		verify( subscriberSPI, times( 1 ) ).findByMsisdn( msisdn );
	}

	@Test
	void decrementCredit_insufficientInCache_sufficientInDb() {
		String msisdn = "3999988877";
		long cost = 100L;
		long lowCreditInCache = 10L;

		Subscriber dbSubscriber = Subscriber.builder()
				.msisdn( msisdn )
				.credit( 200L )
				.version( 5L )
				.build();

		Subscriber finalSubscriber = Subscriber.builder()
				.msisdn( msisdn )
				.credit( 100L )
				.version( 6L )
				.build();

		when( subscriberSPI.findByMsisdn( msisdn ) ).thenReturn( Mono.just( dbSubscriber ) );
		when( subscriberSPI.decrementCredit( msisdn, cost, 5L ) ).thenReturn( Mono.just( finalSubscriber ) );

		Mono<Subscriber> result = cacheSPI.decrementCredit( msisdn, cost, lowCreditInCache, 4L );

		StepVerifier.create( result )
				.expectNext( finalSubscriber )
				.verifyComplete();

		verify( subscriberSPI ).findByMsisdn( msisdn );
		verify( subscriberSPI ).decrementCredit( msisdn, cost, 5L );
	}

	@Test
	void decrementCredit_insufficientInCache_insufficientInDb() {
		String msisdn = "3900011122";
		long cost = 100L;
		long lowCreditInCache = 10L;

		Subscriber dbSubscriber = Subscriber.builder()
				.msisdn( msisdn )
				.credit( 50L )
				.version( 10L )
				.build();

		when( subscriberSPI.findByMsisdn( msisdn ) ).thenReturn( Mono.just( dbSubscriber ) );


		StepVerifier.create( cacheSPI.decrementCredit( msisdn, cost, lowCreditInCache, 9L ) )
				.expectErrorMatches( throwable -> throwable instanceof InsufficientCreditException )
				.verify();

		verify( subscriberSPI, times( 1 ) ).findByMsisdn( msisdn );
		verify( subscriberSPI, never() ).decrementCredit( anyString(), anyLong(), anyLong() );
	}
}
