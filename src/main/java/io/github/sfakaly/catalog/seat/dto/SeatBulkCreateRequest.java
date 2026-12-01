package io.github.sfakaly.catalog.seat.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record SeatBulkCreateRequest(

    @NotEmpty(message = "Seats shouldn't be empty")
    @Valid
    List<SeatCreateRequest> seats
) {}
