package com.blog.controller;

import com.blog.dto.ArticleDTO;
import com.blog.dto.CategoryDTO;
import com.blog.dto.CommentDTO;
import com.blog.dto.TagDTO;
import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.entity.Tag;
import com.blog.service.ArticleService;
import com.blog.service.CategoryService;
import com.blog.service.CommentService;
import com.blog.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private TagService tagService;

    @Autowired
    private CommentService commentService;

    @GetMapping("/articles")
    public ResponseEntity<Page<ArticleDTO>> getArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ArticleDTO> articles = articleService.findAllArticles(page, size);
        return ResponseEntity.ok(articles);
    }

    @GetMapping("/articles/{id}")
    public ResponseEntity<ArticleDTO> getArticle(@PathVariable Long id) {
        try {
            ArticleDTO article = articleService.findArticleById(id);
            return ResponseEntity.ok(article);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/articles")
    public ResponseEntity<Map<String, Object>> createArticle(@RequestBody Map<String, Object> articleData) {
        Map<String, Object> result = new HashMap<>();
        try {
            Article article = new Article();
            article.setTitle((String) articleData.get("title"));
            article.setSummary((String) articleData.get("summary"));
            article.setContent((String) articleData.get("content"));
            article.setPublished((Boolean) articleData.getOrDefault("published", true));

            Long categoryId = articleData.get("categoryId") != null 
                ? ((Number) articleData.get("categoryId")).longValue() 
                : null;
            
            Set<String> tagNames = new HashSet<>();
            Object tagNamesObj = articleData.get("tagNames");
            if (tagNamesObj instanceof Collection) {
                @SuppressWarnings("unchecked")
                Collection<String> tagNamesCollection = (Collection<String>) tagNamesObj;
                tagNames = new HashSet<>(tagNamesCollection);
            }

            Article created = articleService.create(article, categoryId, tagNames);
            result.put("success", true);
            result.put("message", "文章创建成功");
            result.put("id", created.getId());
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PutMapping("/articles/{id}")
    public ResponseEntity<Map<String, Object>> updateArticle(
            @PathVariable Long id,
            @RequestBody Map<String, Object> articleData) {
        Map<String, Object> result = new HashMap<>();
        try {
            Article article = new Article();
            article.setTitle((String) articleData.get("title"));
            article.setSummary((String) articleData.get("summary"));
            article.setContent((String) articleData.get("content"));
            article.setPublished((Boolean) articleData.getOrDefault("published", true));

            Long categoryId = articleData.get("categoryId") != null 
                ? ((Number) articleData.get("categoryId")).longValue() 
                : null;
            
            Set<String> tagNames = new HashSet<>();
            Object tagNamesObj = articleData.get("tagNames");
            if (tagNamesObj instanceof Collection) {
                @SuppressWarnings("unchecked")
                Collection<String> tagNamesCollection = (Collection<String>) tagNamesObj;
                tagNames = new HashSet<>(tagNamesCollection);
            }

            Article updated = articleService.update(id, article, categoryId, tagNames);
            result.put("success", true);
            result.put("message", "文章更新成功");
            result.put("id", updated.getId());
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @DeleteMapping("/articles/{id}")
    public ResponseEntity<Map<String, Object>> deleteArticle(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            articleService.delete(id);
            result.put("success", true);
            result.put("message", "文章删除成功");
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/categories")
    public ResponseEntity<List<Category>> getCategories() {
        List<Category> categories = categoryService.findAll();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/categories/{id}")
    public ResponseEntity<Category> getCategory(@PathVariable Long id) {
        return categoryService.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/categories")
    public ResponseEntity<Map<String, Object>> createCategory(@RequestBody Category category) {
        Map<String, Object> result = new HashMap<>();
        try {
            Category created = categoryService.create(category);
            result.put("success", true);
            result.put("message", "分类创建成功");
            result.put("id", created.getId());
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<Map<String, Object>> updateCategory(
            @PathVariable Long id,
            @RequestBody Category category) {
        Map<String, Object> result = new HashMap<>();
        try {
            Category updated = categoryService.update(id, category);
            result.put("success", true);
            result.put("message", "分类更新成功");
            result.put("id", updated.getId());
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Map<String, Object>> deleteCategory(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            categoryService.delete(id);
            result.put("success", true);
            result.put("message", "分类删除成功");
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/tags")
    public ResponseEntity<List<Tag>> getTags() {
        List<Tag> tags = tagService.findAll();
        return ResponseEntity.ok(tags);
    }

    @PostMapping("/tags")
    public ResponseEntity<Map<String, Object>> createTag(@RequestBody Tag tag) {
        Map<String, Object> result = new HashMap<>();
        try {
            Tag created = tagService.create(tag);
            result.put("success", true);
            result.put("message", "标签创建成功");
            result.put("id", created.getId());
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @DeleteMapping("/tags/{id}")
    public ResponseEntity<Map<String, Object>> deleteTag(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            tagService.delete(id);
            result.put("success", true);
            result.put("message", "标签删除成功");
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/comments")
    public ResponseEntity<Page<CommentDTO>> getComments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Boolean pending) {
        Page<CommentDTO> comments;
        if (Boolean.TRUE.equals(pending)) {
            comments = commentService.findPendingComments(page, size);
        } else {
            comments = commentService.findAllComments(page, size);
        }
        return ResponseEntity.ok(comments);
    }

    @PostMapping("/comments/{id}/approve")
    public ResponseEntity<Map<String, Object>> approveComment(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            commentService.approve(id);
            result.put("success", true);
            result.put("message", "评论审核通过");
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Map<String, Object>> deleteComment(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            commentService.delete(id);
            result.put("success", true);
            result.put("message", "评论删除成功");
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
}
