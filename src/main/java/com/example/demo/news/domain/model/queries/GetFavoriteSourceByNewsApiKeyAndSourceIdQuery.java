package com.example.demo.news.domain.model.queries;

import com.example.demo.news.domain.model.valueobjects.NewsApiKey;
import com.example.demo.news.domain.model.valueobjects.SourceId;

public record GetFavoriteSourceByNewsApiKeyAndSourceIdQuery(NewsApiKey newsApiKey, SourceId sourceId) {
    public GetFavoriteSourceByNewsApiKeyAndSourceIdQuery {
        if (newsApiKey == null)
            throw new IllegalArgumentException("newsApiKey cannot be null");
        if (sourceId == null)
            throw new IllegalArgumentException("sourceId cannot be null");
    }
}
