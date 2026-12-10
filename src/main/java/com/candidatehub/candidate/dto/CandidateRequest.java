package com.candidatehub.candidate.dto;

import java.util.HashSet;
import java.util.Set;

import com.candidatehub.candidate.constants.CandidateStatus;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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

	@NotBlank(message = "First name is required")
	@Size(max = 100, message = "First name cannot exceed 100 characters")
	private String firstName;

	@NotBlank(message = "Last name is required")
	@Size(max = 100, message = "Last name cannot exceed 100 characters")
	private String lastName;

	@NotBlank(message = "Email is required")
	@Email(message = "Email must be a valid email address")
	@Size(max = 250, message = "Email cannot exceed 250 characters")
	private String email;

	@Min(value = 1000000000L, message = "Mobile number must be at least 10 digits")
	@Max(value = 9999999999L, message = "Mobile number must be at most 10 digits")
	private Long phone;

	@Size(max = 150, message = "Current title cannot exceed 150 characters")
	private String currentTitle;

	@Size(max = 150, message = "Current company cannot exceed 150 characters")
	private String currentCompany;

	@Size(max = 100, message = "City cannot exceed 100 characters")
	private String city;

	@Size(max = 100, message = "Country cannot exceed 100 characters")
	private String country;

	@NotNull(message = "Years of experience is required")
	@DecimalMin(value = "0.0", message = "Years of experience must be at least 0")
	@DecimalMax(value = "100.0", message = "Years of experience cannot exceed 100")
	private Float yearsOfExperience = 0f;

	@NotNull(message = "Candidate status is required")
	private CandidateStatus status;

	@Valid
	private Set<SkillDto> skillSet = new HashSet<>();

}
