package io.github.sfakaly.catalog.hall.dto;

public record HallListResponse(
        Integer id,
        Integer cinemaId,
        String cinemaName,
        Integer hallTypeId,
        String hallTypeName,
        String name
) {}
