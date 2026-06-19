package com.rikkie.bongda.repository;

import com.rikkie.bongda.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByNewsIdOrderByCreatedAtDesc(Long newsId);
}
