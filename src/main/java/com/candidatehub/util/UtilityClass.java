package com.candidatehub.util;

public class UtilityClass {

	public static String normalize(String value) {
		return value == null ? "" : value.trim().toLowerCase();
	}

}
