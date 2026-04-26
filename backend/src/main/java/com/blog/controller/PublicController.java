package com.blog.controller;

import com.blog.dto.ArticleDTO;
import com.blog.dto.CategoryDTO;
import com.blog.dto.CommentDTO;
import com.blog.dto.TagDTO;
import com.blog.entity.Comment;
import com.blog.service.ArticleService;
import com.blog.service.CategoryService;
import com.blog.service.CommentService;
import com.blog.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PublicController {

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
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long tagId) {
        
        Page<ArticleDTO> articles;
        if (categoryId != null) {
            articles = articleService.findPublishedArticlesByCategory(categoryId, page, size);
        } else if (tagId != null) {
            articles = articleService.findPublishedArticlesByTag(tagId, page, size);
        } else {
            articles = articleService.findPublishedArticles(page, size);
        }
        return ResponseEntity.ok(articles);
    }

    @GetMapping("/articles/{id}")
    public ResponseEntity<ArticleDTO> getArticle(@PathVariable Long id) {
        try {
            ArticleDTO article = articleService.findPublishedArticleById(id);
            return ResponseEntity.ok(article);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/categories")
    public ResponseEntity<List<CategoryDTO>> getCategories() {
        List<CategoryDTO> categories = categoryService.findAllWithArticleCount();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/tags")
    public ResponseEntity<List<TagDTO>> getTags() {
        List<TagDTO> tags = tagService.findAllWithArticleCount();
        return ResponseEntity.ok(tags);
    }

    @GetMapping("/articles/{articleId}/comments")
    public ResponseEntity<List<CommentDTO>> getComments(@PathVariable Long articleId) {
        List<CommentDTO> comments = commentService.findApprovedCommentsByArticleId(articleId);
        return ResponseEntity.ok(comments);
    }

    @PostMapping("/articles/{articleId}/comments")
    public ResponseEntity<Map<String, Object>> createComment(
            @PathVariable Long articleId,
            @RequestBody Comment comment) {
        Map<String, Object> result = new HashMap<>();
        try {
            Comment created = commentService.create(articleId, comment);
            result.put("success", true);
            result.put("message", "评论提交成功，等待审核");
            result.put("id", created.getId());
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("pendingComments", commentService.getPendingCommentCount());
        return ResponseEntity.ok(stats);
    }
}
