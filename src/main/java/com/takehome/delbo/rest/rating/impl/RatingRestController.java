package com.takehome.delbo.rest.rating.impl;

import com.takehome.delbo.core.rating.RatingService;
import com.takehome.delbo.rest.rating.RatingRestService;
import com.takehome.delbo.rest.rating.mapper.RatingRestMapper;
import com.takehome.delbo.rest.rating.model.CdrRequest;
import com.takehome.delbo.rest.rating.model.RatingEvaluationResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@AllArgsConstructor
public class RatingRestController implements RatingRestService {

	RatingRestMapper mapper;
	RatingService ratingService;

	@Override
	public Mono<ResponseEntity<RatingEvaluationResponse>> evaluateCdrRate( final CdrRequest cdr ) {
		return ratingService.evaluateCdr( mapper.toCdr( cdr ) )
				.map( ratingEvaluation -> ResponseEntity.ok( mapper.toRatingEvaluationResponse( ratingEvaluation ) ) );
	}
}
