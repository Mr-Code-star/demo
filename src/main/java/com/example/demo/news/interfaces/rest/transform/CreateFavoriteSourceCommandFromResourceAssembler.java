package com.example.demo.news.interfaces.rest.transform;

import com.example.demo.news.domain.model.commands.CreateFavoriteSourceCommand;
import com.example.demo.news.domain.model.valueobjects.NewsApiKey;
import com.example.demo.news.domain.model.valueobjects.SourceId;
import com.example.demo.news.interfaces.rest.resources.CreateFavoriteSourceResource;

public class CreateFavoriteSourceCommandFromResourceAssembler {

    /**
     * Convierte un CreateFavoriteSourceResource a CreateFavoriteSourceCommand.
     *
     * @param resource el recurso de entrada
     * @return CreateFavoriteSourceCommand para el servicio de comandos
     * @throws IllegalArgumentException si los datos son inválidos
     */
    public static CreateFavoriteSourceCommand toCommandFromResource(
            CreateFavoriteSourceResource resource
    ) {
        var newsApiKey = new NewsApiKey(resource.newsApiKey());
        var sourcerId = new SourceId(resource.sourceId());

        return new CreateFavoriteSourceCommand(newsApiKey, sourcerId);
    }
}
