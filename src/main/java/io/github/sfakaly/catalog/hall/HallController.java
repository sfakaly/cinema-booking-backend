package io.github.sfakaly.catalog.hall;

import io.github.sfakaly.catalog.hall.dto.HallCreateRequest;
import io.github.sfakaly.catalog.hall.dto.HallListResponse;
import io.github.sfakaly.catalog.hall.dto.HallPatchRequest;
import io.github.sfakaly.catalog.hall.dto.HallResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class HallController {

    private final HallService hallService;

    @GetMapping("/halls/{id}")
    public HallResponse findById(@PathVariable Integer id) {
        return hallService.findById(id);
    }

    @GetMapping("/halls")
    public Page<HallListResponse> findAll(@ParameterObject @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return hallService.findAll(pageable);
    }

    @GetMapping("/cinemas/{cinemaId}/halls")
    public Page<HallListResponse> findAllByCinema(@PathVariable Integer cinemaId,
                                                  @ParameterObject @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return hallService.findAllByCinema(cinemaId, pageable);
    }

    @PostMapping("/cinemas/{cinemaId}/halls")
    @ResponseStatus(HttpStatus.CREATED)
    public HallResponse create(@PathVariable Integer cinemaId, @RequestBody @Valid HallCreateRequest request) {
        return hallService.create(cinemaId, request);
    }

    @DeleteMapping("/halls/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        hallService.delete(id);
    }

    @PatchMapping("/halls/{id}")
    public HallResponse patch(@PathVariable Integer id, @RequestBody @Valid HallPatchRequest request) {
        return hallService.patch(id, request);
    }
}
