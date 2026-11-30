package io.github.sfakaly.catalog.hall;

import io.github.sfakaly.catalog.cinema.Cinema;
import io.github.sfakaly.catalog.cinema.CinemaRepository;
import io.github.sfakaly.catalog.cinema.dto.CinemaResponse;
import io.github.sfakaly.catalog.hall.dto.HallCreateRequest;
import io.github.sfakaly.catalog.hall.dto.HallListResponse;
import io.github.sfakaly.catalog.hall.dto.HallPatchRequest;
import io.github.sfakaly.catalog.hall.dto.HallResponse;
import io.github.sfakaly.catalog.hall.type.HallType;
import io.github.sfakaly.catalog.hall.type.HallTypeRepository;
import io.github.sfakaly.catalog.hall.type.dto.HallTypeResponse;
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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class HallServiceTest {

    private static final String HALL_NAME = "test name";
    private static final String UPDATED_HALL_NAME = "changed test name";

    private static final Pageable DEFAULT_PAGEABLE =
            PageRequest.of(0, 20, Sort.by("id").ascending());

    @Mock
    private HallRepository hallRepository;

    @Mock
    private HallMapper hallMapper;

    @Mock
    private CinemaRepository cinemaRepository;

    @Mock
    private HallTypeRepository hallTypeRepository;

    @InjectMocks
    private HallService hallService;

    @Test
    void findById_whenHallExists_returnsHallResponse() {
        Integer hallId = 200;

        Hall hall = hall(hallId);
        HallResponse expectedResponse = hallResponse(hallId, HALL_NAME);

        given(hallRepository.findById(hallId)).willReturn(Optional.of(hall));
        given(hallMapper.toResponse(hall)).willReturn(expectedResponse);

        HallResponse actualResponse = hallService.findById(hallId);

        assertEquals(expectedResponse, actualResponse);

        then(hallRepository).should().findById(hallId);
        then(hallMapper).should().toResponse(hall);
    }

    @Test
    void findById_whenHallDoesNotExist_throwsResourceNotFoundException() {
        Integer hallId = 999;

        given(hallRepository.findById(hallId)).willReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () ->
                hallService.findById(hallId));

        assertEquals("Hall with id %s was not found".formatted(hallId), exception.getMessage());

        then(hallRepository).should().findById(hallId);
        then(hallMapper).shouldHaveNoInteractions();
    }

    @Test
    void findAll_returnsHallListResponsePage() {
        Integer hallId = 200;

        Pageable pageable = DEFAULT_PAGEABLE;
        Hall hall = hall(hallId);
        HallListResponse expectedResponse = hallListResponse(hallId);

        Page<Hall> hallPage = new PageImpl<>(List.of(hall), pageable, 1);
        Page<HallListResponse> expectedPage = new PageImpl<>(List.of(expectedResponse), pageable, 1);

        given(hallRepository.findAll(pageable)).willReturn(hallPage);
        given(hallMapper.toListResponse(hall)).willReturn(expectedResponse);

        Page<HallListResponse> actualPage = hallService.findAll(pageable);

        assertEquals(expectedPage, actualPage);

        then(hallRepository).should().findAll(pageable);
        then(hallMapper).should().toListResponse(hall);
    }

    @Test
    void findAllByCinema_returnsHallListResponsePage() {
        Integer hallId = 200;
        Integer cinemaId = 100;

        Pageable pageable = DEFAULT_PAGEABLE;
        Hall hall = hall(hallId);
        HallListResponse expectedResponse = hallListResponse(hallId);

        Page<Hall> hallPage = new PageImpl<>(List.of(hall), pageable, 1);
        Page<HallListResponse> expectedPage = new PageImpl<>(List.of(expectedResponse), pageable, 1);

        given(cinemaRepository.existsById(cinemaId)).willReturn(true);
        given(hallRepository.findAllByCinema_Id(cinemaId, pageable)).willReturn(hallPage);
        given(hallMapper.toListResponse(hall)).willReturn(expectedResponse);

        Page<HallListResponse> actualPage = hallService.findAllByCinema(cinemaId, pageable);

        assertEquals(expectedPage, actualPage);

        then(cinemaRepository).should().existsById(cinemaId);
        then(hallRepository).should().findAllByCinema_Id(cinemaId, pageable);
        then(hallMapper).should().toListResponse(hall);
    }

    @Test
    void findAllByCinema_whenCinemaDoesNotExist_throwsResourceNotFoundException() {
        Integer cinemaId = 999;
        Pageable pageable = DEFAULT_PAGEABLE;

        given(cinemaRepository.existsById(cinemaId)).willReturn(false);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () ->
                hallService.findAllByCinema(cinemaId, pageable));

        assertEquals("Cinema with id %s was not found".formatted(cinemaId), exception.getMessage());

        then(cinemaRepository).should().existsById(cinemaId);
        then(hallRepository).shouldHaveNoInteractions();
        then(hallMapper).shouldHaveNoInteractions();
    }

    @Test
    void create_whenRequestIsValid_returnsHallResponse() {
        Integer hallId = 200;

        Integer cinemaId = 100;
        Cinema cinema = cinema();

        Integer hallTypeId = 10;
        HallType hallType = hallType();

        HallCreateRequest request = new HallCreateRequest(hallTypeId, HALL_NAME);
        Hall newHall = new Hall(null, null, null, HALL_NAME);
        Hall savedHall = new Hall(hallId, hallType, cinema, HALL_NAME);
        HallResponse expectedResponse = hallResponse(hallId, HALL_NAME);

        given(cinemaRepository.findById(cinemaId)).willReturn(Optional.of(cinema));
        given(hallTypeRepository.findById(hallTypeId)).willReturn(Optional.of(hallType));
        given(hallMapper.toEntity(request)).willReturn(newHall);
        given(hallRepository.save(newHall)).willReturn(savedHall);
        given(hallMapper.toResponse(savedHall)).willReturn(expectedResponse);

        HallResponse actualResponse = hallService.create(cinemaId, request);

        assertEquals(expectedResponse, actualResponse);
        assertSame(cinema, newHall.getCinema());
        assertSame(hallType, newHall.getHallType());

        then(cinemaRepository).should().findById(cinemaId);
        then(hallTypeRepository).should().findById(hallTypeId);
        then(hallMapper).should().toEntity(request);
        then(hallRepository).should().save(newHall);
        then(hallMapper).should().toResponse(savedHall);
    }

    @Test
    void create_whenCinemaDoesNotExist_throwsResourceNotFoundException() {
        Integer cinemaId = 999;
        HallCreateRequest request = new HallCreateRequest(10, HALL_NAME);

        given(cinemaRepository.findById(cinemaId)).willReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () ->
                hallService.create(cinemaId, request));

        assertEquals("Cinema with id %s was not found".formatted(cinemaId), exception.getMessage());

        then(cinemaRepository).should().findById(cinemaId);
        then(hallTypeRepository).shouldHaveNoInteractions();
        then(hallRepository).shouldHaveNoInteractions();
        then(hallMapper).shouldHaveNoInteractions();
    }

    @Test
    void create_whenHallTypeDoesNotExist_throwsResourceNotFoundException() {
        Integer hallTypeId = 999;
        HallCreateRequest request = new HallCreateRequest(hallTypeId, HALL_NAME);

        Integer cinemaId = 100;
        Cinema cinema = cinema();

        given(cinemaRepository.findById(cinemaId)).willReturn(Optional.of(cinema));
        given(hallTypeRepository.findById(hallTypeId)).willReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () ->
                hallService.create(cinemaId, request));

        assertEquals("Hall type with id %s was not found".formatted(hallTypeId), exception.getMessage());

        then(cinemaRepository).should().findById(cinemaId);
        then(hallTypeRepository).should().findById(hallTypeId);
        then(hallRepository).shouldHaveNoInteractions();
        then(hallMapper).shouldHaveNoInteractions();
    }

    @Test
    void delete_whenHallExists_deletesHall() {
        Integer hallId = 200;
        Hall hall = hall(hallId);

        given(hallRepository.findById(hallId)).willReturn(Optional.of(hall));

        hallService.delete(hallId);

        then(hallRepository).should().findById(hallId);
        then(hallRepository).should().delete(hall);
    }

    @Test
    void delete_whenHallDoesNotExist_throwsResourceNotFoundException() {
        Integer hallId = 999;

        given(hallRepository.findById(hallId)).willReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () ->
                hallService.delete(hallId));

        assertEquals("Hall with id %s was not found".formatted(hallId), exception.getMessage());

        then(hallRepository).should().findById(hallId);
        then(hallRepository).should(never()).delete(any(Hall.class));
    }

    @Test
    void patch_whenHallExists_returnsHallResponse() {
        Integer hallId = 200;
        Integer hallTypeId = 10;
        HallType hallType = hallType();

        HallPatchRequest request = new HallPatchRequest(hallTypeId, UPDATED_HALL_NAME);
        Hall hall = hall(hallId);
        HallResponse expectedResponse = hallResponse(hallId, UPDATED_HALL_NAME);

        given(hallRepository.findById(hallId)).willReturn(Optional.of(hall));
        given(hallTypeRepository.findById(hallTypeId)).willReturn(Optional.of(hallType));
        given(hallMapper.toResponse(hall)).willReturn(expectedResponse);

        HallResponse actualResponse = hallService.patch(hallId, request);

        assertEquals(expectedResponse, actualResponse);
        assertSame(hallType, hall.getHallType());

        then(hallRepository).should().findById(hallId);
        then(hallTypeRepository).should().findById(hallTypeId);
        then(hallMapper).should().patchEntityFromRequest(request, hall);
        then(hallMapper).should().toResponse(hall);
    }

    @Test
    void patch_whenHallDoesNotExist_throwsResourceNotFoundException() {
        Integer hallId = 999;

        HallPatchRequest request = new HallPatchRequest(10, UPDATED_HALL_NAME);

        given(hallRepository.findById(hallId)).willReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () ->
                hallService.patch(hallId, request));

        assertEquals("Hall with id %s was not found".formatted(hallId), exception.getMessage());

        then(hallRepository).should().findById(hallId);
        then(hallTypeRepository).shouldHaveNoInteractions();
        then(hallMapper).shouldHaveNoInteractions();
    }

    @Test
    void patch_whenHallTypeDoesNotExist_throwsResourceNotFoundException() {
        Integer hallId = 200;
        Integer hallTypeId = 999;

        Hall hall = hall(hallId);
        HallPatchRequest request = new HallPatchRequest(hallTypeId, UPDATED_HALL_NAME);

        given(hallRepository.findById(hallId)).willReturn(Optional.of(hall));
        given(hallTypeRepository.findById(hallTypeId)).willReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () ->
                hallService.patch(hallId, request));

        assertEquals("Hall type with id %s was not found".formatted(hallTypeId), exception.getMessage());

        then(hallRepository).should().findById(hallId);
        then(hallTypeRepository).should().findById(hallTypeId);
        then(hallMapper).shouldHaveNoInteractions();
    }

    @Test
    void patch_whenHallTypeIdIsNull_doesNotChangeHallType() {
        Integer hallId = 200;
        Hall hall = hall(hallId);
        HallPatchRequest request = new HallPatchRequest(null, UPDATED_HALL_NAME);
        HallResponse expectedResponse = hallResponse(hallId, UPDATED_HALL_NAME);
        HallType originalHallType = hall.getHallType();

        given(hallRepository.findById(hallId)).willReturn(Optional.of(hall));
        given(hallMapper.toResponse(hall)).willReturn(expectedResponse);

        HallResponse actualResponse = hallService.patch(hallId, request);

        assertEquals(expectedResponse, actualResponse);
        assertSame(originalHallType, hall.getHallType());

        then(hallRepository).should().findById(hallId);
        then(hallTypeRepository).shouldHaveNoInteractions();
        then(hallMapper).should().patchEntityFromRequest(request, hall);
        then(hallMapper).should().toResponse(hall);
    }

    private static Hall hall(Integer id) {
        return new Hall(id, hallType(), cinema(), HALL_NAME);
    }

    private static Cinema cinema() {
        return Cinema.builder().id(100).name("cinema test name").address("test address").build();
    }

    private static HallType hallType() {
        return HallType.builder().id(10).name("hall type test name").minimumIntervalSeconds(1000).build();
    }

    private static HallResponse hallResponse(Integer id, String name) {
        return new HallResponse(id, hallTypeResponse(), cinemaResponse(), name);
    }

    private static HallListResponse hallListResponse(Integer id) {
        CinemaResponse cinemaResponse = cinemaResponse();
        HallTypeResponse hallTypeResponse = hallTypeResponse();

        return new HallListResponse(
                id,
                cinemaResponse.id(),
                cinemaResponse.name(),
                hallTypeResponse.id(),
                hallTypeResponse.name(),
                HALL_NAME);
    }

    private static CinemaResponse cinemaResponse() {
        return new CinemaResponse(100, "cinema test name", "test address");
    }

    private static HallTypeResponse hallTypeResponse() {
        return new HallTypeResponse(10, "hall type test name", 1000);
    }
}
