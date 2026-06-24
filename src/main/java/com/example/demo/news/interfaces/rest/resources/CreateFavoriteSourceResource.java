package com.example.demo.news.interfaces.rest.resources;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateFavoriteSourceResource(
        @NotBlank(message = "favorite.source.error.newsApiKey.notBlank")
        @Size(max = 256, message = "favorite.source.error.newsApiKey.size")
        String newsApiKey,

        @NotBlank(message = "favorite.source.error.sourceId.notBlank")
        @Size(max = 256, message = "favorite.source.error.sourceId.size")
        String sourceId
) {}