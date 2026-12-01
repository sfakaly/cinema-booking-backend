package io.github.sfakaly.catalog.seat.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SeatCreateRequest(

        @NotNull(message = "Seat type id shouldn't be empty")
        @Positive(message = "Seat type id must be positive")
        Integer seatTypeId,

        @NotNull(message = "Row number shouldn't be empty")
        @Positive(message = "Row number must be positive")
        Integer rowNumber,

        @NotNull(message = "Seat number shouldn't be empty")
        @Positive(message = "Seat number must be positive")
        Integer seatNumber
) {}
