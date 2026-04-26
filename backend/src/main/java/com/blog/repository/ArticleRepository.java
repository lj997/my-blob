package com.blog.repository;

import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.entity.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    Page<Article> findByPublishedTrueOrderByCreatedAtDesc(Pageable pageable);

    Page<Article> findByCategoryAndPublishedTrueOrderByCreatedAtDesc(Category category, Pageable pageable);

    @Query("SELECT a FROM Article a JOIN a.tags t WHERE t = :tag AND a.published = true ORDER BY a.createdAt DESC")
    Page<Article> findByTagAndPublishedTrue(@Param("tag") Tag tag, Pageable pageable);

    @Query("SELECT a FROM Article a WHERE a.id = :id AND a.published = true")
    Article findPublishedById(@Param("id") Long id);

    @Query("SELECT COUNT(a) FROM Article a WHERE a.category.id = :categoryId AND a.published = true")
    Long countByCategoryIdAndPublishedTrue(@Param("categoryId") Long categoryId);

    @Query("SELECT COUNT(a) FROM Article a JOIN a.tags t WHERE t.id = :tagId AND a.published = true")
    Long countByTagIdAndPublishedTrue(@Param("tagId") Long tagId);

    List<Article> findByCategoryId(Long categoryId);

    List<Article> findByTagsContaining(Tag tag);
}
