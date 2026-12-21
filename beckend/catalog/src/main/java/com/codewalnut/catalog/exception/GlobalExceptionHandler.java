package com.codewalnut.catalog.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Turns application exceptions into RFC 9457 problem responses. */
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(InvalidSearchException.class)
	public ProblemDetail handleInvalidSearch(InvalidSearchException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
		problem.setTitle("Invalid search request");
		return problem;
	}
}
