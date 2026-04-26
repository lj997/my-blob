package com.blog.service;

import com.blog.dto.CommentDTO;
import com.blog.entity.Article;
import com.blog.entity.Comment;
import com.blog.repository.ArticleRepository;
import com.blog.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ArticleRepository articleRepository;

    public Page<CommentDTO> findApprovedCommentsByArticleId(Long articleId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Comment> comments = commentRepository.findByArticleIdAndApprovedTrueOrderByCreatedAtDesc(articleId, pageable);
        return comments.map(this::toDTO);
    }

    public List<CommentDTO> findApprovedCommentsByArticleId(Long articleId) {
        List<Comment> comments = commentRepository.findByArticleIdAndApprovedTrueOrderByCreatedAtDesc(articleId);
        return comments.stream().map(this::toDTO).collect(Collectors.toList());
    }

    public Page<CommentDTO> findPendingComments(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Comment> comments = commentRepository.findByApprovedFalseOrderByCreatedAtDesc(pageable);
        return comments.map(this::toDTO);
    }

    public Page<CommentDTO> findAllComments(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Comment> comments = commentRepository.findAllByOrderByCreatedAtDesc(pageable);
        return comments.map(this::toDTO);
    }

    public Long getPendingCommentCount() {
        return commentRepository.countByApprovedFalse();
    }

    public Optional<Comment> findById(Long id) {
        return commentRepository.findById(id);
    }

    @Transactional
    public Comment create(Long articleId, Comment comment) {
        Article article = articleRepository.findPublishedById(articleId);
        if (article == null) {
            throw new RuntimeException("文章不存在或未发布");
        }
        comment.setArticle(article);
        comment.setApproved(false);
        return commentRepository.save(comment);
    }

    @Transactional
    public Comment approve(Long id) {
        Comment comment = commentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("评论不存在"));
        comment.setApproved(true);
        return commentRepository.save(comment);
    }

    @Transactional
    public void delete(Long id) {
        Comment comment = commentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("评论不存在"));
        commentRepository.delete(comment);
    }

    private CommentDTO toDTO(Comment comment) {
        CommentDTO dto = new CommentDTO();
        dto.setId(comment.getId());
        dto.setArticleId(comment.getArticle().getId());
        dto.setArticleTitle(comment.getArticle().getTitle());
        dto.setNickname(comment.getNickname());
        dto.setContent(comment.getContent());
        dto.setApproved(comment.getApproved());
        dto.setCreatedAt(comment.getCreatedAt());
        return dto;
    }
}
