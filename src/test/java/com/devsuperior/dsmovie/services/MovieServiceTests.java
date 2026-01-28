package com.devsuperior.dsmovie.services;

import com.devsuperior.dsmovie.dto.MovieDTO;
import com.devsuperior.dsmovie.entities.MovieEntity;
import com.devsuperior.dsmovie.repositories.MovieRepository;
import com.devsuperior.dsmovie.services.exceptions.DatabaseException;
import com.devsuperior.dsmovie.services.exceptions.ResourceNotFoundException;
import com.devsuperior.dsmovie.tests.MovieFactory;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
public class MovieServiceTests {
	
	@InjectMocks
	private MovieService service;
	@Mock
	private MovieRepository movieRepository;
	private List<MovieEntity> movies = new ArrayList<>();
	private  MovieEntity movie;
	private Long existingMovieId;
	private Long unexistingMovieId;
	private Long dependingMovieId;
	@BeforeEach
	void setUp(){
		existingMovieId = 1L;
		dependingMovieId = 2L;
		unexistingMovieId = 200L;
		movie = MovieFactory.createMovieEntity();
		movies.add(movie);
		PageImpl<MovieEntity> pagedMovie = new PageImpl<>(movies);
		when(movieRepository.searchByTitle(any(),any())).thenReturn(pagedMovie);
		when(movieRepository.findById(existingMovieId)).thenReturn(Optional.of(movie));
		when(movieRepository.findById(unexistingMovieId)).thenReturn(Optional.empty()).thenThrow(ResourceNotFoundException.class);
		when(movieRepository.save(any())).thenReturn(movie);
		when(movieRepository.getReferenceById(existingMovieId)).thenReturn(movie);
		when(movieRepository.getReferenceById(unexistingMovieId)).thenThrow(EntityNotFoundException.class).thenThrow(ResourceNotFoundException.class);
		when(movieRepository.existsById(existingMovieId)).thenReturn(true);
		when(movieRepository.existsById(dependingMovieId)).thenReturn(true);
		when(movieRepository.existsById(unexistingMovieId)).thenReturn(false);
		doNothing().when(movieRepository).deleteById(existingMovieId);
		doThrow(DataIntegrityViolationException.class).doThrow(DatabaseException.class).when(movieRepository).deleteById(dependingMovieId);
	}
	@Test
	public void findAllShouldReturnPagedMovieDTO() {
		Pageable pageable = PageRequest.of(0,12);
		var response = service.findAll("", pageable);
		assertNotNull(response);
		assertEquals(movies.getFirst().getId(),response.getContent().getFirst().getId());
		assertEquals(movies.size(),response.getTotalElements());
	}
	
	@Test
	public void findByIdShouldReturnMovieDTOWhenIdExists() {
		var response = service.findById(existingMovieId);
		assertNotNull(response);
		assertEquals(movie.getId(),response.getId());
		assertEquals(movie.getTitle(),response.getTitle());
		assertEquals(movie.getImage(),response.getImage());
		assertEquals(movie.getCount(),response.getCount());
		assertEquals(movie.getScore(),response.getScore());
	}
	
	@Test
	public void findByIdShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
		assertThrows(ResourceNotFoundException.class,()->{
			service.findById(unexistingMovieId);
		});
	}
	
	@Test
	public void insertShouldReturnMovieDTO() {
		var response = service.insert(new MovieDTO(null,"Test Movie", 0.0, 0, "https://www.themoviedb.org/t/p/w533_and_h300_bestv2/jBJWaqoSCiARWtfV0GlqHrcdidd.jpg"));
		assertNotNull(response);
		assertEquals(movie.getId(),response.getId());
		assertEquals(movie.getTitle(),response.getTitle());
		assertEquals(movie.getImage(),response.getImage());
		assertEquals(movie.getCount(),response.getCount());
		assertEquals(movie.getScore(),response.getScore());
	}
	
	@Test
	public void updateShouldReturnMovieDTOWhenIdExists() {
		var response = service.update(existingMovieId,new MovieDTO(null,"Test Movie", 10.0, 0, "https://www.themoviedb.org/t/p/w533_and_h300_bestv2/jBJWaqoSCiARWtfV0GlqHrcdidd.jpg"));
		assertNotNull(response);
		assertEquals(movie.getId(),response.getId());
		assertEquals(movie.getTitle(),response.getTitle());
		assertEquals(movie.getImage(),response.getImage());
		assertEquals(movie.getCount(),response.getCount());
		assertEquals(movie.getScore(),response.getScore());
	}
	
	@Test
	public void updateShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
		assertThrows(ResourceNotFoundException.class,()->{
			service.update(unexistingMovieId,new MovieDTO(movie));
		});
	}
	
	@Test
	public void deleteShouldDoNothingWhenIdExists() {
		service.delete(existingMovieId);
	}
	
	@Test
	public void deleteShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
		assertThrows(ResourceNotFoundException.class,()->{
			service.delete(unexistingMovieId);
		});
	}
	
	@Test
	public void deleteShouldThrowDatabaseExceptionWhenDependentId() {
		assertThrows(DatabaseException.class,()->{
			service.delete(dependingMovieId);
		});
	}
}
