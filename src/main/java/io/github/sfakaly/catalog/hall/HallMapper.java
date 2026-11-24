package io.github.sfakaly.catalog.hall;

import io.github.sfakaly.catalog.hall.dto.HallCreateRequest;
import io.github.sfakaly.catalog.hall.dto.HallListResponse;
import io.github.sfakaly.catalog.hall.dto.HallPatchRequest;
import io.github.sfakaly.catalog.hall.dto.HallResponse;
import io.github.sfakaly.config.CentralMappingConfig;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(config = CentralMappingConfig.class)
public interface HallMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cinema", ignore = true)
    @Mapping(target = "hallType", ignore = true)
    Hall toEntity(HallCreateRequest dto);

    HallResponse toResponse(Hall hall);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cinema", ignore = true)
    @Mapping(target = "hallType", ignore = true)
    @BeanMapping(
            unmappedTargetPolicy = ReportingPolicy.IGNORE,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void patchEntityFromRequest(HallPatchRequest dto, @MappingTarget Hall hall);

    @Mapping(target = "cinemaId", source = "cinema.id")
    @Mapping(target = "cinemaName", source = "cinema.name")
    @Mapping(target = "hallTypeId", source = "hallType.id")
    @Mapping(target = "hallTypeName", source = "hallType.name")
    HallListResponse toListResponse(Hall hall);
}
