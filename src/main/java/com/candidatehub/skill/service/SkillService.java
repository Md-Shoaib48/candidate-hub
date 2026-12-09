package com.candidatehub.skill.service;

import com.candidatehub.candidate.dto.Response;
import com.candidatehub.candidate.dto.SkillDto;

public interface SkillService {

	Response createSkill(SkillDto request);

	Response getSkill(Long id);

	Response getSkills(String search, int page, int pageSize);

	Response updateSkill(SkillDto request);

	Response deleteSkill(Long id);
}
