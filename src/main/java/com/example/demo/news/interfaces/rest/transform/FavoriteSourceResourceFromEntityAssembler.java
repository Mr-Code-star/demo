package com.example.demo.news.interfaces.rest.transform;

import com.example.demo.news.domain.model.aggregate.FavoriteSource;
import com.example.demo.news.interfaces.rest.resources.FavoriteSourceResource;

import java.util.List;
import java.util.stream.Collectors;

public class FavoriteSourceResourceFromEntityAssembler {
    /**
     * Convierte una entidad FavoriteSource a FavoriteSourceResource.
     *
     * @param entity la entidad de dominio
     * @return FavoriteSourceResource para la respuesta
     */
    public static FavoriteSourceResource toResourceFromEntity(FavoriteSource entity) {
        return new FavoriteSourceResource(
                entity.getId(),
                entity.getNewsApiKey().value(),
                entity.getSourceId().value(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    /**
     * Convierte una lista de entidades a una lista de Resources.
     *
     * @param entities lista de entidades de dominio
     * @return Lista de FavoriteSourceResource
     */
    public static List<FavoriteSourceResource> toResourceListFromEntityList(List<FavoriteSource> entities) {
        return entities.stream()
                .map(FavoriteSourceResourceFromEntityAssembler::toResourceFromEntity)
                .collect(Collectors.toList());
    }
}
