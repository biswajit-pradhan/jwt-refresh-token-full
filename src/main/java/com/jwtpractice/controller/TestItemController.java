package com.jwtpractice.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jwtpractice.entity.TestItem;
import com.jwtpractice.repo.TestItemRepository;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/items")
public class TestItemController {

    @Autowired
    private TestItemRepository testItemRepository;

    @GetMapping
    @Operation(summary = "Get all test items", description = "Protected endpoint to verify JWT authentication")
    public ResponseEntity<List<TestItem>> getAllItems() {
        return ResponseEntity.ok(testItemRepository.findAll());
    }

    @PostMapping
    @Operation(summary = "Create a test item", description = "Protected endpoint to verify JWT authentication")
    public ResponseEntity<TestItem> createItem(@RequestBody TestItem testItem) {
        return ResponseEntity.ok(testItemRepository.save(testItem));
    }
}
