package com.intihalapp.mapper;

import com.intihalapp.dto.DocumentIngestDto;
import com.intihalapp.entity.DocumentIndex;
import com.intihalapp.entity.DocumentMetadata;
import java.time.Instant;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class DocumentMapperManual implements DocumentMapper {

    @Override
    public DocumentMetadata toMetadata(DocumentIngestDto source) {
        if (source == null) {
            return null;
        }
        DocumentMetadata metadata = new DocumentMetadata();
        metadata.setTitle(source.getTitle());
        metadata.setAuthor(source.getAuthor());
        metadata.setSourceType(source.getSourceType());
        Instant createdAt = source.getCreatedAt() != null ? source.getCreatedAt() : Instant.now();
        metadata.setCreatedAt(createdAt);
        metadata.setContentHash(sha256(source.getContent()));
        return metadata;
    }

    @Override
    public DocumentIndex toIndex(DocumentIngestDto source) {
        if (source == null) {
            return null;
        }
        DocumentIndex index = new DocumentIndex();
        index.setTitle(source.getTitle());
        index.setContent(source.getContent());
        return index;
    }
}
