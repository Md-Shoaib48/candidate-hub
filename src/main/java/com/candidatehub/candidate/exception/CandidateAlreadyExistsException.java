package com.candidatehub.candidate.exception;

public class CandidateAlreadyExistsException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public CandidateAlreadyExistsException(String messsage) {
		super(messsage);
	}

	public CandidateAlreadyExistsException(String messsage, Throwable cause) {
		super(messsage, cause);
	}

}
