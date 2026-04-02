package com.takehome.delbo.unit.rest.rating.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.takehome.delbo.core.rating.RatingService;
import com.takehome.delbo.core.rating.exception.InsufficientCreditException;
import com.takehome.delbo.core.rating.model.RatingEvaluation;
import com.takehome.delbo.core.rating.model.ServiceType;
import com.takehome.delbo.rest.rating.impl.RatingRestController;
import com.takehome.delbo.rest.rating.impl.RatingRestExceptionHandler;
import com.takehome.delbo.rest.rating.mapper.RatingRestMapper;
import com.takehome.delbo.rest.rating.model.CdrRequest;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

@ExtendWith( MockitoExtension.class )
class RatingRestControllerTest {

	private final RatingRestMapper mapper = Mappers.getMapper( RatingRestMapper.class );
	@Mock
	private RatingService ratingService;
	private RatingRestController ratingRestController;

	private WebTestClient webTestClient;

	@BeforeEach
	void setUp() {
		ratingRestController = new RatingRestController( mapper, ratingService );

		webTestClient = WebTestClient.bindToController( ratingRestController )
				.controllerAdvice( new RatingRestExceptionHandler() )
				.build();
	}

	@Test
	void evaluateCdrRate() {
		CdrRequest request = CdrRequest.builder()
				.msisdn( "3912345678" )
				.serviceType( ServiceType.VOICE )
				.units( 10L )
				.build();

		RatingEvaluation evaluation = RatingEvaluation.builder()
				.msisdn( "3912345678" )
				.cost( 50L )
				.remainingBalance( 1000L )
				.build();

		when( ratingService.evaluateCdr( any() ) ).thenReturn( Mono.just( evaluation ) );

		webTestClient.post()
				.uri( "/rating/evaluate" )
				.contentType( MediaType.APPLICATION_JSON )
				.bodyValue( request )
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath( "$.cost" ).isEqualTo( 50 )
				.jsonPath( "$.msisdn" ).isEqualTo( "3912345678" );
	}

	@Test
	void evaluateCdrRate_entityNotFound() {
		CdrRequest request = CdrRequest.builder()
				.msisdn( "3900000000" )
				.serviceType( ServiceType.SMS )
				.units( 1L )
				.build();

		when( ratingService.evaluateCdr( any() ) )
				.thenReturn( Mono.error( new EntityNotFoundException( "Subscriber not found" ) ) );

		webTestClient.post()
				.uri( "/rating/evaluate" )
				.bodyValue( request )
				.exchange()
				.expectStatus().isNotFound()
				.expectBody()
				.jsonPath( "$.code" ).isEqualTo( "ENTITY_NOT_FOUND" )
				.jsonPath( "$.message" ).isEqualTo( "Subscriber not found" );
	}

	@Test
	void evaluateCdrRate_insufficientCredit() {
		CdrRequest request = CdrRequest.builder()
				.msisdn( "3933344455" )
				.serviceType( ServiceType.DATA )
				.units( 5000L )
				.build();

		when( ratingService.evaluateCdr( any() ) )
				.thenReturn( Mono.error( new InsufficientCreditException( "x" ) ) );

		webTestClient.post()
				.uri( "/rating/evaluate" )
				.bodyValue( request )
				.exchange()
				.expectStatus().isEqualTo( HttpStatus.NOT_ACCEPTABLE )
				.expectBody()
				.jsonPath( "$.code" ).isEqualTo( "INSUFFICIENT_CREDIT" )
				.jsonPath( "$.message" ).isEqualTo( "Subscriber: [x] credit is insufficient" );
	}

	@Test
	void evaluateCdrRate_genericError() {
		CdrRequest request = CdrRequest.builder()
				.msisdn( "3911122233" )
				.serviceType( ServiceType.VOICE )
				.units( 5L )
				.build();

		when( ratingService.evaluateCdr( any() ) )
				.thenReturn( Mono.error( new RuntimeException( "DB Connection Timeout" ) ) );

		webTestClient.post()
				.uri( "/rating/evaluate" )
				.bodyValue( request )
				.exchange()
				.expectStatus().is5xxServerError()
				.expectBody()
				.jsonPath( "$.code" ).isEqualTo( "INTERNAL_ERROR" )
				.jsonPath( "$.message" ).isEqualTo( "Unexpected error" );
	}
}