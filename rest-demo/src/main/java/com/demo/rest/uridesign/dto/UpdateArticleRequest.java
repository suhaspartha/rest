package com.demo.rest.uridesign.dto;

import com.demo.rest.uridesign.domain.ArticleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Payload for fully replacing an article (PUT). All fields are required.")
public record UpdateArticleRequest(

        @Schema(description = "Title of the article", example = "Introduction to REST", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "title must not be blank")
        @Size(max = 255, message = "title must not exceed 255 characters")
        String title,

        @Schema(description = "Short summary of the article", example = "A primer on REST principles")
        @Size(max = 1000, message = "summary must not exceed 1000 characters")
        String summary,

        @Schema(description = "Lifecycle status", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "status must not be null")
        ArticleStatus status
) {}
