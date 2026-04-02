package com.takehome.delbo.rest.rating.mapper;

import com.takehome.delbo.core.rating.model.Cdr;
import com.takehome.delbo.core.rating.model.RatingEvaluation;
import com.takehome.delbo.rest.rating.model.CdrRequest;
import com.takehome.delbo.rest.rating.model.RatingEvaluationResponse;
import org.mapstruct.Mapper;

@Mapper
public interface RatingRestMapper {

	Cdr toCdr( CdrRequest cdrRequest );

	RatingEvaluationResponse toRatingEvaluationResponse( RatingEvaluation ratingEvaluation );
}
