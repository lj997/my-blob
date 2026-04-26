package com.blog.service;

import com.blog.dto.TagDTO;
import com.blog.entity.Article;
import com.blog.entity.Tag;
import com.blog.repository.ArticleRepository;
import com.blog.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class TagService {

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private ArticleRepository articleRepository;

    public List<TagDTO> findAllWithArticleCount() {
        List<Object[]> results = tagRepository.findAllWithArticleCount();
        List<TagDTO> dtos = new ArrayList<>();
        for (Object[] result : results) {
            Tag tag = (Tag) result[0];
            Long count = (Long) result[1];
            dtos.add(toDTO(tag, count));
        }
        return dtos;
    }

    public List<Tag> findAll() {
        return tagRepository.findAll();
    }

    public Optional<Tag> findById(Long id) {
        return tagRepository.findById(id);
    }

    public Optional<Tag> findByName(String name) {
        List<Tag> tags = tagRepository.findByNameIn(java.util.Collections.singletonList(name));
        return tags.isEmpty() ? Optional.empty() : Optional.of(tags.get(0));
    }

    @Transactional
    public Tag create(Tag tag) {
        if (tagRepository.existsByName(tag.getName())) {
            throw new RuntimeException("标签名称已存在");
        }
        return tagRepository.save(tag);
    }

    @Transactional
    public void delete(Long id) {
        Tag tag = tagRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("标签不存在"));
        
        List<Article> articles = articleRepository.findByTagsContaining(tag);
        for (Article article : articles) {
            article.getTags().remove(tag);
            articleRepository.save(article);
        }
        
        tagRepository.delete(tag);
    }

    private TagDTO toDTO(Tag tag, Long articleCount) {
        TagDTO dto = new TagDTO();
        dto.setId(tag.getId());
        dto.setName(tag.getName());
        dto.setArticleCount(articleCount == null ? 0L : articleCount);
        return dto;
    }
}
