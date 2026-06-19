package com.rikkie.bongda.service;

import com.rikkie.bongda.entity.Comment;
import com.rikkie.bongda.entity.News;
import com.rikkie.bongda.entity.User;
import com.rikkie.bongda.repository.CommentRepository;
import com.rikkie.bongda.repository.NewsRepository;
import com.rikkie.bongda.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    @Autowired private CommentRepository commentRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private NewsRepository newsRepository;

    public List<Comment> getCommentsByNewsId(Long newsId) {
        return commentRepository.findByNewsIdOrderByCreatedAtDesc(newsId);
    }

    public Comment createCommentByUsername(Long newsId, String content, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));
        News news = newsRepository.findById(newsId)
                .orElseThrow(() -> new RuntimeException("Bài viết không tồn tại"));
        Comment comment = Comment.builder()
                .content(content)
                .user(user)
                .news(news)
                .build();
        return commentRepository.save(comment);
    }

    public void deleteComment(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bình luận không tồn tại với id: " + id));
        commentRepository.delete(comment);
    }
}
