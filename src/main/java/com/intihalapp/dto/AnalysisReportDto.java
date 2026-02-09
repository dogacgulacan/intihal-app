package com.intihalapp.dto;

import java.io.Serializable;

public class AnalysisReportDto implements Serializable {
    private static final long serialVersionUID = 1L;
    private String documentId;
    private double similarityScore;
    private String summary;

    public AnalysisReportDto() {
    }

    public AnalysisReportDto(String documentId, double similarityScore, String summary) {
        this.documentId = documentId;
        this.similarityScore = similarityScore;
        this.summary = summary;
    }

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public double getSimilarityScore() {
        return similarityScore;
    }

    public void setSimilarityScore(double similarityScore) {
        this.similarityScore = similarityScore;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }
}
