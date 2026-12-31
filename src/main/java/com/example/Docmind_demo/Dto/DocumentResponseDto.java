package com.example.Docmind_demo.Dto;

public class DocumentResponseDto {

    private Long id;
    private String title;
    private String fileName;

    public DocumentResponseDto(Long id, String title, String fileName) {
        this.id = id;
        this.title = title;
        this.fileName = fileName;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getFileName() {
        return fileName;
    }
}