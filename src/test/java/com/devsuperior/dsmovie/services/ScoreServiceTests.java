package com.devsuperior.dsmovie.services;

import com.devsuperior.dsmovie.dto.MovieDTO;
import com.devsuperior.dsmovie.dto.ScoreDTO;
import com.devsuperior.dsmovie.entities.MovieEntity;
import com.devsuperior.dsmovie.entities.ScoreEntity;
import com.devsuperior.dsmovie.entities.UserEntity;
import com.devsuperior.dsmovie.repositories.MovieRepository;
import com.devsuperior.dsmovie.repositories.ScoreRepository;
import com.devsuperior.dsmovie.services.exceptions.ResourceNotFoundException;
import com.devsuperior.dsmovie.tests.MovieFactory;
import com.devsuperior.dsmovie.tests.ScoreFactory;
import com.devsuperior.dsmovie.tests.UserFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
public class ScoreServiceTests {
	
	@InjectMocks
	private ScoreService service;
	@Mock
	private MovieRepository movieRepository;
	@Mock
	private ScoreRepository scoreRepository;
	@Mock
	private UserService userService;
	private ScoreEntity score;
	private MovieEntity movie;
	private ScoreDTO scoreDTO;
	private UserEntity authenticatedUser;
	private Long unexistingMovieId;
	@BeforeEach
	void setUp(){
		score = ScoreFactory.createScoreEntity();
		movie = MovieFactory.createMovieEntity();
		scoreDTO = ScoreFactory.createScoreDTO();
		movie.addScores(score);
		unexistingMovieId = 200L;
		authenticatedUser = UserFactory.createUserEntity();
		when(movieRepository.findById(movie.getId())).thenReturn(Optional.of(movie));
		when(movieRepository.findById(unexistingMovieId)).thenReturn(Optional.empty()).thenThrow(ResourceNotFoundException.class);
		when(scoreRepository.saveAndFlush(any())).thenReturn(score);
		when(movieRepository.save(any())).thenReturn(movie);
	}
	@Test
	public void saveScoreShouldReturnMovieDTO() {
		when(userService.authenticated()).thenReturn(authenticatedUser);
		var response = service.saveScore(scoreDTO);
		Assertions.assertNotNull(response);
		assertEquals(movie.getScore(),response.getScore());
	}
	
	@Test
	public void saveScoreShouldThrowResourceNotFoundExceptionWhenNonExistingMovieId() {
		when(userService.authenticated()).thenReturn(authenticatedUser);
		ScoreDTO unexistingScore = new ScoreDTO(unexistingMovieId,10.0);
		assertThrows(ResourceNotFoundException.class, ()->{
			service.saveScore(unexistingScore);
		});
	}
}
