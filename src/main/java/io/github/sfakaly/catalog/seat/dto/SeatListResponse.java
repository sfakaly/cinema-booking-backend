package io.github.sfakaly.catalog.seat.dto;

public record SeatListResponse(
        Long id,
        Integer seatTypeId,
        String seatTypeName,
        Integer hallId,
        String hallName,
        Integer rowNumber,
        Integer seatNumber
) {}
