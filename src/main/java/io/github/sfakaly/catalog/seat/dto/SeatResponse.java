package io.github.sfakaly.catalog.seat.dto;

import io.github.sfakaly.catalog.seat.type.dto.SeatTypeResponse;

public record SeatResponse(
        Long id,
        SeatTypeResponse seatType,
        Integer hallId,
        Integer rowNumber,
        Integer seatNumber
) {}
