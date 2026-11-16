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
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class CinemaServiceTest {

    @Mock
    private CinemaRepository cinemaRepository;

    @Mock
    private CinemaMapper cinemaMapper;

    @InjectMocks
    private CinemaService cinemaService;

    @Test
    void findById_whenCinemaExists_returnsCinemaResponse() {
        Integer id = 100;

        Cinema cinema = cinema(id);
        CinemaResponse expectedResponse = cinemaResponse(id, "test name");

        given(cinemaRepository.findById(id)).willReturn(Optional.of(cinema));
        given(cinemaMapper.toResponse(cinema)).willReturn(expectedResponse);

        CinemaResponse actualCinemaResponse = cinemaService.findById(id);

        assertEquals(expectedResponse, actualCinemaResponse);

        then(cinemaRepository).should().findById(id);
        then(cinemaMapper).should().toResponse(cinema);
    }

    @Test
    void findById_whenCinemaDoesNotExist_throwsResourceNotFoundException() {
        Integer id = 999;

        given(cinemaRepository.findById(id)).willReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () ->
                cinemaService.findById(id));

        assertEquals("Cinema with %d id not found".formatted(id), ex.getMessage());

        then(cinemaRepository).should().findById(id);
        then(cinemaMapper).shouldHaveNoInteractions();
    }

    @Test
    void findAll_returnsCinemaResponsePage() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("id").ascending());
        Cinema cinema = cinema(100);
        CinemaResponse expectedResponse = cinemaResponse(100, "test name");

        Page<Cinema> cinemaPage = new PageImpl<>(List.of(cinema), pageable, 1);
        Page<CinemaResponse> expectedPage = new PageImpl<>(List.of(expectedResponse), pageable, 1);

        given(cinemaRepository.findAll(pageable)).willReturn(cinemaPage);
        given(cinemaMapper.toResponse(cinema)).willReturn(expectedResponse);

        Page<CinemaResponse> actualPage = cinemaService.findAll(pageable);

        assertNotNull(actualPage);
        assertEquals(expectedPage, actualPage);

        then(cinemaRepository).should().findAll(pageable);
        then(cinemaMapper).should().toResponse(cinema);
    }

    @Test
    void create_validDto_returnsCinemaResponse() {

        CinemaCreateRequest dto = new CinemaCreateRequest("test name", "test address");
        Cinema cinema = cinema(null);
        Cinema savedCinema = cinema(100);
        CinemaResponse expectedResponse = cinemaResponse(100, "test name");

        given(cinemaMapper.toEntity(dto)).willReturn(cinema);
        given(cinemaRepository.save(cinema)).willReturn(savedCinema);
        given(cinemaMapper.toResponse(savedCinema)).willReturn(expectedResponse);

        CinemaResponse actualResponse = cinemaService.create(dto);

        assertEquals(expectedResponse, actualResponse);

        then(cinemaMapper).should().toEntity(dto);
        then(cinemaRepository).should().save(cinema);
        then(cinemaMapper).should().toResponse(savedCinema);
    }

    @Test
    void delete_whenCinemaExists_deletesCinema() {
        Integer id = 100;
        Cinema cinema = cinema(id);

        given(cinemaRepository.findById(id)).willReturn(Optional.of(cinema));

        cinemaService.delete(id);

        then(cinemaRepository).should().findById(id);
        then(cinemaRepository).should().delete(cinema);
    }

    @Test
    void delete_whenCinemaDoesNotExist_throwsResourceNotFoundException() {
        Integer id = 999;

        given(cinemaRepository.findById(id)).willReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () ->
                cinemaService.delete(id));

        assertEquals("Cinema with %d id not found".formatted(id), ex.getMessage());

        then(cinemaRepository).should().findById(id);
        then(cinemaRepository).should(never()).delete(any(Cinema.class));
    }

    @Test
    void patch_whenCinemaExists_returnsCinemaResponse() {
        Integer id = 100;

        CinemaPatchRequest dto = new CinemaPatchRequest("changed test name", "test address");
        Cinema cinema = cinema(id);
        CinemaResponse expectedResponse = cinemaResponse(id, "changed test name");

        given(cinemaRepository.findById(id)).willReturn(Optional.of(cinema));
        given(cinemaMapper.toResponse(cinema)).willReturn(expectedResponse);

        CinemaResponse actualResponse = cinemaService.patch(id, dto);

        assertEquals(expectedResponse, actualResponse);

        then(cinemaRepository).should().findById(id);
        then(cinemaMapper).should().patchEntityFromRequest(dto, cinema);
        then(cinemaMapper).should().toResponse(cinema);
    }

    @Test
    void patch_whenCinemaDoesNotExist_throwsResourceNotFoundException() {
        Integer id = 999;

        CinemaPatchRequest dto = new CinemaPatchRequest("changed test name", "test address");

        given(cinemaRepository.findById(id)).willReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () ->
                cinemaService.patch(id, dto));

        assertEquals("Cinema with %d id not found".formatted(id), ex.getMessage());

        then(cinemaRepository).should().findById(id);
        then(cinemaMapper).shouldHaveNoInteractions();
    }

    private static Cinema cinema(Integer id) {
        return new Cinema(id, "test name", "test address");
    }

    private static CinemaResponse cinemaResponse(Integer id, String name) {
        return new CinemaResponse(id, name, "test address");
    }
}
