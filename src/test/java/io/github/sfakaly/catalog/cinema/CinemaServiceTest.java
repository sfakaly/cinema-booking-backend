package io.github.sfakaly.catalog.cinema;

import io.github.sfakaly.catalog.cinema.dto.CinemaCreateRequest;
import io.github.sfakaly.catalog.cinema.dto.CinemaPatchRequest;
import io.github.sfakaly.catalog.cinema.dto.CinemaResponse;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class CinemaServiceTest {

    private static final String CINEMA_NAME = "test name";
    private static final String UPDATED_CINEMA_NAME = "changed test name";

    @Mock
    private CinemaRepository cinemaRepository;

    @Mock
    private CinemaMapper cinemaMapper;

    @InjectMocks
    private CinemaService cinemaService;

    @Test
    void findById_whenCinemaExists_returnsCinemaResponse() {
        Integer cinemaId = 100;

        Cinema cinema = cinema(cinemaId);
        CinemaResponse expectedResponse = cinemaResponse(cinemaId, CINEMA_NAME);

        given(cinemaRepository.findById(cinemaId)).willReturn(Optional.of(cinema));
        given(cinemaMapper.toResponse(cinema)).willReturn(expectedResponse);

        CinemaResponse actualResponse = cinemaService.findById(cinemaId);

        assertEquals(expectedResponse, actualResponse);

        then(cinemaRepository).should().findById(cinemaId);
        then(cinemaMapper).should().toResponse(cinema);
    }

    @Test
    void findById_whenCinemaDoesNotExist_throwsResourceNotFoundException() {
        Integer cinemaId = 999;

        given(cinemaRepository.findById(cinemaId)).willReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () ->
                cinemaService.findById(cinemaId));

        assertEquals("Cinema with id %s was not found".formatted(cinemaId), exception.getMessage());

        then(cinemaRepository).should().findById(cinemaId);
        then(cinemaMapper).shouldHaveNoInteractions();
    }

    @Test
    void findAll_returnsCinemaResponsePage() {
        Integer cinemaId = 100;

        Pageable pageable = PageRequest.of(0, 20, Sort.by("id").ascending());
        Cinema cinema = cinema(cinemaId);
        CinemaResponse expectedResponse = cinemaResponse(cinemaId, CINEMA_NAME);

        Page<Cinema> cinemaPage = new PageImpl<>(List.of(cinema), pageable, 1);
        Page<CinemaResponse> expectedPage = new PageImpl<>(List.of(expectedResponse), pageable, 1);

        given(cinemaRepository.findAll(pageable)).willReturn(cinemaPage);
        given(cinemaMapper.toResponse(cinema)).willReturn(expectedResponse);

        Page<CinemaResponse> actualPage = cinemaService.findAll(pageable);

        assertEquals(expectedPage, actualPage);

        then(cinemaRepository).should().findAll(pageable);
        then(cinemaMapper).should().toResponse(cinema);
    }

    @Test
    void create_whenRequestIsValid_returnsCinemaResponse() {
        Integer cinemaId = 100;

        CinemaCreateRequest request = new CinemaCreateRequest(CINEMA_NAME, "test address");
        Cinema cinema = cinema(null);
        Cinema savedCinema = cinema(cinemaId);
        CinemaResponse expectedResponse = cinemaResponse(cinemaId, CINEMA_NAME);

        given(cinemaMapper.toEntity(request)).willReturn(cinema);
        given(cinemaRepository.save(cinema)).willReturn(savedCinema);
        given(cinemaMapper.toResponse(savedCinema)).willReturn(expectedResponse);

        CinemaResponse actualResponse = cinemaService.create(request);

        assertEquals(expectedResponse, actualResponse);

        then(cinemaMapper).should().toEntity(request);
        then(cinemaRepository).should().save(cinema);
        then(cinemaMapper).should().toResponse(savedCinema);
    }

    @Test
    void delete_whenCinemaExists_deletesCinema() {
        Integer cinemaId = 100;
        Cinema cinema = cinema(cinemaId);

        given(cinemaRepository.findById(cinemaId)).willReturn(Optional.of(cinema));

        cinemaService.delete(cinemaId);

        then(cinemaRepository).should().findById(cinemaId);
        then(cinemaRepository).should().delete(cinema);
    }

    @Test
    void delete_whenCinemaDoesNotExist_throwsResourceNotFoundException() {
        Integer cinemaId = 999;

        given(cinemaRepository.findById(cinemaId)).willReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () ->
                cinemaService.delete(cinemaId));

        assertEquals("Cinema with id %s was not found".formatted(cinemaId), exception.getMessage());

        then(cinemaRepository).should().findById(cinemaId);
        then(cinemaRepository).should(never()).delete(any(Cinema.class));
    }

    @Test
    void patch_whenCinemaExists_returnsCinemaResponse() {
        Integer cinemaId = 100;

        CinemaPatchRequest request = new CinemaPatchRequest(UPDATED_CINEMA_NAME, "test address");
        Cinema cinema = cinema(cinemaId);
        CinemaResponse expectedResponse = cinemaResponse(cinemaId, UPDATED_CINEMA_NAME);

        given(cinemaRepository.findById(cinemaId)).willReturn(Optional.of(cinema));
        given(cinemaMapper.toResponse(cinema)).willReturn(expectedResponse);

        CinemaResponse actualResponse = cinemaService.patch(cinemaId, request);

        assertEquals(expectedResponse, actualResponse);

        then(cinemaRepository).should().findById(cinemaId);
        then(cinemaMapper).should().patchEntityFromRequest(request, cinema);
        then(cinemaMapper).should().toResponse(cinema);
    }

    @Test
    void patch_whenCinemaDoesNotExist_throwsResourceNotFoundException() {
        Integer cinemaId = 999;

        CinemaPatchRequest request = new CinemaPatchRequest(UPDATED_CINEMA_NAME, "test address");

        given(cinemaRepository.findById(cinemaId)).willReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () ->
                cinemaService.patch(cinemaId, request));

        assertEquals("Cinema with id %s was not found".formatted(cinemaId), exception.getMessage());

        then(cinemaRepository).should().findById(cinemaId);
        then(cinemaMapper).shouldHaveNoInteractions();
    }

    private static Cinema cinema(Integer id) {
        return new Cinema(id, CINEMA_NAME, "test address");
    }

    private static CinemaResponse cinemaResponse(Integer id, String name) {
        return new CinemaResponse(id, name, "test address");
    }
}
