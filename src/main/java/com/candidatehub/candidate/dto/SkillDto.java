package com.candidatehub.candidate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SkillDto {

	@Positive(message = "Skill id must be a positive number")
	private Long id;

	@NotBlank(message = "Skill name must not be blank")
	@Size(max = 100, message = "Skill name must be at most 100 characters")
	private String skillName;
}
