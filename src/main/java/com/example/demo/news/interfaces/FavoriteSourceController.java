package com.example.demo.news.interfaces;

import com.example.demo.news.application.commandservices.FavoriteSourceCommandFailure;
import com.example.demo.news.application.commandservices.FavoriteSourceCommandService;
import com.example.demo.news.application.queryservices.FavoriteSourceQueryService;
import com.example.demo.news.domain.model.queries.GetAllFavoriteSourcesByNewsApiKeyQuery;
import com.example.demo.news.domain.model.queries.GetFavoriteSourceByIdQuery;
import com.example.demo.news.domain.model.queries.GetFavoriteSourceByNewsApiKeyAndSourceIdQuery;
import com.example.demo.news.domain.model.valueobjects.NewsApiKey;
import com.example.demo.news.domain.model.valueobjects.SourceId;
import com.example.demo.news.interfaces.rest.resources.CreateFavoriteSourceResource;
import com.example.demo.news.interfaces.rest.resources.FavoriteSourceResource;
import com.example.demo.news.interfaces.rest.transform.CreateFavoriteSourceCommandFromResourceAssembler;
import com.example.demo.news.interfaces.rest.transform.FavoriteSourceResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/favorite-sources")
@Tag(name = "Favorite Sources", description = "API para gestionar fuentes de noticias favoritas")
public class FavoriteSourceController {

    private final FavoriteSourceCommandService commandService;
    private final FavoriteSourceQueryService queryService;
    private final MessageSource messageSource;

