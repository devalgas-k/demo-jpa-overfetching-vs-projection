package com.example.demo.repository;

import com.example.demo.domain.Article;
import com.example.demo.dto.ArticleSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    // Bad: Select * (even if lazy loading, we might trigger N+1 later or fetch too much data)
    // Inherited findAll() is the "bad" one if we only need titles.

    // Good: DTO Projection
    @Query("SELECT new com.example.demo.dto.ArticleSummary(a.id, a.title) FROM Article a")
    List<ArticleSummary> findAllSummaries();

    @Query("SELECT new com.example.demo.dto.ArticleSummary(a.id, a.title) FROM Article a")
    Page<ArticleSummary> findAllSummaries(Pageable pageable);
}
