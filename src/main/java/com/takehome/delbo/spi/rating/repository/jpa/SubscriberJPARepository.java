package com.takehome.delbo.spi.rating.repository.jpa;

import com.takehome.delbo.spi.rating.repository.entity.SubscriberEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubscriberJPARepository extends JpaRepository<SubscriberEntity, String> {

	Optional<SubscriberEntity> findByMsisdn( String msisdn );

}
