package io.github.sfakaly.catalog.seat.dto;

import jakarta.validation.constraints.Positive;

public record SeatPatchRequest(

        @Positive(message = "Seat type id must be positive")
        Integer seatTypeId,

        @Positive(message = "Row number must be positive")
        Integer rowNumber,

        @Positive(message = "Seat number must be positive")
        Integer seatNumber
) {}
