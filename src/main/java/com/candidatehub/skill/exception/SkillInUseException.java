package com.candidatehub.skill.exception;

public class SkillInUseException  extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public SkillInUseException(String message) {
		super(message);
	}
}
