package com.candidatehub.candidate.service;

import java.util.List;

import com.candidatehub.candidate.constants.CandidateStatus;
import com.candidatehub.candidate.dto.CandidateRequest;
import com.candidatehub.candidate.dto.Response;

public interface CandidateService {

	Response saveCandidateDetails(CandidateRequest candidateRequest);

	Response getCandidateDetails(String emailId);

	Response updateCandidateDetails(CandidateRequest candidateRequest);

	Response deleteCandidateDetails(String id);

	Response filterCandidateDetails(String country, String city, Float minExp, Float maxExp,
			List<CandidateStatus> status, List<String> skills, Integer page, Integer pageSize);

}
