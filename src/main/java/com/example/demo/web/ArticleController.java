package com.example.demo.web;

import com.example.demo.dto.ArticleSummary;
import com.example.demo.repository.ArticleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/articles")
public class ArticleController {

    private final ArticleRepository articleRepository;

    public ArticleController(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }

    // Bad approach: Fetch full entities (SELECT *), then map to DTO
    @GetMapping("/bad")
    public List<ArticleSummary> getAllArticlesBad() {
        return articleRepository.findAll().stream()
                .map(article -> new ArticleSummary(article.getId(), article.getTitle()))
                .collect(Collectors.toList());
    }

    // Good approach: Fetch only needed fields (SELECT id, title) via DTO Projection
    @GetMapping("/good")
    public List<ArticleSummary> getAllArticlesGood() {
        return articleRepository.findAllSummaries();
    }

    // Bad approach (with pagination): Still fetching full entities
    @GetMapping("/bad/paged")
    public Page<ArticleSummary> getAllArticlesBadPaged(@PageableDefault(size = 20) Pageable pageable) {
        return articleRepository.findAll(pageable)
                .map(article -> new ArticleSummary(article.getId(), article.getTitle()));
    }

    // Good approach (with pagination): Fetching only needed fields
    @GetMapping("/good/paged")
    public Page<ArticleSummary> getAllArticlesGoodPaged(@PageableDefault(size = 20) Pageable pageable) {
        return articleRepository.findAllSummaries(pageable);
    }
}
