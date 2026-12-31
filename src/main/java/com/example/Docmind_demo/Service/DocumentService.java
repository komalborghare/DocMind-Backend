
package com.example.Docmind_demo.Service;

import com.example.Docmind_demo.Dto.AIResponseDto;
import com.example.Docmind_demo.Dto.DocumentContentResponseDto;
import com.example.Docmind_demo.Dto.DocumentResponseDto;
import com.example.Docmind_demo.Entity.Document;
import com.example.Docmind_demo.Exception.InvalidFileException;
import com.example.Docmind_demo.Repository.DocumentRepository;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.pdmodel.PDDocument;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final GeminiAIService geminiAIService;

    public DocumentService(
            DocumentRepository documentRepository,
            GeminiAIService geminiAIService) {

        this.documentRepository = documentRepository;
        this.geminiAIService = geminiAIService;
    }

    public Document saveDocument(Document document) {
        return documentRepository.save(document);
    }

    public List<Document> getAllDocuments() {
        return documentRepository.findAll();
    }

    public Document uploadDocument(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new InvalidFileException(
                    "File is empty. Please upload a valid file."
            );
        }

        String fileName = file.getOriginalFilename();

        if (fileName == null) {
            throw new InvalidFileException(
                    "File name is missing."
            );
        }

        String lowerFileName = fileName.toLowerCase(Locale.ROOT);

        if (!(lowerFileName.endsWith(".txt")
                || lowerFileName.endsWith(".pdf")
                || lowerFileName.endsWith(".docx"))) {

            throw new InvalidFileException(
                    "Only TXT, PDF and DOCX files are allowed."
            );
        }

        String content;

        if (lowerFileName.endsWith(".pdf")) {

            try (PDDocument pdfDocument =
                         Loader.loadPDF(file.getBytes())) {

                PDFTextStripper pdfTextStripper =
                        new PDFTextStripper();

                content = pdfTextStripper.getText(pdfDocument);
            }

        } else if (lowerFileName.endsWith(".docx")) {

            try (XWPFDocument wordDocument =
                         new XWPFDocument(file.getInputStream());
                 XWPFWordExtractor extractor =
                         new XWPFWordExtractor(wordDocument)) {

                content = extractor.getText();
            }

        } else {

            content = new String(
                    file.getBytes(),
                    StandardCharsets.UTF_8
            );
        }

        Document document = new Document(
                fileName,
                fileName,
                content
        );

        return documentRepository.save(document);
    }

    public DocumentResponseDto convertToDto(Document document) {

        return new DocumentResponseDto(
                document.getId(),
                document.getTitle(),
                document.getFileName()
        );
    }

    public DocumentContentResponseDto convertToContentDto(
            Document document) {

        return new DocumentContentResponseDto(
                document.getId(),
                document.getTitle(),
                document.getFileName(),
                document.getContent()
        );
    }

    public List<Document> searchDocuments(String keyword) {
        return documentRepository.searchDocuments(keyword);
    }

    public void deleteDocument(Long id) {

        if (!documentRepository.existsById(id)) {
            throw new RuntimeException(
                    "Document not found with id: " + id
            );
        }

        documentRepository.deleteById(id);
    }

    public String chatWithDocument(Long id, String question) {

        Document document = documentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Document not found with ID: " + id
                        ));

        return geminiAIService.askQuestion(
                document.getContent(),
                question
        );
    }

    public AIResponseDto generateDocumentSummary(Long id) {

        Document document = documentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Document not found with ID: " + id
                        ));

        String summary = geminiAIService.generateSummary(
                document.getContent()
        );

        return new AIResponseDto(
                id,
                summary,
                "summary"
        );
    }

    public AIResponseDto chatWithDocumentAI(
            Long id,
            String question) {

        Document document = documentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Document not found with ID: " + id
                        ));

        String answer = geminiAIService.askQuestion(
                document.getContent(),
                question
        );

        return new AIResponseDto(
                id,
                answer,
                "chat"
        );
    }
}
