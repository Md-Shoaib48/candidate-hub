package com.candidatehub.candidate.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.candidatehub.candidate.constants.CandidateStatus;
import com.candidatehub.candidate.dto.CandidateRequest;
import com.candidatehub.candidate.dto.Response;
import com.candidatehub.candidate.service.CandidateService;
import com.candidatehub.constants.EndPoints;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Validated
@RestController
@RequestMapping("/api/v1")
public class CandidateController {

	private static final Logger LOGGER = LoggerFactory.getLogger(CandidateController.class);

	private CandidateService candidateService;

	public CandidateController(CandidateService candidateService) {
		super();
		this.candidateService = candidateService;
	}

	@PostMapping(EndPoints.CANDIDATES + "/save")
	public ResponseEntity<Response> saveCandidateDetails(@Valid @RequestBody CandidateRequest candidateRequest) {

		Response response = candidateService.saveCandidateDetails(candidateRequest);
		LOGGER.info("Saved::candidate response: {}", response.getMessage());

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping(EndPoints.CANDIDATES + "/{email}")
	public ResponseEntity<Response> getCandidateDetails(@PathVariable("email") String emailId) {

		Response response = candidateService.getCandidateDetails(emailId);

		return ResponseEntity.ok(response);
	}

	@PutMapping(EndPoints.CANDIDATES + "/update")
	public ResponseEntity<Response> updateCandidateDetails(@Valid @RequestBody CandidateRequest candidateRequest) {

		Response response = candidateService.updateCandidateDetails(candidateRequest);
		return ResponseEntity.ok(response);
	}

	@DeleteMapping(EndPoints.CANDIDATES + "/delete/{id}")
	public ResponseEntity<Response> deleteCandidateDetails(@PathVariable String id) {

		return ResponseEntity.ok(candidateService.deleteCandidateDetails(id));
	}

	@GetMapping(EndPoints.CANDIDATES)
	public ResponseEntity<Response> filterCandidateDetails(@RequestParam(required = false) String country,
			@RequestParam(required = false) String city, @RequestParam(required = false) Float minExp,
			@RequestParam(required = false) Float maxExp, @RequestParam(required = false) List<CandidateStatus> status,
			@RequestParam(required = false) List<String> skills,
			@RequestParam(defaultValue = "0") @Min(value = 0, message = "Page number must be 0 or greater.") Integer page,
			@RequestParam(defaultValue = "35") @Min(value = 1, message = "Page size must be at least 1.") @Max(value = 100, message = "Page size cannot exceed 100.") Integer pageSize) {

		Response response = candidateService.filterCandidateDetails(country, city, minExp, maxExp, status, skills, page,
				pageSize);

		return ResponseEntity.ok(response);
	}

}
