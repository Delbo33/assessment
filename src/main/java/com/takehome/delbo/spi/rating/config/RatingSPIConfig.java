package com.takehome.delbo.spi.rating.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.takehome.delbo.core.rating.model.RatePlan;
import com.takehome.delbo.core.rating.model.Subscriber;
import com.takehome.delbo.spi.rating.cache.RatePlanCacheSPI;
import com.takehome.delbo.spi.rating.cache.SubscriberCacheSPI;
import com.takehome.delbo.spi.rating.cache.impl.RatePlanCaffeineCacheSPI;
import com.takehome.delbo.spi.rating.cache.impl.SubscriberRedisCacheSPI;
import com.takehome.delbo.spi.rating.mapper.RatingSPIMapper;
import com.takehome.delbo.spi.rating.repository.RatePlanSPI;
import com.takehome.delbo.spi.rating.repository.SubscriberSPI;
import com.takehome.delbo.spi.rating.repository.impl.RatePlanSqlSPI;
import com.takehome.delbo.spi.rating.repository.impl.SubscriberSqlSPI;
import com.takehome.delbo.spi.rating.repository.jpa.RatePlanJPARepository;
import com.takehome.delbo.spi.rating.repository.jpa.SubscriberJPARepository;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.util.concurrent.TimeUnit;

@Configuration
public class RatingSPIConfig {

	@Bean
	public SubscriberSPI subscriberSPI( EntityManager entityManager, SubscriberJPARepository jpaRepository, RatingSPIMapper spiMapper ) {
		return new SubscriberSqlSPI( jpaRepository, spiMapper, entityManager );
	}

	@Bean
	public RatePlanSPI ratePlanSPI( RatePlanJPARepository jpaRepository, RatingSPIMapper spiMapper ) {
		return new RatePlanSqlSPI( jpaRepository, spiMapper );
	}


	@Bean
	RatePlanCacheSPI ratePlanCacheSPI( @Value( "${cache.ratePlan.ttl-seconds:300}" ) long ttl,
			RatePlanSPI ratePlanSPI ) {
		Cache<Long, RatePlan> ratePlanCache = Caffeine.newBuilder()
				.maximumSize( 1000 )
				.initialCapacity( 500 )
				.expireAfterWrite( ttl, TimeUnit.SECONDS )
				.build( key -> {
					throw new IllegalStateException( "RatePlan not preloaded: " + key );
				} );

		return new RatePlanCaffeineCacheSPI( ratePlanSPI, ratePlanCache );
	}


	@Bean
	public SubscriberCacheSPI subscriberCacheSPI(
			ReactiveRedisTemplate<String, Subscriber> reactiveRedisTemplate,
			SubscriberSPI subscriberSPI,
			@Value( "${cache.redis.subscriber-prefix:subscriber:}" ) String prefix ) {

		return new SubscriberRedisCacheSPI( reactiveRedisTemplate, subscriberSPI, prefix );
	}

	@Bean
	public ReactiveRedisTemplate<String, Subscriber> reactiveRedisTemplate(
			ReactiveRedisConnectionFactory factory ) {

		RedisSerializationContext.SerializationPair<String> keySerializer =
				RedisSerializationContext.SerializationPair.fromSerializer( new StringRedisSerializer() );

		Jackson2JsonRedisSerializer<Subscriber> valueSerializer =
				new Jackson2JsonRedisSerializer<>( Subscriber.class );

		RedisSerializationContext.SerializationPair<Subscriber> valueSerializationPair =
				RedisSerializationContext.SerializationPair.fromSerializer( valueSerializer );

		RedisSerializationContext<String, Subscriber> context = RedisSerializationContext
				.<String, Subscriber> newSerializationContext( keySerializer )
				.value( valueSerializationPair )
				.build();

		return new ReactiveRedisTemplate<>( factory, context );
	}

}
