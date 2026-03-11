package hbi.ai.qdrant.controller;


import hbi.ai.qdrant.service.RagService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class AppController {

    private final RagService ragService;

    public AppController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/load")
    public ResponseEntity<String> loadExcelData(@RequestParam("file") MultipartFile file) {
        String response = ragService.loadExcelData(file);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/ask")
    public ResponseEntity<String> askQuestion(@RequestParam("query") String query) {
        String answer = ragService.askQuestion(query);
        return ResponseEntity.ok(answer);
    }
}
