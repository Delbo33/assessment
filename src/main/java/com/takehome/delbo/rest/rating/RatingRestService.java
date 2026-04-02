package com.takehome.delbo.rest.rating;

import com.takehome.delbo.rest.rating.model.CdrRequest;
import com.takehome.delbo.rest.rating.model.RatingEvaluationResponse;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import reactor.core.publisher.Mono;


@RequestMapping( "/rating" )
public interface RatingRestService {

	@PostMapping(
			value = "/evaluate",
			produces = { MediaType.APPLICATION_JSON_VALUE } )
	Mono<ResponseEntity<RatingEvaluationResponse>> evaluateCdrRate( @Valid @RequestBody CdrRequest cdr );
}
