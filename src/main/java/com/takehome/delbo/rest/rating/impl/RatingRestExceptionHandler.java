package com.takehome.delbo.rest.rating.impl;

import com.takehome.delbo.core.rating.exception.InsufficientCreditException;
import com.takehome.delbo.rest.rating.model.RatingEvaluationErrorResponse;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RatingRestExceptionHandler {

	@ExceptionHandler( EntityNotFoundException.class )
	public ResponseEntity<RatingEvaluationErrorResponse> handleNotFound( EntityNotFoundException ex ) {
		return ResponseEntity
				.status( HttpStatus.NOT_FOUND )
				.body( RatingEvaluationErrorResponse.builder()
						.code( "ENTITY_NOT_FOUND" )
						.message( ex.getMessage() )
						.build() );
	}

	@ExceptionHandler( InsufficientCreditException.class )
	public ResponseEntity<RatingEvaluationErrorResponse> handleInsufficientCredit( InsufficientCreditException ex ) {
		return ResponseEntity
				.status( HttpStatus.NOT_ACCEPTABLE )
				.body( RatingEvaluationErrorResponse.builder()
						.code( "INSUFFICIENT_CREDIT" )
						.message( ex.getMessage() )
						.build() );
	}

	@ExceptionHandler( Exception.class )
	public ResponseEntity<RatingEvaluationErrorResponse> handleGeneric() {
		return ResponseEntity
				.status( HttpStatus.INTERNAL_SERVER_ERROR )
				.body( RatingEvaluationErrorResponse.builder()
						.code( "INTERNAL_ERROR" )
						.message( "Unexpected error" )
						.build() );
	}
}
