package com.candidatehub.candidate.dto;

import java.util.HashSet;
import java.util.Set;

import com.candidatehub.candidate.constants.CandidateStatus;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CandidateRequest {

	private String id;

	@NotBlank
	@Size(max = 100)
	private String firstName;

	@NotBlank
	@Size(max = 100)
	private String lastName;

	@NotBlank
	@Email
	@Size(max = 250)
	private String email;

	@Size(max = 30)
	private String phone;

	@Size(max = 150)
	private String currentTitle;

	@Size(max = 150)
	private String currentCompany;

	@Size(max = 100)
	private String city;

	@Size(max = 100)
	private String country;

	@NotNull
	private Float yearsOfExperience = 0f;

	@NotNull
	private CandidateStatus status;

	private Set<SkillDto> skillSet = new HashSet<>();

}
