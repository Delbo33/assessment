package com.takehome.delbo.core.rating.mapper;

import com.takehome.delbo.core.rating.model.RatingEvaluation;
import com.takehome.delbo.core.rating.model.Subscriber;
import org.mapstruct.Mapper;

@Mapper
public interface RatingCoreMapper {

	default RatingEvaluation toRatingEvaluation( Subscriber subscriber, long cost ) {
		return RatingEvaluation.builder()
				.cost( cost )
				.msisdn( subscriber.getMsisdn() )
				.remainingBalance( subscriber.getCredit() )
				.build();
	}
}
