package io.github.sfakaly.catalog.hall.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record HallCreateRequest(

        @NotNull(message = "Hall type id shouldn't be empty")
        @Positive(message = "Hall type id must be positive")
        Integer hallTypeId,

        @NotBlank(message = "Name shouldn't be empty")
        @Size(max = 120, message = "Name shouldn't be more than 120 symbols")
        String name
) {}
