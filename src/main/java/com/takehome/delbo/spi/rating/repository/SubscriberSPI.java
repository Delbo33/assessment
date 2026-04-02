package com.takehome.delbo.spi.rating.repository;

import com.takehome.delbo.core.rating.model.Subscriber;
import reactor.core.publisher.Mono;

public interface SubscriberSPI {

	Mono<Subscriber> findByMsisdn( String msisdn );

	Mono<Subscriber> save( Subscriber subscriber );

	Mono<Subscriber> decrementCredit( String msisdn, long cost, long version );


}
