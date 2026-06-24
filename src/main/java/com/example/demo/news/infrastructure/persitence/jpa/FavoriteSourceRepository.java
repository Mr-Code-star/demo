package com.example.demo.news.infrastructure.persitence.jpa;

import com.example.demo.news.domain.model.aggregate.FavoriteSource;
import com.example.demo.news.domain.model.valueobjects.NewsApiKey;
import com.example.demo.news.domain.model.valueobjects.SourceId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriteSourceRepository extends JpaRepository<FavoriteSource, Long> {

    /**
     * Listar FavoritosSource
     */
    List<FavoriteSource> findAllByNewsApiKey(NewsApiKey newsApiKey);

    /**
     * Chequear si existe un favorito source
     * @param newsApiKey
     * @param sourceId
     * @return
     */
    boolean existsByNewsApiKeyAndSourceId(NewsApiKey newsApiKey, SourceId sourceId);

    /**
     * Encontrar un favorito source by news API key and Source ID.
     * @param newsApiKey
     * @param sourceId
     * @return
     */
    Optional<FavoriteSource> findByNewsApiKeyAndSourceId(NewsApiKey newsApiKey, SourceId sourceId);
}
