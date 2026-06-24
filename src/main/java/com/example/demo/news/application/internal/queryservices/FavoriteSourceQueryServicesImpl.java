package com.example.demo.news.application.internal.queryservices;

import com.example.demo.news.application.queryservices.FavoriteSourceQueryService;
import com.example.demo.news.domain.model.aggregate.FavoriteSource;
import com.example.demo.news.domain.model.queries.GetAllFavoriteSourcesByNewsApiKeyQuery;
import com.example.demo.news.domain.model.queries.GetFavoriteSourceByIdQuery;
import com.example.demo.news.domain.model.queries.GetFavoriteSourceByNewsApiKeyAndSourceIdQuery;
import com.example.demo.news.infrastructure.persitence.jpa.FavoriteSourceRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@Transactional(readOnly = true)
public class FavoriteSourceQueryServicesImpl implements FavoriteSourceQueryService {

    private final FavoriteSourceRepository favoriteSourceRepository;

    public FavoriteSourceQueryServicesImpl(FavoriteSourceRepository favoriteSourceRepository) {
        this.favoriteSourceRepository = favoriteSourceRepository;
    }

    private static String mask(String value) {
        if (value == null || value.length() <= 4) return "****";
        return "****" + value.substring(value.length() -4);
    }
    /**
     * Retrieves all favorite sources associated with a news API key.
     *
     * @param query query containing the target news API key
     * @return list of favorite sources, possibly empty
     * @throws IllegalArgumentException If newsApiKey is null or empty
     * @see GetAllFavoriteSourcesByNewsApiKeyQuery
     */
    @Override
    public List<FavoriteSource> handle(GetAllFavoriteSourcesByNewsApiKeyQuery query) {
        log.debug("Querying all favorite sources for newsApiKey={}", mask(query.newsApiKey().value()));
        var results = favoriteSourceRepository.findAllByNewsApiKey(query.newsApiKey());
        if (results.isEmpty()) log.debug("Found 0 favorite sources for newsApiKey={}",
                mask(query.newsApiKey().value()));
        return results;
    }

    /**
     * Retrieves a favorite source by its identifier.
     *
     * @param query query containing the favorite source identifier
     * @return favorite source when found, otherwise empty
     * @throws IllegalArgumentException If id is null or empty
     * @see GetFavoriteSourceByIdQuery
     */
    @Override
    public Optional<FavoriteSource> handle(GetFavoriteSourceByIdQuery query) {
        log.debug("Querying favorite source by id={}", query.id());
        var result = favoriteSourceRepository.findById(query.id());
        if (result.isEmpty()) log.warn("NO favorite source found for id={}", query.id());
        return result;
    }

    /**
     * Retrieves a favorite source by the composite key of news API key and source ID.
     *
     * @param query query containing news API key and source ID
     * @return favorite source when found, otherwise empty
     * @throws IllegalArgumentException If newsApiKey or source ID is null or empty
     * @see GetFavoriteSourceByNewsApiKeyAndSourceIdQuery
     */
    @Override
    public Optional<FavoriteSource> handle(GetFavoriteSourceByNewsApiKeyAndSourceIdQuery query) {
        log.debug("Querying favorite source by newsApiKey={}, sourceId={}", mask(query.newsApiKey().value()), query.sourceId().value());
        var result = favoriteSourceRepository.findByNewsApiKeyAndSourceId(query.newsApiKey(), query.sourceId());
        if (result.isEmpty()) log.debug("No favorite source found for newsApiKey={}, sourceId={}", mask(query.newsApiKey().value()), query.sourceId().value());
        return result;
    }
}
