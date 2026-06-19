package com.rikkie.bongda.controller;

import com.rikkie.bongda.entity.News;
import com.rikkie.bongda.service.CommentService;
import com.rikkie.bongda.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class NewsController {

    @Autowired private NewsService newsService;
    @Autowired private CommentService commentService;

    // ==================== PUBLIC ====================
    @GetMapping("/news")
    public String newsPage(@RequestParam(required = false) String category, Model model) {
        model.addAttribute("newsList",
                category != null && !category.isBlank()
                        ? newsService.getNewsByCategory(category)
                        : newsService.getAllNews());
        model.addAttribute("currentCategory", category);
        return "news";
    }

    @GetMapping("/news/{id}")
    public String newsDetail(@PathVariable Long id, Model model) {
        model.addAttribute("article", newsService.getNewsById(id));
        model.addAttribute("comments", commentService.getCommentsByNewsId(id));
        return "news-detail";
    }

    @PostMapping("/news/{id}/comment")
    public String postComment(@PathVariable Long id,
                              @RequestParam String content,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes ra) {
        if (userDetails == null) return "redirect:/login";
        try {
            commentService.createCommentByUsername(id, content, userDetails.getUsername());
            ra.addFlashAttribute("success", "Đã đăng bình luận!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/news/" + id;
    }

    @GetMapping("/news/{newsId}/comment/{commentId}/delete")
    public String deleteComment(@PathVariable Long newsId,
                                @PathVariable Long commentId,
                                RedirectAttributes ra) {
        try {
            commentService.deleteComment(commentId);
            ra.addFlashAttribute("success", "Đã xóa bình luận!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/news/" + newsId;
    }

    // ==================== ADMIN ====================
    @GetMapping("/admin/news")
    public String adminNews(Model model) {
        model.addAttribute("newsList", newsService.getAllNews());
        return "admin/news";
    }

    @GetMapping("/admin/news/new")
    public String newNewsForm(Model model) {
        model.addAttribute("article", new News());
        return "admin/news-form";
    }

    @GetMapping("/admin/news/{id}/edit")
    public String editNewsForm(@PathVariable Long id, Model model) {
        model.addAttribute("article", newsService.findById(id));
        return "admin/news-form";
    }

    @PostMapping("/admin/news/save")
    public String saveNews(@RequestParam(required = false) Long id,
                           @RequestParam String title,
                           @RequestParam String category,
                           @RequestParam(required = false) String thumbnailUrl,
                           @RequestParam String content,
                           @AuthenticationPrincipal UserDetails userDetails,
                           RedirectAttributes ra) {
        try {
            if (id != null) {
                newsService.updateNews(id, title, category, thumbnailUrl, content);
            } else {
                newsService.createNews(title, category, thumbnailUrl, content, userDetails.getUsername());
            }
            ra.addFlashAttribute("success", "Lưu bài viết thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/news";
    }

    @GetMapping("/admin/news/{id}/delete")
    public String deleteNews(@PathVariable Long id, RedirectAttributes ra) {
        try {
            newsService.deleteNews(id);
            ra.addFlashAttribute("success", "Đã xóa bài viết!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/news";
    }
}
