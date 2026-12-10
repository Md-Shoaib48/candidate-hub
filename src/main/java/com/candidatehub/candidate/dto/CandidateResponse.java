package com.candidatehub.candidate.dto;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import com.candidatehub.candidate.constants.CandidateStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CandidateResponse {

	private UUID id;

	private String firstName;

	private String lastName;

	private String email;

	private Long phone;

	private String currentTitle;

	private String currentCompany;

	private String city;

	private String country;

	@Builder.Default
	private Float yearsOfExperience = 0f;

	@Builder.Default
	private CandidateStatus status = CandidateStatus.NEW;

	private LocalDateTime createdAt;

	private LocalDateTime lastUpdatedAt;

	@Builder.Default
	private Set<SkillDto> skillSet = new HashSet<>();

}
