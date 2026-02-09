package com.intihalapp.mapper;

import com.intihalapp.dto.DocumentIngestDto;
import com.intihalapp.entity.DocumentIndex;
import com.intihalapp.entity.DocumentMetadata;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "default")
public interface DocumentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "contentHash", source = "content", qualifiedByName = "sha256")
    @Mapping(target = "createdAt", source = "createdAt",
             defaultExpression = "java(java.time.Instant.now())")
    DocumentMetadata toMetadata(DocumentIngestDto source);

    @Mapping(target = "id", ignore = true)
    DocumentIndex toIndex(DocumentIngestDto source);

    @Named("sha256")
    default String sha256(String content) {
        if (content == null) return null;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(hash.length * 2);
            for (byte b : hash) builder.append(String.format("%02x", b));
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}