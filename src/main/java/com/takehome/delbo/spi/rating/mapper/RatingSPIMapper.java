package com.takehome.delbo.spi.rating.mapper;

import com.takehome.delbo.core.rating.model.BracketsRatePlan;
import com.takehome.delbo.core.rating.model.FixedRatePlan;
import com.takehome.delbo.core.rating.model.RatePlan;
import com.takehome.delbo.core.rating.model.Subscriber;
import com.takehome.delbo.spi.rating.repository.entity.BracketsRatePlanEntity;
import com.takehome.delbo.spi.rating.repository.entity.FixedRatePlanEntity;
import com.takehome.delbo.spi.rating.repository.entity.RatePlanEntity;
import com.takehome.delbo.spi.rating.repository.entity.SubscriberEntity;
import org.mapstruct.Mapper;

@Mapper
public interface RatingSPIMapper {

	Subscriber toSubscriber( SubscriberEntity subscriber );

	SubscriberEntity toSubscriberEntity( Subscriber subscriber );

	default RatePlan toRatePlan( RatePlanEntity ratePlan ) {
		return switch ( ratePlan ) {
			case BracketsRatePlanEntity bracketsRatePlanEntity -> toBracketsRatePlan( bracketsRatePlanEntity );
			case FixedRatePlanEntity baseRatePlan -> toBaseRatePlan( baseRatePlan );
			default -> throw new IllegalStateException( "Unexpected value: " + ratePlan );
		};
	}

	BracketsRatePlan toBracketsRatePlan( BracketsRatePlanEntity bracketRatePlan );

	FixedRatePlan toBaseRatePlan( FixedRatePlanEntity baseRatePlan );
}
