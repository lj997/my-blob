package com.blog.repository;

import com.blog.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
    boolean existsByName(String name);

    @Query("SELECT t, COUNT(a.id) FROM Tag t " +
           "LEFT JOIN t.articles a ON (a.published = true OR a IS NULL) " +
           "GROUP BY t.id ORDER BY t.createdAt DESC")
    List<Object[]> findAllWithArticleCount();

    @Query("SELECT COUNT(a) FROM Article a JOIN a.tags t WHERE t.id = :tagId AND a.published = true")
    Long countPublishedArticlesByTagId(@Param("tagId") Long tagId);

    List<Tag> findByNameIn(List<String> names);
}
