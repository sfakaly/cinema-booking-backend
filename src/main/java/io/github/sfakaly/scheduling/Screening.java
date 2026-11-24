package io.github.sfakaly.scheduling;

import io.github.sfakaly.catalog.hall.Hall;
import io.github.sfakaly.catalog.movie.Movie;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "screening")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Screening {

    @Setter(AccessLevel.NONE)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hall_id", nullable = false)
    private Hall hall;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @NotNull
    @Column(name = "advertising_start_time", nullable = false)
    private OffsetDateTime advertisingStartTime;

    @NotNull
    @PositiveOrZero
    @Builder.Default
    @Column(name = "advertising_duration_seconds", nullable = false)
    private Integer advertisingDurationSeconds = 0;

    @NotNull
    @PositiveOrZero
    @Column(name = "price", nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Screening screening)) return false;
        return id != null && id.equals(screening.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    public OffsetDateTime getMovieStartTime() {
        return advertisingStartTime.plusSeconds(advertisingDurationSeconds);
    }

    public OffsetDateTime getMovieEndTime() {
        if (movie == null) return null;
        return getMovieStartTime().plusSeconds(movie.getDurationSeconds());
    }
}
