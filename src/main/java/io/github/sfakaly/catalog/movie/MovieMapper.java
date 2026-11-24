package io.github.sfakaly.catalog.movie;

import io.github.sfakaly.catalog.movie.dto.MovieCreateRequest;
import io.github.sfakaly.catalog.movie.dto.MoviePatchRequest;
import io.github.sfakaly.catalog.movie.dto.MovieResponse;
import io.github.sfakaly.config.CentralMappingConfig;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(config = CentralMappingConfig.class)
public interface MovieMapper {

    @Mapping(target = "id", ignore = true)
    Movie toEntity(MovieCreateRequest dto);

    MovieResponse toResponse(Movie movie);

    @Mapping(target = "id", ignore = true)
    @BeanMapping(
            unmappedTargetPolicy = ReportingPolicy.IGNORE,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void patchEntityFromRequest(MoviePatchRequest dto, @MappingTarget Movie movie);
}
