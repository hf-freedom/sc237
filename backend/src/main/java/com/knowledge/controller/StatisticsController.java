package com.knowledge.controller;

import com.knowledge.model.Statistics;
import com.knowledge.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin(origins = "http://localhost:3006")
public class StatisticsController {

    @Autowired
    private DocumentService documentService;

    @GetMapping
    public ResponseEntity<Statistics> getStatistics() {
        return ResponseEntity.ok(documentService.getStatistics());
    }
}
