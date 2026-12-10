package com.candidatehub.skill.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.candidatehub.candidate.entity.Skill;
import com.candidatehub.skill.repo.SkillRepository;

@ExtendWith(MockitoExtension.class)
class SkillResolverTest {

	@Mock
	private SkillRepository skillRepository;

	@InjectMocks
	private SkillResolver skillResolver;

	@Test
	void findOrCreate_emptyOrBlankInput_returnsEmptyWithoutDbCalls() {
		Set<Skill> result = skillResolver.findOrCreate(List.of("  ", ""));

		assertThat(result).isEmpty();
		verifyNoInteractions(skillRepository);
	}

	@Test
	void findOrCreate_normalizesDeduplicatesAndCreatesOnlyMissingSkills() {
		Skill existingJava = new Skill(1L, "java");
		Skill createdSpring = new Skill(2L, "spring");

		when(skillRepository.findBySkillNameIn(Set.of("java", "spring")))
				.thenReturn(new HashSet<>(Set.of(existingJava)));
		when(skillRepository.saveAll(anyList())).thenReturn(List.of(createdSpring));

		Set<Skill> result = skillResolver.findOrCreate(List.of(" Java ", "java", "SPRING"));

		assertThat(result).extracting(Skill::getSkillName).containsExactlyInAnyOrder("java", "spring");

		@SuppressWarnings("unchecked")
		ArgumentCaptor<List<Skill>> toCreateCaptor = ArgumentCaptor.forClass(List.class);
		verify(skillRepository).saveAll(toCreateCaptor.capture());
		assertThat(toCreateCaptor.getValue()).extracting(Skill::getSkillName).containsExactly("spring");
	}

	@Test
	void findOrCreate_allSkillsAlreadyExist_savesNothing() {
		Skill existingJava = new Skill(1L, "java");
		when(skillRepository.findBySkillNameIn(Set.of("java"))).thenReturn(new HashSet<>(Set.of(existingJava)));
		when(skillRepository.saveAll(List.of())).thenReturn(List.of());

		Set<Skill> result = skillResolver.findOrCreate(List.of("JAVA"));

		assertThat(result).containsExactly(existingJava);
		verify(skillRepository, never()).save(org.mockito.ArgumentMatchers.any());
	}
}
