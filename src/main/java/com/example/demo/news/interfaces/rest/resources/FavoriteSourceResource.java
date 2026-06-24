package com.example.demo.news.interfaces.rest.resources;

import java.time.Instant;

public record FavoriteSourceResource(
        Long id,
        String newsApiKey,
        String sourceId,
        Instant createdAt,
        Instant updatedAt
) {}