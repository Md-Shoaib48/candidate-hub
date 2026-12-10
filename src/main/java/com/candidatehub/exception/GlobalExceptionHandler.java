package com.candidatehub.exception;

import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.candidatehub.candidate.dto.Response;
import com.candidatehub.candidate.exception.CandidateAlreadyExistsException;
import com.candidatehub.candidate.exception.CandidateNotFoundException;
import com.candidatehub.candidate.exception.DuplicateEmailException;
import com.candidatehub.candidate.exception.InvalidExperienceRangeException;
import com.candidatehub.constants.AppConstants;
import com.candidatehub.security.exception.UserAlreadyExistsException;
import com.candidatehub.skill.exception.SkillAlreadyExistsException;
import com.candidatehub.skill.exception.SkillInUseException;
import com.candidatehub.skill.exception.SkillNotFoundException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler({ CandidateNotFoundException.class, SkillNotFoundException.class })
	ResponseEntity<Response> resourceNotFound(Exception e) {

		LOGGER.warn("Resource not found: {}", e.getMessage());
		return buildErrorResponse(HttpStatus.NOT_FOUND, e.getMessage());
	}

	@ExceptionHandler({ CandidateAlreadyExistsException.class, SkillAlreadyExistsException.class,
			DuplicateEmailException.class, UserAlreadyExistsException.class })
	ResponseEntity<Response> conflict(Exception e) {

		LOGGER.warn("Conflict: {}", e.getMessage());
		return buildErrorResponse(HttpStatus.CONFLICT, e.getMessage());
	}

	@ExceptionHandler({ InvalidRequestException.class, InvalidExperienceRangeException.class,
			SkillInUseException.class })
	ResponseEntity<Response> badRequest(Exception e) {

		LOGGER.warn("Bad request: {}", e.getMessage());
		return buildErrorResponse(HttpStatus.BAD_REQUEST, e.getMessage());
	}

	@ExceptionHandler(ConstraintViolationException.class)
	ResponseEntity<Response> constraintViolation(ConstraintViolationException e) {

		String msg = e.getConstraintViolations().stream().map(ConstraintViolation::getMessage)
				.collect(Collectors.joining("; "));
		if (msg.isBlank()) {
			msg = "Invalid request parameter.";
		}
		LOGGER.warn("Constraint violation: {}", msg);
		return buildErrorResponse(HttpStatus.BAD_REQUEST, msg);
	}

	@ExceptionHandler(NoResourceFoundException.class)
	ResponseEntity<Response> noResourceFound(NoResourceFoundException e) {

		LOGGER.warn("Endpoint not found: {}", e.getResourcePath());
		return buildErrorResponse(HttpStatus.NOT_FOUND, "Requested endpoint was not found.");
	}

	@ExceptionHandler(AuthenticationException.class)
	ResponseEntity<Response> unauthorized(AuthenticationException e) {

		String message = (e instanceof BadCredentialsException) ? "Invalid username or password."
				: "Authentication failed or token is missing/invalid.";
		LOGGER.warn("Authentication failure: {}", e.getClass().getSimpleName());
		return buildErrorResponse(HttpStatus.UNAUTHORIZED, message);
	}

	@ExceptionHandler(AccessDeniedException.class)
	ResponseEntity<Response> forbidden(AccessDeniedException e) {

		LOGGER.warn("Access denied: {}", e.getMessage());
		return buildErrorResponse(HttpStatus.FORBIDDEN, "You do not have permission to access this resource.");
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	ResponseEntity<Response> typeMismatch(MethodArgumentTypeMismatchException e) {

		String msg = "Invalid value for parameter '" + e.getName() + "'.";
		LOGGER.warn("Parameter type mismatch on '{}'", e.getName());
		return buildErrorResponse(HttpStatus.BAD_REQUEST, msg);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	ResponseEntity<Response> unreadableBody(HttpMessageNotReadableException e) {

		LOGGER.warn("Unreadable HTTP message body");
		return buildErrorResponse(HttpStatus.BAD_REQUEST, "Malformed JSON request or invalid field value.");
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ResponseEntity<Response> validation(MethodArgumentNotValidException e) {

		String msg = e.getBindingResult().getFieldErrors().stream()
				.map(f -> f.getField() + ": " + f.getDefaultMessage()).collect(Collectors.joining("; "));
		if (msg.isBlank()) {
			msg = e.getBindingResult().getGlobalErrors().stream().map(err -> err.getDefaultMessage())
					.collect(Collectors.joining("; "));
		}
		if (msg.isBlank()) {
			msg = "Validation failed.";
		}
		LOGGER.warn("Validation failed: {}", msg);
		return buildErrorResponse(HttpStatus.BAD_REQUEST, msg);
	}

	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	ResponseEntity<Response> methodNotSupported(HttpRequestMethodNotSupportedException e) {

		String msg = "HTTP method '" + e.getMethod() + "' is not supported for this endpoint.";
		LOGGER.warn("Method not supported: {}", e.getMethod());
		return buildErrorResponse(HttpStatus.METHOD_NOT_ALLOWED, msg);
	}

	@ExceptionHandler(HttpMediaTypeNotSupportedException.class)
	ResponseEntity<Response> mediaTypeNotSupported(HttpMediaTypeNotSupportedException e) {

		LOGGER.warn("Unsupported media type: {}", e.getContentType());
		return buildErrorResponse(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported content type.");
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
