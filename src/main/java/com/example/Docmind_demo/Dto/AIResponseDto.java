package com.example.Docmind_demo.Dto;

public class AIResponseDto {

    private Long documentId;
    private String response;
    private String type;

    public AIResponseDto() {
    }

    public AIResponseDto(Long documentId, String response, String type) {
        this.documentId = documentId;
        this.response = response;
        this.type = type;
    }

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
