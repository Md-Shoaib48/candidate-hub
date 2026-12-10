package com.candidatehub.skill.repo;

import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.candidatehub.candidate.entity.Skill;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

	boolean existsBySkillName(String name);

	Page<Skill> findBySkillNameContaining(String term, Pageable pageable);

	Set<Skill> findBySkillNameIn(Set<String> skills);

}
