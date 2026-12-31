
package com.example.Docmind_demo.Service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import org.springframework.stereotype.Service;

@Service
public class GeminiAIService {

    public String generateSummary(String documentContent) {

        String apiKey = System.getenv("GOOGLE_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new RuntimeException("Google API key is missing.");
        }

        if (documentContent == null || documentContent.isBlank()) {
            throw new RuntimeException("Document content is empty.");
        }

        try (Client client = Client.builder()
                .apiKey(apiKey)
                .build()) {

            String prompt = """
                    Summarize this document in simple English.
                    Provide a short summary and 5 important bullet points.

                    Document:
                    """ + documentContent;

            GenerateContentResponse response =
                    client.models.generateContent(
                            "gemini-3.5-flash-lite",
                            prompt,
                            null
                    );

            String summary = response.text();

            if (summary == null || summary.isBlank()) {
                throw new RuntimeException("Gemini returned an empty summary.");
            }

            return summary;

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(
                    "Gemini AI failed: " + e.getMessage(), e
            );
        }
    }

    public String askQuestion(String documentContent, String question) {

        String apiKey = System.getenv("GOOGLE_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new RuntimeException("Google API key is missing.");
        }

        if (documentContent == null || documentContent.isBlank()) {
            throw new RuntimeException("Document content is empty.");
        }

        if (question == null || question.isBlank()) {
            throw new RuntimeException("Question is empty.");
        }

        try (Client client = Client.builder()
                .apiKey(apiKey)
                .build()) {

            String prompt = """
                    Answer the user's question using only the given document.
                    If the answer is not present in the document, say so.
                    Explain in simple English.

                    Document:
                    """ + documentContent + """

                    User Question:
                    """ + question;

            GenerateContentResponse response =
                    client.models.generateContent(
                            "gemini-3.5-flash-lite",
                            prompt,
                            null
                    );

            String answer = response.text();

            if (answer == null || answer.isBlank()) {
                throw new RuntimeException("Gemini returned an empty answer.");
            }

            return answer;

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(
                    "Gemini AI failed: " + e.getMessage(), e
            );
        }
    }
}