    public FavoriteSourceController(
            FavoriteSourceCommandService commandService,
            FavoriteSourceQueryService queryService,
            MessageSource messageSource) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.messageSource = messageSource;
    }

    @PostMapping
    @Operation(
            summary = "Crear una fuente favorita",
            description = "Crea una nueva fuente de noticias favorita para un usuario"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Fuente favorita creada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "409", description = "La fuente favorita ya existe para este usuario")
    })
    public ResponseEntity<?> createFavoriteSource(
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage,
            @Valid @RequestBody CreateFavoriteSourceResource resource,
            Locale locale) { // ← ELIMINAR: Locale locale = Locale.forLanguageTag(acceptLanguage);

        log.debug("Accept-Language: {}, Locale: {}", acceptLanguage, locale);

        try {
            var command = CreateFavoriteSourceCommandFromResourceAssembler.toCommandFromResource(resource);
            var result = commandService.handle(command);

            if (result.isSuccess()) {
                var favoriteSource = result.success().get();
                var favoriteSourceResource = FavoriteSourceResourceFromEntityAssembler.toResourceFromEntity(favoriteSource);

                String successMessage = messageSource.getMessage(
                        "favorite.source.created.success",
                        null,
                        locale // ← Usar locale inyectado
                );

                return ResponseEntity.status(HttpStatus.CREATED)
                        .body(Map.of(
                                "message", successMessage,
                                "data", favoriteSourceResource
                        ));
            }

            var failure = result.failure().get();

            if (failure instanceof FavoriteSourceCommandFailure.Duplicate) {
                String errorMessage = messageSource.getMessage(
                        "favorite.source.error.duplicate",
                        null,
                        locale // ← Usar locale inyectado
                );

                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of(
                                "error", "favorite.source.error.duplicate",
                                "message", errorMessage
                        ));
            }

            String errorMessage = messageSource.getMessage("favorite.source.error.general", null, locale);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "error", "favorite.source.error.general",
                            "message", errorMessage
                    ));

        } catch (IllegalArgumentException e) {
            String messageKey = e.getMessage() != null ? e.getMessage() : "favorite.source.error.general";
            String errorMessage = messageSource.getMessage(messageKey, null, messageKey, locale);

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "error", messageKey,
                            "message", errorMessage
                    ));
        } catch (Exception e) {
            log.error("Unexpected error creating favorite source", e);
            String errorMessage = messageSource.getMessage("favorite.source.error.general", null, locale);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "error", "favorite.source.error.general",
                            "message", errorMessage
                    ));
        }
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener fuente favorita por ID",
            description = "Obtiene los detalles de una fuente favorita específica"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Fuente favorita encontrada"),
            @ApiResponse(responseCode = "404", description = "Fuente favorita no encontrada"),
            @ApiResponse(responseCode = "400", description = "ID inválido")
    })
    public ResponseEntity<?> getFavoriteSourceById(
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage,
            @PathVariable Long id,
            Locale locale) { // ← ELIMINAR: Locale locale = Locale.forLanguageTag(acceptLanguage);

        log.debug("Accept-Language: {}, Locale: {}, Retrieving favorite source with id: {}", acceptLanguage, locale, id);

        try {
            var query = new GetFavoriteSourceByIdQuery(id);
            var result = queryService.handle(query);

            if (result.isPresent()) {
                var resource = FavoriteSourceResourceFromEntityAssembler.toResourceFromEntity(result.get());
                return ResponseEntity.ok(resource);
            } else {
                String errorMessage = messageSource.getMessage(
                        "favorite.source.error.not.found",
                        new Object[]{id},
                        locale // ← Usar locale inyectado
                );
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of(
                                "error", "favorite.source.error.not.found",
                                "message", errorMessage
                        ));
            }
        } catch (IllegalArgumentException e) {
            String messageKey = e.getMessage() != null ? e.getMessage() : "favorite.source.error.id.invalid";
            String errorMessage = messageSource.getMessage(messageKey, null, messageKey, locale);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "error", messageKey,
                            "message", errorMessage
                    ));
        }
    }

    @GetMapping("/search")
    @Operation(
            summary = "Buscar fuente favorita",
            description = "Busca una fuente favorita específica por su News API Key y Source ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Fuente favorita encontrada"),
            @ApiResponse(responseCode = "404", description = "Fuente favorita no encontrada"),
            @ApiResponse(responseCode = "400", description = "Parámetros inválidos")
    })
    public ResponseEntity<?> getFavoriteSourceByNewsApiKeyAndSourceId(
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage,
            @RequestParam("newsApiKey") String newsApiKey,
            @RequestParam("sourceId") String sourceId,
            Locale locale) { // ← ELIMINAR: Locale locale = Locale.forLanguageTag(acceptLanguage);

        log.debug("Accept-Language: {}, Locale: {}, Searching by newsApiKey={}, sourceId={}", acceptLanguage, locale, newsApiKey, sourceId);

        try {
            var query = new GetFavoriteSourceByNewsApiKeyAndSourceIdQuery(
                    new NewsApiKey(newsApiKey),
                    new SourceId(sourceId)
            );
            var result = queryService.handle(query);

            if (result.isPresent()) {
                var resource = FavoriteSourceResourceFromEntityAssembler.toResourceFromEntity(result.get());
                return ResponseEntity.ok(resource);
            } else {
                String errorMessage = messageSource.getMessage(
                        "favorite.source.error.not.found",
                        null,
                        locale // ← Usar locale inyectado
                );
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of(
                                "error", "favorite.source.error.not.found",
                                "message", errorMessage
                        ));
            }
        } catch (IllegalArgumentException e) {
            String errorMessage = messageSource.getMessage(e.getMessage(), null, e.getMessage(), locale);
            log.warn("Invalid search parameters: {}", errorMessage);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "error", e.getMessage(),
                            "message", errorMessage
                    ));
        }
    }

    @GetMapping("/by-key")
    @Operation(
            summary = "Listar fuentes favoritas por News API Key",
            description = "Obtiene todas las fuentes favoritas de un usuario específico"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de fuentes favoritas"),
            @ApiResponse(responseCode = "400", description = "News API Key inválida")
    })
    public ResponseEntity<?> getFavoriteSourcesByNewsApiKey(
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage,
            @RequestParam("newsApiKey") String newsApiKey,
            Locale locale) { // ← ELIMINAR: Locale locale = Locale.forLanguageTag(acceptLanguage);

        log.debug("Accept-Language: {}, Locale: {}, Getting favorites for newsApiKey={}", acceptLanguage, locale, newsApiKey);

        try {
            var query = new GetAllFavoriteSourcesByNewsApiKeyQuery(new NewsApiKey(newsApiKey));
            var results = queryService.handle(query);
            var resources = FavoriteSourceResourceFromEntityAssembler.toResourceListFromEntityList(results);

            return ResponseEntity.ok(resources);

        } catch (IllegalArgumentException e) {
            String errorMessage = messageSource.getMessage(e.getMessage(), null, e.getMessage(), locale);
            log.warn("Invalid newsApiKey: {}", errorMessage);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "error", e.getMessage(),
                            "message", errorMessage
                    ));
        }
    }
}