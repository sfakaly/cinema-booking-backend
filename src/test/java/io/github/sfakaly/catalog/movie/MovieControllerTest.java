package io.github.sfakaly.catalog.movie;

import io.github.sfakaly.catalog.movie.dto.MovieCreateRequest;
import io.github.sfakaly.catalog.movie.dto.MoviePatchRequest;
import io.github.sfakaly.catalog.movie.dto.MovieResponse;
import io.github.sfakaly.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.AutoConfigureJsonTesters;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;

import java.util.List;

import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MovieController.class)
@AutoConfigureJsonTesters
class MovieControllerTest {

    private static final String BASE_URL = "/api/v1/movies";

    private static final String MOVIE_TITLE = "test title";
    private static final String MOVIE_DESCRIPTION = "test description";
    private static final String UPDATED_MOVIE_TITLE = "changed test title";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JacksonTester<MovieCreateRequest> movieCreateRequestJson;

    @Autowired
    private JacksonTester<MoviePatchRequest> moviePatchRequestJson;

    @Autowired
    private JacksonTester<MovieResponse> movieResponseJson;

    @Autowired
    private JacksonTester<PagedModel<MovieResponse>> moviePageJson;

    @MockitoBean
    private MovieService movieService;

    @Test
    void findById_whenMovieExists_returnsMovie() throws Exception {
        Long movieId = 250L;
        MovieResponse expectedResponse = movieResponse(movieId, MOVIE_TITLE);

        given(movieService.findById(movieId)).willReturn(expectedResponse);

        String expectedJson = movieResponseJson.write(expectedResponse).getJson();

        mockMvc.perform(get(BASE_URL + "/{id}", movieId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedJson, JsonCompareMode.STRICT));

        then(movieService).should().findById(movieId);
    }

    @Test
    void findById_whenMovieDoesNotExist_returnsNotFound() throws Exception {
        Long movieId = 999L;

        given(movieService.findById(movieId)).willThrow(new ResourceNotFoundException("Movie with %d id not found".formatted(movieId)));

        mockMvc.perform(get(BASE_URL + "/{id}", movieId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(expectNotFound(movieId));

        then(movieService).should().findById(movieId);
    }

    @Test
    void findAll_returnsMovieList() throws Exception {
        List<MovieResponse> content = List.of(
                movieResponse(250L, "test 1"),
                movieResponse(251L, "test 2")
        );

        Pageable pageable = PageRequest.of(0, 20, Sort.by("id").ascending());
        Page<MovieResponse> expectedPage = new PageImpl<>(content, pageable, 2);

        given(movieService.findAll(pageable)).willReturn(expectedPage);

        String expectedJson = moviePageJson.write(new PagedModel<>(expectedPage)).getJson();

        mockMvc.perform(get(BASE_URL)
                        .param("page", "0")
                        .param("size", "20")
                        .param("sort", "id,asc")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedJson, JsonCompareMode.STRICT));

        then(movieService).should().findAll(pageable);
    }

    @Test
    void create_whenRequestIsValid_returnsMovie() throws Exception {
        MovieCreateRequest request = new MovieCreateRequest(MOVIE_TITLE, MOVIE_DESCRIPTION, AgeRating.ANY, 1000);
        MovieResponse expectedResponse = movieResponse(250L, MOVIE_TITLE);

        given(movieService.create(request)).willReturn(expectedResponse);

        String requestJson = movieCreateRequestJson.write(request).getJson();
        String expectedJson = movieResponseJson.write(expectedResponse).getJson();

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedJson, JsonCompareMode.STRICT));

        then(movieService).should().create(request);
    }

    @Test
    void delete_whenMovieExists_deletesMovie() throws Exception {
        Long movieId = 250L;

        mockMvc.perform(delete(BASE_URL + "/{id}", movieId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        then(movieService).should().delete(movieId);
    }

    @Test
    void delete_whenMovieDoesNotExist_returnsNotFound() throws Exception {
        Long movieId = 999L;

        willThrow(new ResourceNotFoundException("Movie with %d id not found".formatted(movieId))).given(movieService).delete(movieId);

        mockMvc.perform(delete(BASE_URL + "/{id}", movieId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(expectNotFound(movieId));

        then(movieService).should().delete(movieId);
    }

    @Test
    void patch_whenMovieExists_returnsMovieResponse() throws Exception {
        Long movieId = 250L;
        MoviePatchRequest request = new MoviePatchRequest(UPDATED_MOVIE_TITLE, MOVIE_DESCRIPTION, AgeRating.ANY, 1000);
        MovieResponse expectedResponse = movieResponse(movieId, UPDATED_MOVIE_TITLE);

        given(movieService.patch(movieId, request)).willReturn(expectedResponse);

        String requestJson = moviePatchRequestJson.write(request).getJson();
        String expectedJson = movieResponseJson.write(expectedResponse).getJson();

        mockMvc.perform(patch(BASE_URL + "/{id}", movieId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedJson, JsonCompareMode.STRICT));

        then(movieService).should().patch(movieId, request);
    }

    @Test
    void patch_whenMovieDoesNotExist_returnsNotFound() throws Exception {
        Long movieId = 999L;
        MoviePatchRequest request = new MoviePatchRequest(UPDATED_MOVIE_TITLE, MOVIE_DESCRIPTION, AgeRating.ANY, 1000);

        given(movieService.patch(movieId, request)).willThrow(new ResourceNotFoundException("Movie with %d id not found".formatted(movieId)));

        String requestJson = moviePatchRequestJson.write(request).getJson();

        mockMvc.perform(patch(BASE_URL + "/{id}", movieId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(expectNotFound(movieId));

        then(movieService).should().patch(movieId, request);
    }

    private static MovieResponse movieResponse(Long id, String title) {
        return new MovieResponse(id, title, MOVIE_DESCRIPTION, AgeRating.ANY, 1000);
    }

    private static ResultMatcher expectNotFound(Long id) {
        return result -> {
            status().isNotFound().match(result);
            content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON).match(result);
            jsonPath("$.status").value(404).match(result);
            jsonPath("$.error").value("Not Found").match(result);
            jsonPath("$.message").value("Movie with %s id not found".formatted(id)).match(result);
            jsonPath("$.timestamp").value(notNullValue()).match(result);
        };
    }
}
