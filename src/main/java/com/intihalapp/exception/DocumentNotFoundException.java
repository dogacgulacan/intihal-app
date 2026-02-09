package com.intihalapp.exception;

import org.springframework.http.HttpStatus;

public class DocumentNotFoundException extends BusinessException {
    public DocumentNotFoundException(String documentId) {
        super("Document not found: " + documentId, "DOCUMENT_NOT_FOUND", HttpStatus.NOT_FOUND);
    }
}
