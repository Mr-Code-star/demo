package com.example.demo.news.domain.model.queries;

import com.example.demo.news.domain.model.valueobjects.NewsApiKey;

public record GetAllFavoriteSourcesByNewsApiKeyQuery(NewsApiKey newsApiKey) {
    public GetAllFavoriteSourcesByNewsApiKeyQuery {
        if (newsApiKey == null)
            throw new IllegalArgumentException("newsApiKey cannot be null");
    }
}
