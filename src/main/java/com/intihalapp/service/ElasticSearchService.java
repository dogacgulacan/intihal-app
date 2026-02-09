package com.intihalapp.service;

import com.intihalapp.entity.DocumentIndex;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;

@Service
public class ElasticSearchService {
    private final ElasticsearchOperations elasticsearchOperations;

    public ElasticSearchService(ElasticsearchOperations elasticsearchOperations) {
        this.elasticsearchOperations = elasticsearchOperations;
    }

    public void indexDocument(DocumentIndex documentIndex) {
        // PERF: bulk indexing should be used in large ETL loads.
        ensureIndex();
        elasticsearchOperations.save(documentIndex);
    }

    public void indexSimilarityReport(String documentId, String summary) {
        ensureIndex();
        DocumentIndex reportIndex = new DocumentIndex();
        reportIndex.setId(documentId);
        reportIndex.setTitle("Similarity Report");
        reportIndex.setContent(summary);
        elasticsearchOperations.save(reportIndex);
    }

    public List<DocumentIndex> searchByContent(String query, int limit) {
        ensureIndex();
        // PERF: limit + pagination to keep ES response sizes bounded.
        NativeQuery nativeQuery = NativeQuery.builder()
                .withQuery(q -> q.match(m -> m.field("content").query(query)))
                .withPageable(PageRequest.of(0, limit))
                .build();
        SearchHits<DocumentIndex> hits = elasticsearchOperations.search(nativeQuery, DocumentIndex.class);
        return hits.getSearchHits().stream().map(SearchHit::getContent).toList();
    }

    private void ensureIndex() {
        var indexOps = elasticsearchOperations.indexOps(DocumentIndex.class);
        if (!indexOps.exists()) {
            indexOps.create();
            indexOps.putMapping(indexOps.createMapping(DocumentIndex.class));
        }
    }
}
