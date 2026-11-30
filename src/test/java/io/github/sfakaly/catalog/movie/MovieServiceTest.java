package io.github.sfakaly.catalog.movie;

import io.github.sfakaly.catalog.movie.dto.MovieCreateRequest;
import io.github.sfakaly.catalog.movie.dto.MoviePatchRequest;
import io.github.sfakaly.catalog.movie.dto.MovieResponse;
import io.github.sfakaly.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    private static final String MOVIE_TITLE = "test title";
    private static final String UPDATED_MOVIE_TITLE = "changed test title";

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private MovieMapper movieMapper;

    @InjectMocks
    private MovieService movieService;

    @Test
    void findById_whenMovieExists_returnsMovieResponse() {
        Long movieId = 250L;

        Movie movie = movie(movieId);
        MovieResponse expectedResponse = movieResponse(movieId, MOVIE_TITLE);

        given(movieRepository.findById(movieId)).willReturn(Optional.of(movie));
        given(movieMapper.toResponse(movie)).willReturn(expectedResponse);

        MovieResponse actualResponse = movieService.findById(movieId);

        assertEquals(expectedResponse, actualResponse);

        then(movieRepository).should().findById(movieId);
        then(movieMapper).should().toResponse(movie);
    }

    @Test
    void findById_whenMovieDoesNotExist_throwsResourceNotFoundException() {
        Long movieId = 999L;

        given(movieRepository.findById(movieId)).willReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () ->
                movieService.findById(movieId));

        assertEquals("Movie with id %s was not found".formatted(movieId), exception.getMessage());

        then(movieRepository).should().findById(movieId);
        then(movieMapper).shouldHaveNoInteractions();
    }

    @Test
    void findAll_returnsMovieResponsePage() {
        Long movieId = 250L;

        Pageable pageable = PageRequest.of(0, 20, Sort.by("id").ascending());
        Movie movie = movie(movieId);
        MovieResponse expectedResponse = movieResponse(movieId, MOVIE_TITLE);

        Page<Movie> moviePage = new PageImpl<>(List.of(movie), pageable, 1);
        Page<MovieResponse> expectedPage = new PageImpl<>(List.of(expectedResponse), pageable, 1);

        given(movieRepository.findAll(pageable)).willReturn(moviePage);
        given(movieMapper.toResponse(movie)).willReturn(expectedResponse);

        Page<MovieResponse> actualPage = movieService.findAll(pageable);

        assertEquals(expectedPage, actualPage);

        then(movieRepository).should().findAll(pageable);
        then(movieMapper).should().toResponse(movie);
    }

    @Test
    void create_whenRequestIsValid_returnsMovieResponse() {
        Long movieId = 250L;

        MovieCreateRequest request = new MovieCreateRequest(MOVIE_TITLE, "test description", AgeRating.ANY, 1000);
        Movie movie = movie(null);
        Movie savedMovie = movie(movieId);
        MovieResponse expectedResponse = movieResponse(movieId, MOVIE_TITLE);

        given(movieMapper.toEntity(request)).willReturn(movie);
        given(movieRepository.save(movie)).willReturn(savedMovie);
        given(movieMapper.toResponse(savedMovie)).willReturn(expectedResponse);

        MovieResponse actualResponse = movieService.create(request);

        assertEquals(expectedResponse, actualResponse);

        then(movieMapper).should().toEntity(request);
        then(movieRepository).should().save(movie);
        then(movieMapper).should().toResponse(savedMovie);
    }

    @Test
    void delete_whenMovieExists_deletesMovie() {
        Long movieId = 250L;
        Movie movie = movie(movieId);

        given(movieRepository.findById(movieId)).willReturn(Optional.of(movie));

        movieService.delete(movieId);

        then(movieRepository).should().findById(movieId);
        then(movieRepository).should().delete(movie);
    }

    @Test
    void delete_whenMovieDoesNotExist_throwsResourceNotFoundException() {
        Long movieId = 999L;

        given(movieRepository.findById(movieId)).willReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () ->
                movieService.delete(movieId));

        assertEquals("Movie with id %s was not found".formatted(movieId), exception.getMessage());

        then(movieRepository).should().findById(movieId);
        then(movieRepository).should(never()).delete(any(Movie.class));
    }

    @Test
    void patch_whenMovieExists_returnsMovieResponse() {
        Long movieId = 250L;

        MoviePatchRequest request = new MoviePatchRequest(UPDATED_MOVIE_TITLE, "test description", AgeRating.ANY, 1000);
        Movie movie = movie(movieId);
        MovieResponse expectedResponse = movieResponse(movieId, UPDATED_MOVIE_TITLE);

        given(movieRepository.findById(movieId)).willReturn(Optional.of(movie));
        given(movieMapper.toResponse(movie)).willReturn(expectedResponse);

        MovieResponse actualResponse = movieService.patch(movieId, request);

        assertEquals(expectedResponse, actualResponse);

        then(movieRepository).should().findById(movieId);
        then(movieMapper).should().patchEntityFromRequest(request, movie);
        then(movieMapper).should().toResponse(movie);
    }

    @Test
    void patch_whenMovieDoesNotExist_throwsResourceNotFoundException() {
        Long movieId = 999L;

        MoviePatchRequest request = new MoviePatchRequest(UPDATED_MOVIE_TITLE, "test description", AgeRating.ANY, 1000);

        given(movieRepository.findById(movieId)).willReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () ->
                movieService.patch(movieId, request));

        assertEquals("Movie with id %s was not found".formatted(movieId), exception.getMessage());

        then(movieRepository).should().findById(movieId);
        then(movieMapper).shouldHaveNoInteractions();
    }

    private static Movie movie(Long id) {
        return new Movie(id, "test title", "test description", AgeRating.ANY, 1000);
    }

    private static MovieResponse movieResponse(Long id, String title) {
        return new MovieResponse(id, title, "test description", AgeRating.ANY, 1000);
    }
}
