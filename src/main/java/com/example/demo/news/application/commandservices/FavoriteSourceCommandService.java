package com.example.demo.news.application.commandservices;

import com.example.demo.news.domain.model.aggregate.FavoriteSource;
import com.example.demo.news.domain.model.commands.CreateFavoriteSourceCommand;
import com.example.demo.shared.application.result.Result;

public interface FavoriteSourceCommandService {
    /**
     * Handles creation of a favorite source.
     *
     * @param command create a command containing the news API key and source ID
     * @return success when the favorite source is created, failure when the request represents a duplicate favorite source
     *
     * @throws IllegalArgumentException If newsApiKey or source ID is null or empty
     * @see CreateFavoriteSourceCommand
     */
    Result<FavoriteSource, FavoriteSourceCommandFailure> handle(CreateFavoriteSourceCommand command);
}
