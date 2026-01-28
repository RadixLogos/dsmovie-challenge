package com.devsuperior.dsmovie.services;

import com.devsuperior.dsmovie.entities.UserEntity;
import com.devsuperior.dsmovie.projections.UserDetailsProjection;
import com.devsuperior.dsmovie.repositories.UserRepository;
import com.devsuperior.dsmovie.tests.UserDetailsFactory;
import com.devsuperior.dsmovie.tests.UserFactory;
import com.devsuperior.dsmovie.utils.CustomUserUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
@ContextConfiguration
public class UserServiceTests {

	@InjectMocks
	private UserService service;
	@Mock
	private UserRepository userRepository;
	@Mock
	private CustomUserUtil customUserUtil;
	private UserEntity existingUser;
	private List<UserDetailsProjection> userDetails;
	private String unexistingUsername;
	@BeforeEach
	void setUp(){
		existingUser = UserFactory.createUserEntity();
		userDetails = UserDetailsFactory.createCustomClientUser(existingUser.getUsername());
		when(userRepository.findByUsername(existingUser.getUsername())).thenReturn(Optional.of(existingUser));
		when(userRepository.findByUsername(unexistingUsername)).thenReturn(Optional.empty()).thenThrow(UsernameNotFoundException.class);
		when(userRepository.searchUserAndRolesByUsername(existingUser.getUsername())).thenReturn(userDetails);
		when(userRepository.searchUserAndRolesByUsername(unexistingUsername)).thenReturn(List.of()).thenThrow(UsernameNotFoundException.class);
	}
	@Test
	public void authenticatedShouldReturnUserEntityWhenUserExists() {
		when(customUserUtil.getLoggedUsername()).thenReturn(existingUser.getUsername());
		var response = service.authenticated();
		Assertions.assertNotNull(response);
		assertEquals(existingUser.getId(),response.getId());
		assertEquals(existingUser.getUsername(),response.getUsername());
		assertEquals(existingUser.getName(),response.getName());
		assertEquals(existingUser.getPassword(),response.getPassword());
	}

	@Test
	public void authenticatedShouldThrowUsernameNotFoundExceptionWhenUserDoesNotExists() {
		assertThrows(UsernameNotFoundException.class,()->{
			service.authenticated();
		});
	}

	@Test
	public void loadUserByUsernameShouldReturnUserDetailsWhenUserExists() {
		var response = service.loadUserByUsername(existingUser.getUsername());
		Assertions.assertNotNull(response);
		assertEquals(userDetails.getFirst().getUsername(),response.getUsername());
		assertEquals(userDetails.getFirst().getPassword(),response.getPassword());
		assertEquals(userDetails.getFirst().getAuthority(),response.getAuthorities().stream().findFirst().get().getAuthority());

	}

	@Test
	public void loadUserByUsernameShouldThrowUsernameNotFoundExceptionWhenUserDoesNotExists() {
		assertThrows(UsernameNotFoundException.class,()->{
			service.loadUserByUsername(unexistingUsername);
		});
	}
}
