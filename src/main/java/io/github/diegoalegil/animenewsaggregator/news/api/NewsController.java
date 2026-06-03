package io.github.diegoalegil.animenewsaggregator.news.api;

import io.github.diegoalegil.animenewsaggregator.config.AnimeNewsProperties;
import io.github.diegoalegil.animenewsaggregator.news.service.NewsItemService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Read-only REST API for aggregated news.
 */
@RestController
@RequestMapping("/api/v1/news")
public class NewsController {

    private final NewsItemService newsItemService;
    private final int latestSize;

    public NewsController(NewsItemService newsItemService, AnimeNewsProperties properties) {
        this.newsItemService = newsItemService;
        this.latestSize = properties.latestSize();
    }

    @GetMapping
    public Page<NewsResponse> list(@Valid NewsSearchRequest request, Pageable pageable) {
        return newsItemService
                .search(request.source(), request.from(), request.to(), request.q(), pageable)
                .map(NewsResponse::from);
    }

    @GetMapping("/latest")
    public List<NewsResponse> latest() {
        return newsItemService.latest(latestSize).stream().map(NewsResponse::from).toList();
    }

    @GetMapping("/{id}")
    public NewsResponse byId(@PathVariable UUID id) {
        return newsItemService.findById(id)
                .map(NewsResponse::from)
                .orElseThrow(() -> new NewsItemNotFoundException(id));
    }
}
