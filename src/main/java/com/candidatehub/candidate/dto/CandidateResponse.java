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

	private String phone;

	private String currentTitle;

	private String currentCompany;

	private String city;

	private String country;

	private Float yearsOfExperience = 0f;

	private CandidateStatus status = CandidateStatus.NEW;

	private LocalDateTime createdAt;

	private LocalDateTime lastUpdatedAt;

	private Set<SkillDto> skillSet = new HashSet<>();

}
