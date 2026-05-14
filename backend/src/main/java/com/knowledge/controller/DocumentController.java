package com.knowledge.controller;

import com.knowledge.model.Document;
import com.knowledge.model.DocumentVersion;
import com.knowledge.model.Statistics;
import com.knowledge.model.dto.ApprovalDto;
import com.knowledge.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = "http://localhost:3006")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    @PostMapping
    public ResponseEntity<Document> createDocument(@RequestBody Document document) {
        return ResponseEntity.ok(documentService.createDocument(document));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Document> updateDocument(@PathVariable String id, @RequestBody Document document) {
        Document updated = documentService.updateDocument(id, document);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<Document> submitForApproval(@PathVariable String id) {
        Document document = documentService.submitForApproval(id);
        return document != null ? ResponseEntity.ok(document) : ResponseEntity.notFound().build();
    }

    @PostMapping("/approve")
    public ResponseEntity<Document> approveDocument(@RequestBody ApprovalDto dto) {
        Document document = documentService.approveDocument(dto);
        return document != null ? ResponseEntity.ok(document) : ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/new-version")
    public ResponseEntity<Document> createNewVersion(@PathVariable String id, @RequestBody Map<String, String> body) {
        String changeLog = body.getOrDefault("changeLog", "");
        Document document = documentService.createNewVersion(id, changeLog);
        return document != null ? ResponseEntity.ok(document) : ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/off-shelf")
    public ResponseEntity<Document> offShelf(@PathVariable String id) {
        Document document = documentService.offShelf(id);
        return document != null ? ResponseEntity.ok(document) : ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/archive")
    public ResponseEntity<Document> archive(@PathVariable String id) {
        Document document = documentService.archive(id);
        return document != null ? ResponseEntity.ok(document) : ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Document> getDocument(@PathVariable String id) {
        Document document = documentService.getDocument(id);
        return document != null ? ResponseEntity.ok(document) : ResponseEntity.notFound().build();
    }

    @GetMapping
    public ResponseEntity<List<Document>> getAllDocuments() {
        return ResponseEntity.ok(documentService.getAllDocuments());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Document>> searchDocuments(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "所有部门") String userDepartment) {
        return ResponseEntity.ok(documentService.searchDocuments(keyword, categoryId, tag, status, userDepartment));
    }

    @GetMapping("/{id}/versions")
    public ResponseEntity<List<DocumentVersion>> getVersionHistory(@PathVariable String id) {
        return ResponseEntity.ok(documentService.getVersionHistory(id));
    }

    @PostMapping("/{id}/favorite")
    public ResponseEntity<Map<String, Object>> toggleFavorite(@PathVariable String id, @RequestBody Map<String, String> body) {
        String userId = body.get("userId");
        boolean isFavorite = documentService.toggleFavorite(userId, id);
        return ResponseEntity.ok(Map.of("isFavorite", isFavorite));
    }

    @GetMapping("/reminders/{userId}")
    public ResponseEntity<List<String>> getExpiryReminders(@PathVariable String userId) {
        return ResponseEntity.ok(documentService.getExpiryReminders(userId));
    }
}
