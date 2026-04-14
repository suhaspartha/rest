package com.demo.rest.uridesign.domain;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Lifecycle status of an article")
public enum ArticleStatus {
    DRAFT,
    PUBLISHED,
    ARCHIVED
}
