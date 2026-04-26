package com.blog.service;

import com.blog.dto.ArticleDTO;
import com.blog.dto.CategoryDTO;
import com.blog.dto.TagDTO;
import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.entity.Tag;
import com.blog.repository.ArticleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ArticleService {

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private TagService tagService;

    public Page<ArticleDTO> findPublishedArticles(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Article> articles = articleRepository.findByPublishedTrueOrderByCreatedAtDesc(pageable);
        return articles.map(this::toDTO);
    }

    public Page<ArticleDTO> findPublishedArticlesByCategory(Long categoryId, int page, int size) {
        Category category = categoryService.findById(categoryId)
            .orElseThrow(() -> new RuntimeException("分类不存在"));
        Pageable pageable = PageRequest.of(page, size);
        Page<Article> articles = articleRepository.findByCategoryAndPublishedTrueOrderByCreatedAtDesc(category, pageable);
        return articles.map(this::toDTO);
    }

    public Page<ArticleDTO> findPublishedArticlesByTag(Long tagId, int page, int size) {
        Tag tag = tagService.findById(tagId)
            .orElseThrow(() -> new RuntimeException("标签不存在"));
        Pageable pageable = PageRequest.of(page, size);
        Page<Article> articles = articleRepository.findByTagAndPublishedTrue(tag, pageable);
        return articles.map(this::toDTO);
    }

    public Page<ArticleDTO> findAllArticles(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Article> articles = articleRepository.findAll(pageable);
        return articles.map(this::toDTO);
    }

    public ArticleDTO findPublishedArticleById(Long id) {
        Article article = articleRepository.findPublishedById(id);
        if (article == null) {
            throw new RuntimeException("文章不存在或未发布");
        }
        article.setViewCount(article.getViewCount() + 1);
        articleRepository.save(article);
        return toDTO(article);
    }

    public ArticleDTO findArticleById(Long id) {
        Article article = articleRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("文章不存在"));
        return toDTO(article);
    }

    @Transactional
    public Article create(Article article, Long categoryId, Set<String> tagNames) {
        if (categoryId != null) {
            Category category = categoryService.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("分类不存在"));
            article.setCategory(category);
        }
        
        Set<Tag> tags = new HashSet<>();
        if (tagNames != null && !tagNames.isEmpty()) {
            for (String tagName : tagNames) {
                Tag tag = tagService.findByName(tagName).orElseGet(() -> {
                    Tag newTag = new Tag();
                    newTag.setName(tagName);
                    return tagService.create(newTag);
                });
                tags.add(tag);
            }
        }
        article.setTags(tags);
        
        return articleRepository.save(article);
    }

    @Transactional
    public Article update(Long id, Article article, Long categoryId, Set<String> tagNames) {
        Article existing = articleRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("文章不存在"));
        
        existing.setTitle(article.getTitle());
        existing.setSummary(article.getSummary());
        existing.setContent(article.getContent());
        existing.setPublished(article.getPublished());
        
        if (categoryId != null) {
            Category category = categoryService.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("分类不存在"));
            existing.setCategory(category);
        } else {
            existing.setCategory(null);
        }
        
        Set<Tag> tags = new HashSet<>();
        if (tagNames != null && !tagNames.isEmpty()) {
            for (String tagName : tagNames) {
                Tag tag = tagService.findByName(tagName).orElseGet(() -> {
                    Tag newTag = new Tag();
                    newTag.setName(tagName);
                    return tagService.create(newTag);
                });
                tags.add(tag);
            }
        }
        existing.setTags(tags);
        
        return articleRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Article article = articleRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("文章不存在"));
        articleRepository.delete(article);
    }

    private ArticleDTO toDTO(Article article) {
        ArticleDTO dto = new ArticleDTO();
        dto.setId(article.getId());
        dto.setTitle(article.getTitle());
        dto.setSummary(article.getSummary());
        dto.setContent(article.getContent());
        dto.setViewCount(article.getViewCount());
        dto.setPublished(article.getPublished());
        dto.setCreatedAt(article.getCreatedAt());
        dto.setUpdatedAt(article.getUpdatedAt());
        
        if (article.getCategory() != null) {
            CategoryDTO categoryDTO = new CategoryDTO();
            categoryDTO.setId(article.getCategory().getId());
            categoryDTO.setName(article.getCategory().getName());
            categoryDTO.setDescription(article.getCategory().getDescription());
            dto.setCategory(categoryDTO);
        }
        
        if (article.getTags() != null) {
            Set<TagDTO> tagDTOs = article.getTags().stream().map(tag -> {
                TagDTO tagDTO = new TagDTO();
                tagDTO.setId(tag.getId());
                tagDTO.setName(tag.getName());
                return tagDTO;
            }).collect(Collectors.toSet());
            dto.setTags(tagDTOs);
        }
        
        return dto;
    }
}
