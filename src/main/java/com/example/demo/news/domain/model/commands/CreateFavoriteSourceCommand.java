package com.example.demo.news.domain.model.commands;

import com.example.demo.news.domain.model.valueobjects.NewsApiKey;
import com.example.demo.news.domain.model.valueobjects.SourceId;

public record CreateFavoriteSourceCommand(NewsApiKey newsApiKey, SourceId sourceId) {
    public CreateFavoriteSourceCommand {
        if (newsApiKey == null)
            throw new IllegalArgumentException("newsApiKey cannot be null");
        if (sourceId == null)
            throw new IllegalArgumentException("sourceId cannot be null");
    }
}
