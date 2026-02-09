package com.intihalapp.controller;

import com.intihalapp.dto.AnalysisReportDto;
import com.intihalapp.dto.DocumentIngestDto;
import com.intihalapp.entity.DocumentIndex;
import com.intihalapp.entity.DocumentMetadata;
import com.intihalapp.service.DocumentProcessingService;
import com.intihalapp.service.ElasticSearchService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final DocumentProcessingService processingService;
    private final ElasticSearchService elasticSearchService;

    public DocumentController(
            DocumentProcessingService processingService,
            ElasticSearchService elasticSearchService) {
        this.processingService = processingService;
        this.elasticSearchService = elasticSearchService;
    }

    @PostMapping("/ingest")
    public DocumentMetadata ingest(@RequestBody DocumentIngestDto ingestDto) {
        return processingService.ingest(ingestDto);
    }

    @PostMapping("/analyze")
    public String analyzeAsync(@RequestBody DocumentIngestDto ingestDto) {
        return processingService.startAsyncAnalysis(ingestDto);
    }

    @GetMapping("/analysis")
    public AnalysisReportDto analysis(@RequestParam("documentId") String documentId,
                                      @RequestParam("content") String content) {
        return processingService.analyze(documentId, content);
    }

    @GetMapping("/search")
    public List<DocumentIndex> search(@RequestParam("q") String query,
                                      @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return elasticSearchService.searchByContent(query, limit);
    }
}
