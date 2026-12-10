package com.candidatehub.util;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class UtilityClass {

	public static String normalize(String value) {
		return value == null ? "" : value.trim().toLowerCase();
	}

	public static Set<String> normalizeSkills(List<String> skills) {

		if (skills == null)
			return Collections.emptySet();

		return skills.stream().map(UtilityClass::normalize).filter(s -> !s.isEmpty())
				.collect(Collectors.toCollection(LinkedHashSet::new));
	}
}
