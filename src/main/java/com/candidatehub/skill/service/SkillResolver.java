package com.candidatehub.skill.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.candidatehub.candidate.entity.Skill;
import com.candidatehub.skill.repo.SkillRepository;
import com.candidatehub.util.UtilityClass;

@Component
public class SkillResolver {

	private SkillRepository skillRepository;

	public SkillResolver(SkillRepository skillRepository) {
		this.skillRepository = skillRepository;
	}

	@Transactional
	public Set<Skill> findOrCreate(List<String> rawNames) {

		Set<String> skills = UtilityClass.normalizeSkills(rawNames);
		if (skills.isEmpty()) {
			return new HashSet<>();
		}

		Set<Skill> skillSet = skillRepository.findBySkillNameIn(skills);

		Set<String> existingSkills = skillSet.stream().map(Skill::getSkillName).collect(Collectors.toSet());
		List<Skill> newSkillsToCreate = skills.stream().filter(n -> !existingSkills.contains(n))
				.map(n -> new Skill(null, n)).toList();

		skillSet.addAll(skillRepository.saveAll(newSkillsToCreate));
		return skillSet;
	}
}