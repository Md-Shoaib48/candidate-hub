package com.candidatehub.security.dto;

import com.candidatehub.security.entity.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRequest {

	@NotBlank(message = "Username/Email is required")
	@Email(message = "Email must be a valid email address")
	@Size(min = 8, max = 250, message = "Username/Email length should be between 8-250 characters")
	private String username;

	@Size(min = 8, max = 100, message = "Password length should be between 8-100 characters")
	@NotBlank(message = "Password is required")
	private String password;

	@NotNull(message = "Role is required")
	private Role role;

}
