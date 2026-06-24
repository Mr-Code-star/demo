package com.example.demo.news.domain.model.queries;

public record GetFavoriteSourceByIdQuery(Long id) {
    public GetFavoriteSourceByIdQuery {
        if (id == null || id <= 0)
            throw new IllegalArgumentException("favorite.source.error.id.invalid");
    }
}
