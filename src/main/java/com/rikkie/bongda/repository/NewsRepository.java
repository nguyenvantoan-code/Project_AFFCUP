package com.rikkie.bongda.repository;

import com.rikkie.bongda.entity.News;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NewsRepository extends JpaRepository<News, Long> {
    List<News> findAllByOrderByCreatedAtDesc();
    List<News> findByCategoryOrderByCreatedAtDesc(String category);
}
