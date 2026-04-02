package com.takehome.delbo.core.rating.exception;

/**
 * Exception raised when subscriber credit is less then cdr calculated cost
 */
public class InsufficientCreditException extends RuntimeException {

	public InsufficientCreditException( String msisdn ) {
		super( "Subscriber: [%s] credit is insufficient".formatted( msisdn ) );
	}

}
