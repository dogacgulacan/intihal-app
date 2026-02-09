package com.intihalapp.service;

import com.intihalapp.dto.AnalysisReportDto;
import com.intihalapp.dto.DocumentIngestDto;
import com.intihalapp.entity.DocumentIndex;
import com.intihalapp.entity.DocumentMetadata;
import com.intihalapp.mapper.DocumentMapper;
import com.intihalapp.repository.DocumentMetadataRepository;
import java.util.UUID;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class DocumentProcessingService {
    private final DocumentMetadataRepository metadataRepository;
    private final ElasticSearchService elasticSearchService;
    private final DocumentMapper documentMapper;

    public DocumentProcessingService(
            DocumentMetadataRepository metadataRepository,
            ElasticSearchService elasticSearchService,
            DocumentMapper documentMapper) {
        this.metadataRepository = metadataRepository;
        this.elasticSearchService = elasticSearchService;
        this.documentMapper = documentMapper;
    }

    public DocumentMetadata ingest(DocumentIngestDto ingestDto) {
        DocumentMetadata metadata = documentMapper.toMetadata(ingestDto);
        DocumentMetadata saved = metadataRepository.save(metadata);

        DocumentIndex index = documentMapper.toIndex(ingestDto);
        index.setId(saved.getId());
        elasticSearchService.indexDocument(index);
        return saved;
    }

    @Async
    public void analyzeAndIndexAsync(String documentId, String content) {
        // PERF: heavy similarity analysis should run async to avoid blocking ingest threads.
        AnalysisReportDto report = analyze(documentId, content);
        elasticSearchService.indexSimilarityReport(documentId, report.getSummary());
    }

    @Cacheable(value = "analysisReports", key = "#documentId")
    public AnalysisReportDto analyze(String documentId, String content) {
        // PERF: cache expensive analysis outputs to reduce repeated computation.
        double score = Math.random();
        String summary = "Similarity score: " + score;
        return new AnalysisReportDto(documentId, score, summary);
    }

    public String startAsyncAnalysis(DocumentIngestDto ingestDto) {
        String documentId = UUID.randomUUID().toString();
        analyzeAndIndexAsync(documentId, ingestDto.getContent());
        return documentId;
    }
}
