
package com.example.Docmind_demo.Controller;

import com.example.Docmind_demo.Dto.AIResponseDto;
import com.example.Docmind_demo.Dto.ChatRequestDto;
import com.example.Docmind_demo.Dto.DocumentResponseDto;
import com.example.Docmind_demo.Dto.DocumentContentResponseDto;
import com.example.Docmind_demo.Entity.Document;
import com.example.Docmind_demo.Service.DocumentService;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping
    public List<DocumentResponseDto> getDocuments() {

        return documentService.getAllDocuments()
                .stream()
                .map(documentService::convertToDto)
                .toList();
    }

    @PostMapping("/upload")
    public DocumentResponseDto uploadDocument(
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        return documentService.convertToDto(
                documentService.uploadDocument(file)
        );
    }

    @GetMapping("/{id}")
    public DocumentContentResponseDto getDocumentById(
            @PathVariable Long id) {

        Document document = documentService.getAllDocuments()
                .stream()
                .filter(doc -> doc.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Document not found with id: " + id
                ));

        return documentService.convertToContentDto(document);
    }

    @GetMapping("/search")
    public List<DocumentResponseDto> searchDocuments(
            @RequestParam String keyword) {

        return documentService.searchDocuments(keyword)
                .stream()
                .map(documentService::convertToDto)
                .toList();
    }

    @DeleteMapping("/{id}")
    public String deleteDocument(@PathVariable Long id) {

        documentService.deleteDocument(id);

        return "Document deleted successfully with id: " + id;
    }

    @GetMapping("/{id}/summary")
    public AIResponseDto summarizeDocument(@PathVariable Long id) {

        return documentService.generateDocumentSummary(id);
    }

    @PostMapping("/{id}/chat")
    public AIResponseDto chatWithDocument(
            @PathVariable Long id,
            @RequestBody ChatRequestDto request) {

        return documentService.chatWithDocumentAI(
                id,
                request.getQuestion()
        );
    }
}
