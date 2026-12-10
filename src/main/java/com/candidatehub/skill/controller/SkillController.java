package com.candidatehub.skill.controller;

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

import com.candidatehub.candidate.dto.Response;
import com.candidatehub.candidate.dto.SkillDto;
import com.candidatehub.constants.EndPoints;
import com.candidatehub.skill.service.SkillService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

@Validated
@RestController
@RequestMapping("/api/v1" + EndPoints.SKILLS)
public class SkillController {

	private final SkillService skillService;

	public SkillController(SkillService skillService) {
		this.skillService = skillService;
	}

	@PostMapping
	public ResponseEntity<Response> createSkill(@Valid @RequestBody SkillDto request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(skillService.createSkill(request));
	}

	@GetMapping("/{id}")
	public ResponseEntity<Response> getSkill(
			@PathVariable @Positive(message = "Skill id must be a positive number.") Long id) {

		return ResponseEntity.ok(skillService.getSkill(id));
	}

	@GetMapping
	public ResponseEntity<Response> getSkills(@RequestParam(required = false) String search,
			@RequestParam(defaultValue = "0") @Min(value = 0, message = "Page number must be 0 or greater.") int page,
			@RequestParam(defaultValue = "50") @Min(value = 1, message = "Page size must be at least 1.") @Max(value = 100, message = "Page size cannot exceed 100.") int pageSize) {

		return ResponseEntity.ok(skillService.getSkills(search, page, pageSize));
	}

	@PutMapping("/update")
	public ResponseEntity<Response> updateSkill(@Valid @RequestBody SkillDto request) {

		return ResponseEntity.ok(skillService.updateSkill(request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Response> deleteSkill(
			@PathVariable @Positive(message = "Skill id must be a positive number.") Long id) {

		return ResponseEntity.ok(skillService.deleteSkill(id));
	}

}
