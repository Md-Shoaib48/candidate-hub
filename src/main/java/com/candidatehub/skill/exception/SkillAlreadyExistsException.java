package com.candidatehub.skill.exception;

public class SkillAlreadyExistsException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public SkillAlreadyExistsException(String message) {
		super(message);
	}

	public SkillAlreadyExistsException(String message, Throwable cause) {
		super(message, cause);
	}

}
