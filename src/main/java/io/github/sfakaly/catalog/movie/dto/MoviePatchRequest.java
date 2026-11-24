package io.github.sfakaly.catalog.movie.dto;

import io.github.sfakaly.catalog.movie.AgeRating;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MoviePatchRequest (

        @NotBlank(message = "Name shouldn't be empty")
        @Size(max = 255, message = "Title shouldn't be more than 255 symbols")
        String title,

        String description,

        AgeRating ageRating,

        @Positive(message = "Duration seconds should be more than 0")
        Integer durationSeconds
) {}
