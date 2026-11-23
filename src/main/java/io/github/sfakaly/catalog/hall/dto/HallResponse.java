package io.github.sfakaly.catalog.hall.dto;

import io.github.sfakaly.catalog.cinema.dto.CinemaResponse;
import io.github.sfakaly.catalog.hall.type.dto.HallTypeResponse;

public record HallResponse(
        Integer id,
        HallTypeResponse hallType,
        CinemaResponse cinema,
        String name
) {}
