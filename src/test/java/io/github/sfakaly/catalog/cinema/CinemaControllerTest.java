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
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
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

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JacksonTester<CinemaCreateRequest> cinemaCreateRequestJson;

    @Autowired
    private JacksonTester<CinemaPatchRequest> cinemaPatchRequestJson;

    @MockitoBean
    private CinemaService cinemaService;

    @Test
    void findById_whenCinemaExists_returnsCinema() throws Exception {
        Integer id = 100;
        CinemaResponse expectedResponse = cinemaResponse(id, "test name");

        given(cinemaService.findById(id)).willReturn(expectedResponse);

        mockMvc.perform(get(BASE_URL + "/{id}", id).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("test name"))
                .andExpect(jsonPath("$.address").value("test address"));

        then(cinemaService).should().findById(id);
    }

    @Test
    void findById_whenCinemaDoesNotExist_returnsNotFound() throws Exception {
        Integer id = 999;

        given(cinemaService.findById(id)).willThrow(new ResourceNotFoundException("Cinema with %d id not found".formatted(id)));

        mockMvc.perform(get(BASE_URL + "/{id}", id).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Cinema with 999 id not found"))
                .andExpect(jsonPath("$.timestamp").value(notNullValue()));

        then(cinemaService).should().findById(id);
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

        mockMvc.perform(get(BASE_URL)
                    .param("page", "0")
                    .param("size", "20")
                    .param("sort", "id,asc")
                    .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").value(hasSize(2)))
                .andExpect(jsonPath("$.content[0].id").value(100))
                .andExpect(jsonPath("$.content[0].name").value("test 1"))
                .andExpect(jsonPath("$.content[1].id").value(101))
                .andExpect(jsonPath("$.content[1].name").value("test 2"))
                .andExpect(jsonPath("$.page.totalElements").value(2))
                .andExpect(jsonPath("$.page.totalPages").value(1));

        then(cinemaService).should().findAll(pageable);
    }

    @Test
    void create_validDto_returnsCinema() throws Exception {
        CinemaCreateRequest dto = new CinemaCreateRequest("test name", "test address");
        CinemaResponse expectedResponse = cinemaResponse(100, "test name");

        given(cinemaService.create(dto)).willReturn(expectedResponse);

        mockMvc.perform(post(BASE_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(cinemaCreateRequestJson.write(dto).getJson())
                    .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.name").value("test name"))
                .andExpect(jsonPath("$.address").value("test address"));

        then(cinemaService).should().create(dto);
    }

    @Test
    void delete_whenCinemaExists_deletesCinema() throws Exception {
        Integer id = 100;

        mockMvc.perform(delete(BASE_URL + "/{id}", id).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        then(cinemaService).should().delete(id);
    }

    @Test
    void delete_whenCinemaDoesNotExist_returnsNotFound() throws Exception {
        Integer id = 999;

        willThrow(new ResourceNotFoundException("Cinema with %d id not found".formatted(id))).given(cinemaService).delete(id);

        mockMvc.perform(delete(BASE_URL + "/{id}", id).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Cinema with 999 id not found"))
                .andExpect(jsonPath("$.timestamp").value(notNullValue()));

        then(cinemaService).should().delete(id);
    }

    @Test
    void patch_whenCinemaExists_returnsCinema() throws Exception {
        Integer id = 100;
        CinemaPatchRequest dto = new CinemaPatchRequest("updated test name", "test address");
        CinemaResponse expectedResponse = cinemaResponse(id, "updated test name");

        given(cinemaService.patch(id, dto)).willReturn(expectedResponse);

        mockMvc.perform(patch(BASE_URL + "/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(cinemaPatchRequestJson.write(dto).getJson())
                    .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("updated test name"))
                .andExpect(jsonPath("$.address").value("test address"));

        then(cinemaService).should().patch(id, dto);
    }

    @Test
    void patch_whenCinemaDoesNotExist_returnsNotFound() throws Exception {
        Integer id = 999;
        CinemaPatchRequest dto = new CinemaPatchRequest("updated test name", "test address");

        given(cinemaService.patch(id, dto)).willThrow(new ResourceNotFoundException("Cinema with %d id not found".formatted(id)));

        mockMvc.perform(patch(BASE_URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cinemaPatchRequestJson.write(dto).getJson())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Cinema with 999 id not found"))
                .andExpect(jsonPath("$.timestamp").value(notNullValue()));

        then(cinemaService).should().patch(id, dto);
    }

    private static CinemaResponse cinemaResponse(Integer id, String name) {
        return new CinemaResponse(id, name, "test address");
    }
}
