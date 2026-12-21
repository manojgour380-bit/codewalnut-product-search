package com.codewalnut.catalog.exception;

/** Thrown when search parameters are invalid; mapped to HTTP 400. */
public class InvalidSearchException extends RuntimeException {

	public InvalidSearchException(String message) {
		super(message);
	}
}
