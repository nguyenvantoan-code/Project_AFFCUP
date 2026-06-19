package com.rikkie.bongda.service;

import com.rikkie.bongda.entity.News;
import com.rikkie.bongda.entity.User;
import com.rikkie.bongda.repository.NewsRepository;
import com.rikkie.bongda.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NewsService {

    @Autowired private NewsRepository newsRepository;
    @Autowired private UserRepository userRepository;

    public List<News> getAllNews() {
        return newsRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<News> getNewsByCategory(String category) {
        return newsRepository.findByCategoryOrderByCreatedAtDesc(category);
    }

    public News findById(Long id) {
        return newsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tin tức không tồn tại với id: " + id));
    }

    @Transactional
    public News getNewsById(Long id) {
        News news = findById(id);
        news.setViewCount(news.getViewCount() + 1);
        return newsRepository.save(news);
    }

    public News createNews(String title, String category, String thumbnailUrl, String content, String username) {
        User author = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Tác giả không tồn tại"));
        News news = News.builder()
                .title(title)
                .category(category)
                .thumbnailUrl(thumbnailUrl)
                .content(content)
                .author(author)
                .viewCount(0)
                .build();
        return newsRepository.save(news);
    }

    public News updateNews(Long id, String title, String category, String thumbnailUrl, String content) {
        News news = findById(id);
        news.setTitle(title);
        news.setCategory(category);
        news.setThumbnailUrl(thumbnailUrl);
        news.setContent(content);
        return newsRepository.save(news);
    }

    public void deleteNews(Long id) {
        newsRepository.delete(findById(id));
    }
}
