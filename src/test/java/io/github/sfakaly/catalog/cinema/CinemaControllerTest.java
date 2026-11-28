package io.github.sfakaly.catalog.cinema;

import io.github.sfakaly.catalog.cinema.dto.CinemaCreateRequest;
import io.github.sfakaly.catalog.cinema.dto.CinemaPatchRequest;
import io.github.sfakaly.catalog.cinema.dto.CinemaResponse;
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

@WebMvcTest(CinemaController.class)
@AutoConfigureJsonTesters
class CinemaControllerTest {

    private final static String BASE_URL = "/api/v1/cinemas";

    private static final String CINEMA_NAME = "test name";
    private static final String CINEMA_ADDRESS = "test address name";
    private static final String UPDATED_CINEMA_NAME = "changed test name";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JacksonTester<CinemaCreateRequest> cinemaCreateRequestJson;

    @Autowired
    private JacksonTester<CinemaPatchRequest> cinemaPatchRequestJson;

    @Autowired
    private JacksonTester<CinemaResponse> cinemaResponseJson;

    @Autowired
    private JacksonTester<PagedModel<CinemaResponse>> cinemaPageJson;

    @MockitoBean
    private CinemaService cinemaService;

    @Test
    void findById_whenCinemaExists_returnsCinema() throws Exception {
        Integer cinemaId = 100;
        CinemaResponse expectedResponse = cinemaResponse(cinemaId, CINEMA_NAME);

        given(cinemaService.findById(cinemaId)).willReturn(expectedResponse);

        String expectedJson = cinemaResponseJson.write(expectedResponse).getJson();

        mockMvc.perform(get(BASE_URL + "/{id}", cinemaId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedJson, JsonCompareMode.STRICT));

        then(cinemaService).should().findById(cinemaId);
    }

    @Test
    void findById_whenCinemaDoesNotExist_returnsNotFound() throws Exception {
        Integer cinemaId = 999;

        given(cinemaService.findById(cinemaId)).willThrow(new ResourceNotFoundException("Cinema with %d id not found".formatted(cinemaId)));

        mockMvc.perform(get(BASE_URL + "/{id}", cinemaId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(expectNotFound(cinemaId));

        then(cinemaService).should().findById(cinemaId);
    }

    @Test
    void findAll_returnsCinemaList() throws Exception {
        List<CinemaResponse> content = List.of(
                cinemaResponse(100, "test 1"),
                cinemaResponse(101, "test 2")
        );

        Pageable pageable = PageRequest.of(0, 20, Sort.by("id").ascending());
        Page<CinemaResponse> expectedPage = new PageImpl<>(content, pageable, 2);

        given(cinemaService.findAll(pageable)).willReturn(expectedPage);

        String expectedJson = cinemaPageJson.write(new PagedModel<>(expectedPage)).getJson();

        mockMvc.perform(get(BASE_URL)
                        .param("page", "0")
                        .param("size", "20")
                        .param("sort", "id,asc")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedJson, JsonCompareMode.STRICT));

        then(cinemaService).should().findAll(pageable);
    }

    @Test
    void create_whenRequestIsValid_returnsCinema() throws Exception {
        CinemaCreateRequest request = new CinemaCreateRequest(CINEMA_NAME, CINEMA_ADDRESS);
        CinemaResponse expectedResponse = cinemaResponse(100, CINEMA_NAME);

        given(cinemaService.create(request)).willReturn(expectedResponse);

        String requestJson = cinemaCreateRequestJson.write(request).getJson();
        String expectedJson = cinemaResponseJson.write(expectedResponse).getJson();

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedJson, JsonCompareMode.STRICT));

        then(cinemaService).should().create(request);
    }

    @Test
    void delete_whenCinemaExists_deletesCinema() throws Exception {
        Integer cinemaId = 100;

        mockMvc.perform(delete(BASE_URL + "/{id}", cinemaId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        then(cinemaService).should().delete(cinemaId);
    }

    @Test
    void delete_whenCinemaDoesNotExist_returnsNotFound() throws Exception {
        Integer cinemaId = 999;

        willThrow(new ResourceNotFoundException("Cinema with %d id not found".formatted(cinemaId))).given(cinemaService).delete(cinemaId);

        mockMvc.perform(delete(BASE_URL + "/{id}", cinemaId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(expectNotFound(cinemaId));

        then(cinemaService).should().delete(cinemaId);
    }

    @Test
    void patch_whenCinemaExists_returnsCinema() throws Exception {
        Integer cinemaId = 100;

        CinemaPatchRequest request = new CinemaPatchRequest(UPDATED_CINEMA_NAME, CINEMA_ADDRESS);
        CinemaResponse expectedResponse = cinemaResponse(cinemaId, UPDATED_CINEMA_NAME);

        given(cinemaService.patch(cinemaId, request)).willReturn(expectedResponse);

        String requestJson = cinemaPatchRequestJson.write(request).getJson();
        String expectedJson = cinemaResponseJson.write(expectedResponse).getJson();

        mockMvc.perform(patch(BASE_URL + "/{id}", cinemaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedJson, JsonCompareMode.STRICT));

        then(cinemaService).should().patch(cinemaId, request);
    }

    @Test
    void patch_whenCinemaDoesNotExist_returnsNotFound() throws Exception {
        Integer cinemaId = 999;
        CinemaPatchRequest request = new CinemaPatchRequest(UPDATED_CINEMA_NAME, CINEMA_ADDRESS);

        given(cinemaService.patch(cinemaId, request)).willThrow(new ResourceNotFoundException("Cinema with %d id not found".formatted(cinemaId)));

        String requestJson = cinemaPatchRequestJson.write(request).getJson();

        mockMvc.perform(patch(BASE_URL + "/{id}", cinemaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(expectNotFound(cinemaId));

        then(cinemaService).should().patch(cinemaId, request);
    }

    private static CinemaResponse cinemaResponse(Integer id, String name) {
        return new CinemaResponse(id, name, CINEMA_ADDRESS);
    }

    private static ResultMatcher expectNotFound(Integer id) {
        return result -> {
            status().isNotFound().match(result);
            content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON).match(result);
            jsonPath("$.status").value(404).match(result);
            jsonPath("$.error").value("Not Found").match(result);
            jsonPath("$.message").value("Cinema with %s id not found".formatted(id)).match(result);
            jsonPath("$.timestamp").value(notNullValue()).match(result);
        };
    }
}