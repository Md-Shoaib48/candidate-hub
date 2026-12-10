package com.candidatehub.security.service.impl;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.candidatehub.security.entity.UserEntity;
import com.candidatehub.security.repo.UserRepository;
import com.candidatehub.util.UtilityClass;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

	private final UserRepository userRepository;

	public UserDetailsServiceImpl(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

		String normalizedUsername = UtilityClass.normalize(username);
		UserEntity userEntity = userRepository.findByUsername(normalizedUsername)
				.orElseThrow(() -> new UsernameNotFoundException("No User found for given username!"));

		if (userEntity.getRole() == null) {
			throw new UsernameNotFoundException("User has no assigned role!");
		}

		return User.builder().username(userEntity.getUsername()).password(userEntity.getPassword())
				.authorities(List.of(new SimpleGrantedAuthority("ROLE_" + userEntity.getRole().name()))).build();
	}

}
