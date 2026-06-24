package com.example.demo.news.application.queryservices;

import com.example.demo.news.domain.model.aggregate.FavoriteSource;
import com.example.demo.news.domain.model.queries.GetAllFavoriteSourcesByNewsApiKeyQuery;
import com.example.demo.news.domain.model.queries.GetFavoriteSourceByIdQuery;
import com.example.demo.news.domain.model.queries.GetFavoriteSourceByNewsApiKeyAndSourceIdQuery;

import java.util.List;
import java.util.Optional;

public interface FavoriteSourceQueryService {

    List<FavoriteSource> handle(GetAllFavoriteSourcesByNewsApiKeyQuery query);

    Optional<FavoriteSource> handle(GetFavoriteSourceByIdQuery query);

    Optional<FavoriteSource> handle(GetFavoriteSourceByNewsApiKeyAndSourceIdQuery query);

}
