package com.demo.rest.uridesign.service;

import com.demo.rest.uridesign.domain.Article;
import com.demo.rest.uridesign.domain.ArticleStatus;
import com.demo.rest.uridesign.dto.CreateArticleRequest;
import com.demo.rest.uridesign.dto.PatchArticleRequest;
import com.demo.rest.uridesign.dto.UpdateArticleRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ArticleService {

    private final Map<String, Article> store = new ConcurrentHashMap<>();

    public List<Article> findAll() {
        return List.copyOf(store.values());
    }

    public Optional<Article> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    public Article create(CreateArticleRequest request) {
        var article = new Article(
                UUID.randomUUID().toString(),
                request.title(),
                request.summary(),
                ArticleStatus.DRAFT,
                Instant.now(),
                Instant.now()
        );
        store.put(article.id(), article);
        return article;
    }

    // PUT — full replacement: caller must supply all fields
    public Optional<Article> replace(String id, UpdateArticleRequest request) {
        if (!store.containsKey(id)) return Optional.empty();
        var existing = store.get(id);
        var updated = new Article(
                id,
                request.title(),
                request.summary(),
                request.status(),
                existing.createdAt(),
                Instant.now()
        );
        store.put(id, updated);
        return Optional.of(updated);
    }

    // PATCH — partial update: null fields are left unchanged
    public Optional<Article> patch(String id, PatchArticleRequest request) {
        var existing = store.get(id);
        if (existing == null) return Optional.empty();
        var updated = new Article(
                id,
                request.title() != null ? request.title() : existing.title(),
                request.summary() != null ? request.summary() : existing.summary(),
                request.status() != null ? request.status() : existing.status(),
                existing.createdAt(),
                Instant.now()
        );
        store.put(id, updated);
        return Optional.of(updated);
    }

    public boolean delete(String id) {
        return store.remove(id) != null;
    }
}
