package com.candidatehub.exception;

import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.candidatehub.candidate.dto.Response;
import com.candidatehub.candidate.exception.CandidateAlreadyExistsException;
import com.candidatehub.candidate.exception.CandidateNotFoundException;
import com.candidatehub.candidate.exception.DuplicateEmailException;
import com.candidatehub.candidate.exception.InvalidExperienceRangeException;
import com.candidatehub.constants.AppConstants;
import com.candidatehub.skill.exception.SkillAlreadyExistsException;
import com.candidatehub.skill.exception.SkillInUseException;
import com.candidatehub.skill.exception.SkillNotFoundException;

import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler({ CandidateNotFoundException.class, SkillNotFoundException.class })
	ResponseEntity<Response> resourceNotFound(Exception e) {

		return buildErrorResponse(HttpStatus.NOT_FOUND, e.getMessage());
	}

	@ExceptionHandler(exception = { CandidateAlreadyExistsException.class, SkillAlreadyExistsException.class,
			DuplicateEmailException.class })
	ResponseEntity<Response> conflict(Exception e) {

		return buildErrorResponse(HttpStatus.CONFLICT, e.getMessage());
	}

	@ExceptionHandler({ InvalidRequestException.class, InvalidExperienceRangeException.class, SkillInUseException.class,
			ConstraintViolationException.class, MethodArgumentTypeMismatchException.class })
	ResponseEntity<Response> badRequest(Exception e) {

		return buildErrorResponse(HttpStatus.BAD_REQUEST, e.getMessage());
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	ResponseEntity<Response> unreadableBody(HttpMessageNotReadableException e) {

		return buildErrorResponse(HttpStatus.BAD_REQUEST, "Malformed JSON request or invalid field value.");
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ResponseEntity<Response> validation(MethodArgumentNotValidException e) {

		String msg = e.getBindingResult().getFieldErrors().stream()
				.map(f -> f.getField() + ": " + f.getDefaultMessage()).collect(Collectors.joining("; "));
		return buildErrorResponse(HttpStatus.BAD_REQUEST, msg);
	}

	@ExceptionHandler(Exception.class)
	ResponseEntity<Response> unexpected(Exception e) {

		LOGGER.error("Unexpected error", e);
		return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR,
				"Something went wrong at server side. Please try again later.");
	}

	private ResponseEntity<Response> buildErrorResponse(HttpStatus status, String message) {

		return ResponseEntity.status(status).body(
				Response.builder().status(AppConstants.FAILED).statusCode(status.value()).message(message).build());
	}
}
