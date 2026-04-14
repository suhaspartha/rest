package com.demo.rest.uridesign.controller;

import com.demo.rest.uridesign.domain.Article;
import com.demo.rest.uridesign.dto.CreateArticleRequest;
import com.demo.rest.uridesign.dto.PatchArticleRequest;
import com.demo.rest.uridesign.dto.UpdateArticleRequest;
import com.demo.rest.uridesign.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

// MUST-130: kebab-case path segments
// MUST-134: plural noun for collection resource
// MUST-136: no verbs in URI
@Tag(
        name = "Articles",
        description = """
                Demonstrates Topic 1 — URI Design, Resource Naming & HTTP Methods.
                Rules: MUST-130 (kebab-case URIs), MUST-134 (plural nouns), MUST-136 (no verbs),
                MUST-148 (correct HTTP method semantics), MUST-150 (standard status codes),
                MUST-151 (POST returns 201 + Location header).
                """
)
@RestController
@RequestMapping("/articles")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    // MUST-148: GET is safe and idempotent
    // MUST-150: 200 OK
    @Operation(
            summary = "List all articles",
            description = "Retrieves the full collection. GET is safe (no side effects) and idempotent. (MUST-148)"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Collection retrieved successfully",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Article.class)))
    )
    @GetMapping
    public ResponseEntity<List<Article>> listArticles() {
        return ResponseEntity.ok(articleService.findAll());
    }

    // MUST-148: GET is safe and idempotent
    // MUST-130: {article-id} uses kebab-case
    // MUST-150: 200 OK or 404 Not Found
    @Operation(
            summary = "Get article by ID",
            description = "Retrieves a single article. Returns 404 if not found. (MUST-148, MUST-150)"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Article found",
                    content = @Content(schema = @Schema(implementation = Article.class))),
            @ApiResponse(responseCode = "404", description = "Article not found", content = @Content)
    })
    @GetMapping("/{article-id}")
    public ResponseEntity<Article> getArticle(
            @Parameter(description = "Unique article identifier (UUID)", required = true, example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable("article-id") String articleId) {
        return articleService.findById(articleId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // MUST-148: POST creates a new resource — NOT idempotent
    // MUST-151: 201 Created + Location header pointing to the new resource URI
    @Operation(
            summary = "Create a new article",
            description = "Creates a resource and returns 201 Created with a Location header pointing to the new URI. POST is NOT idempotent — each call creates a new resource. (MUST-148, MUST-151)"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Article created. Location header contains the URI of the new resource.",
                    headers = @Header(name = "Location", description = "URI of the created article", schema = @Schema(type = "string")),
                    content = @Content(schema = @Schema(implementation = Article.class))
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request body", content = @Content)
    })
    @PostMapping
    public ResponseEntity<Article> createArticle(
            @RequestBody @Valid CreateArticleRequest request,
            UriComponentsBuilder uriBuilder) {
        var article = articleService.create(request);
        var location = uriBuilder
                .path("/articles/{id}")
                .buildAndExpand(article.id())
                .toUri();
        return ResponseEntity.created(location).body(article);
    }

    // MUST-148: PUT fully replaces — idempotent (same request = same result)
    // MUST-150: 200 OK or 404 Not Found
    @Operation(
            summary = "Fully replace an article",
            description = "Replaces all fields of the article. PUT is idempotent — calling it multiple times with the same body produces the same result. All fields are required. (MUST-148)"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Article replaced",
                    content = @Content(schema = @Schema(implementation = Article.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body", content = @Content),
            @ApiResponse(responseCode = "404", description = "Article not found", content = @Content)
    })
    @PutMapping("/{article-id}")
    public ResponseEntity<Article> replaceArticle(
            @Parameter(description = "Unique article identifier (UUID)", required = true)
            @PathVariable("article-id") String articleId,
            @RequestBody @Valid UpdateArticleRequest request) {
        return articleService.replace(articleId, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // MUST-148: PATCH partially updates — fields omitted are unchanged
    // MUST-150: 200 OK or 404 Not Found
    @Operation(
            summary = "Partially update an article",
            description = "Updates only the supplied fields. Null or omitted fields are left unchanged. Use this instead of PUT when you don't want to send the full resource. (MUST-148)"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Article updated",
                    content = @Content(schema = @Schema(implementation = Article.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body", content = @Content),
            @ApiResponse(responseCode = "404", description = "Article not found", content = @Content)
    })
    @PatchMapping("/{article-id}")
    public ResponseEntity<Article> patchArticle(
            @Parameter(description = "Unique article identifier (UUID)", required = true)
            @PathVariable("article-id") String articleId,
            @RequestBody @Valid PatchArticleRequest request) {
        return articleService.patch(articleId, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // MUST-148: DELETE removes — idempotent
    // MUST-150: 204 No Content (no response body on success)
    @Operation(
            summary = "Delete an article",
            description = "Deletes the article. Returns 204 No Content on success — no body. DELETE is idempotent. (MUST-148, MUST-150)"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Article deleted", content = @Content),
            @ApiResponse(responseCode = "404", description = "Article not found", content = @Content)
    })
    @DeleteMapping("/{article-id}")
    public ResponseEntity<Void> deleteArticle(
            @Parameter(description = "Unique article identifier (UUID)", required = true)
            @PathVariable("article-id") String articleId) {
        return articleService.delete(articleId)
                ? ResponseEntity.noContent().<Void>build()
                : ResponseEntity.notFound().build();
    }
}
