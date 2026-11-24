package io.github.sfakaly.catalog.hall;

import io.github.sfakaly.catalog.cinema.Cinema;
import io.github.sfakaly.catalog.cinema.CinemaRepository;
import io.github.sfakaly.catalog.hall.dto.HallCreateRequest;
import io.github.sfakaly.catalog.hall.dto.HallListResponse;
import io.github.sfakaly.catalog.hall.dto.HallPatchRequest;
import io.github.sfakaly.catalog.hall.dto.HallResponse;
import io.github.sfakaly.catalog.hall.type.HallType;
import io.github.sfakaly.catalog.hall.type.HallTypeRepository;
import io.github.sfakaly.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HallService {

    private final HallRepository hallRepository;
    private final HallMapper hallMapper;
    private final HallTypeRepository hallTypeRepository;
    private final CinemaRepository cinemaRepository;

    @Transactional(readOnly = true)
    public HallResponse findById(Integer id) {
        return hallMapper.toResponse(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public Page<HallListResponse> findAll(Pageable pageable) {
        return hallRepository.findAll(pageable)
                .map(hallMapper::toListResponse);
    }

    @Transactional(readOnly = true)
    public Page<HallListResponse> findAllByCinema(Integer cinemaId, Pageable pageable) {
        if (!cinemaRepository.existsById(cinemaId)) {
            throw new ResourceNotFoundException("Cinema with %d id not found".formatted(cinemaId));
        }

        Page<Hall> hallPage = hallRepository.findAllByCinema_Id(cinemaId, pageable);
        return hallPage.map(hallMapper::toListResponse);
    }

    @Transactional
    public HallResponse create(Integer cinemaId, HallCreateRequest dto) {
        Cinema cinema = findCinemaOrThrow(cinemaId);

        HallType hallType = findHallTypeOrThrow(dto.hallTypeId());
        Hall hall = hallMapper.toEntity(dto);

        hall.setCinema(cinema);
        hall.setHallType(hallType);

        Hall savedHall = hallRepository.save(hall);
        return hallMapper.toResponse(savedHall);
    }

    @Transactional
    public void delete(Integer id) {
        Hall hall = findOrThrow(id);
        hallRepository.delete(hall);
    }

    @Transactional
    public HallResponse patch(Integer id, HallPatchRequest dto) {
        Hall existingHall = findOrThrow(id);

        if (dto.hallTypeId() != null) {
            HallType hallType = findHallTypeOrThrow(dto.hallTypeId());
            existingHall.setHallType(hallType);
        }

        hallMapper.patchEntityFromRequest(dto, existingHall);
        return hallMapper.toResponse(existingHall);
    }

    private Hall findOrThrow(Integer id) {
        return hallRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hall with %d id not found".formatted(id)));
    }

    private HallType findHallTypeOrThrow(Integer id) {
        return hallTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hall type with %d id not found".formatted(id)));
    }

    private Cinema findCinemaOrThrow(Integer id) {
        return cinemaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cinema with %d id not found".formatted(id)));
    }
}
