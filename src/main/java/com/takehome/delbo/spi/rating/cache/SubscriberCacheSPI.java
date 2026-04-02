package com.takehome.delbo.spi.rating.cache;


import com.takehome.delbo.core.rating.model.Subscriber;
import reactor.core.publisher.Mono;

public interface SubscriberCacheSPI {

	Mono<Subscriber> getSubscriber( String msisdn );

	Mono<Subscriber> decrementCredit( String msisdn, long cost, long credit, long version );
}
