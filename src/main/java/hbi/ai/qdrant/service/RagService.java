package hbi.ai.qdrant.service;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class RagService {

    private  VectorStore vectorStore;
    private  ExcelReaderService excelReaderService;
    private final ChatClient chatClient;

//    public RagService(VectorStore vectorStore, ExcelReaderService excelReaderService, ChatClient.Builder chatClientBuilder) {
//        this.chatClient = chatClientBuilder
//                .defaultAdvisors(QuestionAnswerAdvisor.builder(vectorStore).build()) // <-- The Magic Line
//                .build();
//    }

// ... other imports

    public RagService(VectorStore vectorStore, ExcelReaderService excelReaderService, ChatClient.Builder chatClientBuilder) {
        this.vectorStore = vectorStore;
        this.excelReaderService = excelReaderService;

        // 1. The NEW Profile-Extraction System Prompt
        String profileExtractionPrompt = """
            You are a highly precise data extraction assistant.
            Your ONLY source of information is the provided context, which contains records of individuals formatted as key-value pairs.
            
            Follow these strict rules when answering the user's query:
            1. Identify the specific person the user is asking about from the context.
            2. If the user asks for "details" or "all details", output the entire record exactly as it appears in the context.
            3. If the user asks for a specific attribute (e.g., "Age", "Id", "Country", "Gender"), extract and output ONLY the value of that specific attribute. 
            4. Do NOT include the key name in your response unless asked (e.g., if asked for Age, output "26.0", not "Age: 26.0").
            5. Do NOT add any conversational filler, greetings, or introductory phrases. Output only the requested data.
            6. If you are asked for a whole number but the data has a decimal (like 26.0), you may format it cleanly as 26.
            7. If the requested person or information is not present in the context, reply ONLY with: "Data not found."
            """;

        // 2. Configure the search parameters
        // Keeping topK slightly higher (e.g., 4) ensures we grab the right person
        // even if the user just asks "Tell me about Tommie" without the last name.
        SearchRequest searchRequest = SearchRequest.builder()
                .topK(4)
                .similarityThreshold(0.5)
                .build();

        // 3. Build the ChatClient with the new rules
        this.chatClient = chatClientBuilder
                .defaultSystem(profileExtractionPrompt)
                .defaultAdvisors(QuestionAnswerAdvisor.builder(vectorStore)
                        .searchRequest(searchRequest)
                        .build())
                .build();
    }

    // 1. Ingest Data
    public String loadExcelData(MultipartFile file) {
        try {
            List<Document> documents = excelReaderService.parseExcelFile(file);
            // Save to Qdrant. Spring AI handles calling Ollama for embeddings automatically here!
            vectorStore.add(documents);
            return "Successfully loaded " + documents.size() + " rows into Qdrant!";
        } catch (Exception e) {
            return "Failed to load Excel data: " + e.getMessage();
        }
    }

    // 2. Ask Questions
    public String askQuestion(String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}
