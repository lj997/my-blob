package com.blog.repository;

import com.blog.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByName(String name);

    @Query("SELECT c, COUNT(a.id) as articleCount FROM Category c " +
           "LEFT JOIN Article a ON a.category.id = c.id AND a.published = true " +
           "GROUP BY c.id ORDER BY c.createdAt DESC")
    List<Object[]> findAllWithArticleCount();
}
