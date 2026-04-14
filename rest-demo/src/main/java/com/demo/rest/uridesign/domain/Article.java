package com.demo.rest.uridesign.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Article resource")
public record Article(

        @Schema(description = "Unique article identifier (UUID)", example = "550e8400-e29b-41d4-a716-446655440000")
        String id,

        @Schema(description = "Title of the article", example = "Introduction to REST")
        String title,

        @Schema(description = "Short summary of the article", example = "A primer on REST principles")
        String summary,

        @Schema(description = "Current lifecycle status")
        ArticleStatus status,

        @Schema(description = "ISO 8601 timestamp of creation", example = "2024-01-15T10:30:00Z")
        Instant createdAt,

        @Schema(description = "ISO 8601 timestamp of last update", example = "2024-01-16T08:00:00Z")
        Instant updatedAt
) {}
