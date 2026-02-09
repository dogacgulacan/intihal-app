package com.intihalapp.dto;

import java.time.Instant;

/**
 * Kullanıcıdan gelen doküman giriş verisi.
 */
public class DocumentIngestDto {
    private String title;
    private String author;
    private String content;
    private String sourceType;
    private Instant createdAt;

    // Standart Getter ve Setter Metotları
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}