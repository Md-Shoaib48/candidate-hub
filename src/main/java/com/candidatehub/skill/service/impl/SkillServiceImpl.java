package com.candidatehub.skill.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.candidatehub.candidate.dto.PageResponse;
import com.candidatehub.candidate.dto.Response;
import com.candidatehub.candidate.dto.SkillDto;
import com.candidatehub.candidate.entity.Skill;
import com.candidatehub.candidate.repository.CandidateRepository;
import com.candidatehub.constants.AppConstants;
import com.candidatehub.exception.InvalidRequestException;
import com.candidatehub.skill.exception.SkillAlreadyExistsException;
import com.candidatehub.skill.exception.SkillInUseException;
import com.candidatehub.skill.exception.SkillNotFoundException;
import com.candidatehub.skill.repo.SkillRepository;
import com.candidatehub.skill.service.SkillService;
import com.candidatehub.util.UtilityClass;

@Service
public class SkillServiceImpl implements SkillService {

	private static final Logger LOGGER = LoggerFactory.getLogger(SkillServiceImpl.class);

	private final SkillRepository skillRepository;
	private final CandidateRepository candidateRepository;

	public SkillServiceImpl(SkillRepository skillRepository, CandidateRepository candidateRepository) {
		this.skillRepository = skillRepository;
		this.candidateRepository = candidateRepository;
	}

	@Override
	@Transactional
	public Response createSkill(SkillDto request) {

		String name = UtilityClass.normalize(request.getSkillName());

		if (skillRepository.existsBySkillName(name)) {
			throw new SkillAlreadyExistsException("Skill already exists [" + name + "]");
		}

		Skill saved;
		try {
			saved = skillRepository.save(new Skill(null, name));
		} catch (DataIntegrityViolationException e) {
			throw new SkillAlreadyExistsException("Skill already exists [" + name + "]");
		}

		LOGGER.info("Skill created :: id: {} name: {}", saved.getId(), saved.getSkillName());

		return Response.builder().message("Skill successfully saved!").status(AppConstants.SUCCESS).build();
	}

	@Override
	public Response getSkill(Long id) {

		Skill skill = findOrThrow(id);

		return Response.builder().message("Skill fetched successfully!").status(AppConstants.SUCCESS)
				.data(new SkillDto(id, skill.getSkillName())).build();
	}

	@Override
	public Response getSkills(String search, int page, int pageSize) {

		Pageable pageable = PageRequest.of(page, pageSize, Sort.by("skillName"));
		String term = UtilityClass.normalize(search);

		Page<Skill> result = term.isEmpty() ? skillRepository.findAll(pageable)
				: skillRepository.findBySkillNameContaining(term, pageable);

		List<SkillDto> skills = new ArrayList<>();
		result.getContent().forEach(e -> skills.add(new SkillDto(e.getId(), e.getSkillName())));

		return Response.builder().message("Skills fetched successfully!").status(AppConstants.SUCCESS)
				.data(PageResponse.build(skills, result)).build();
	}

	@Override
	@Transactional
	public Response updateSkill(SkillDto request) {

		Skill skill = findOrThrow(request.getId());
		String name = UtilityClass.normalize(request.getSkillName());

		if (!skill.getSkillName().equals(name) && skillRepository.existsBySkillName(name)) {
			throw new SkillAlreadyExistsException("Skill already exists: " + name);
		}

		skill.setSkillName(name);

		Skill saved;
		try {
			saved = skillRepository.save(skill);
		} catch (DataIntegrityViolationException e) {
			throw new SkillAlreadyExistsException("Skill already exists: " + name, e);
		}

		LOGGER.info("Skill updated :: id: {} name: {}", saved.getId(), saved.getSkillName());

		return Response.builder().message("Skill successfully modified!").status(AppConstants.SUCCESS).build();
	}

	@Override
	@Transactional
	public Response deleteSkill(Long id) {

		Skill skill = findOrThrow(id);

		if (candidateRepository.existsBySkillSetId(id)) {
			throw new SkillInUseException(
					"Skill is assigned to candidates and cannot be deleted: " + skill.getSkillName());
		}

		skillRepository.delete(skill);

		LOGGER.info("Skill deleted id: {}", id);

		return Response.builder().message("Skill successfully deleted!").status(AppConstants.SUCCESS).build();
	}

	private Skill findOrThrow(Long id) {

		if (id == null) {

			LOGGER.warn("Invalid Skill id!");
			throw new InvalidRequestException("Skill id cannot be null.");
		}

		return skillRepository.findById(id)
				.orElseThrow(() -> new SkillNotFoundException("No skill found for id: " + id));
	}
}
