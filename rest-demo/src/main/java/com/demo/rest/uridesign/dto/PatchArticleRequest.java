package com.demo.rest.uridesign.dto;

import com.demo.rest.uridesign.domain.ArticleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(description = "Payload for partially updating an article (PATCH). Omitted or null fields are left unchanged.")
public record PatchArticleRequest(

        @Schema(description = "New title. Omit to leave unchanged.", example = "Updated Title")
        @Size(max = 255, message = "title must not exceed 255 characters")
        String title,

        @Schema(description = "New summary. Omit to leave unchanged.", example = "Updated summary")
        @Size(max = 1000, message = "summary must not exceed 1000 characters")
        String summary,

        @Schema(description = "New status. Omit to leave unchanged.")
        ArticleStatus status
) {}
