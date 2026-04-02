package com.takehome.delbo.core.rating;


import com.takehome.delbo.core.rating.model.Cdr;
import com.takehome.delbo.core.rating.model.RatingEvaluation;
import reactor.core.publisher.Mono;

public interface RatingService {

	Mono<RatingEvaluation> evaluateCdr( final Cdr cdr );
}
