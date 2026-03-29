package org.ihebut.patent.patent.controller;

import lombok.RequiredArgsConstructor;
import org.ihebut.patent.patent.dto.HomeContentPayload;
import org.ihebut.patent.patent.entity.CmsArticle;
import org.ihebut.patent.patent.service.CmsService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminCmsController {
    private final CmsService cmsService;

    @GetMapping("/home-content")
    public HomeContentPayload getHomeContent() {
        return cmsService.getHomeContent();
    }

    @PostMapping("/home-content")
    public HomeContentPayload updateHomeContent(@RequestBody HomeContentPayload dto) {
        return cmsService.updateHomeContent(dto);
    }

    @GetMapping("/articles")
    public List<CmsArticle> getAllArticles() {
        return cmsService.getAllArticles();
    }

    @GetMapping("/articles/{id}")
    public CmsArticle getArticle(@PathVariable Long id) {
        return cmsService.getAllArticles().stream()
                .filter(article -> id.equals(article.getId()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "文章不存在"));
    }

    @PostMapping("/articles")
    public CmsArticle saveArticle(@RequestBody CmsArticle article) {
        return cmsService.saveArticle(article);
    }

    @PutMapping("/articles/{id}")
    public CmsArticle updateArticle(@PathVariable Long id, @RequestBody CmsArticle article) {
        article.setId(id);
        return cmsService.saveArticle(article);
    }

    @DeleteMapping("/articles/{id}")
    public void deleteArticle(@PathVariable Long id) {
        cmsService.deleteArticle(id);
    }
}
