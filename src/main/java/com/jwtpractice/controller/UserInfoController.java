package com.jwtpractice.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jwtpractice.service.UserInfoService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/user")
@CrossOrigin(origins = {"*"},allowedHeaders = {"*"})
public class UserInfoController {

    @Autowired
    private UserInfoService userInfoService;

    @GetMapping("/welcome")
    @Operation(summary = "Show welcome message", description = "This will return a welcome message")
    public String welcome() {
        return "Welcome to Basic Banking System!!";
    }

    @GetMapping("/getUserByUserId/{userId}")
    @Operation(summary = "Get user by userId", description = "This will return an UserInfo object")
    public ResponseEntity<?> welcome(@PathVariable("userId") Integer userId) {
        return ResponseEntity.ok(userInfoService.getUserByUserId(userId));
    }

    @Operation(summary = "Get all the users", description = "This will return a list of UserInfo objects")
    @GetMapping("/getAllUsers")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(userInfoService.getAllUsers());
    }

    @Operation(summary = "Delete an user using userId", description = "This will return an UserInfo object which has been deleted")
    @DeleteMapping("/deleteUserByUserId/{userId}")
    public ResponseEntity<?> deleteUserByUserId(@PathVariable("userId") Integer userId) {
        return ResponseEntity.ok(userInfoService.deleteUserByUserId(userId));
    }

    @DeleteMapping("/deleteUserByUsername/{username}")
    @Operation(summary = "Delete an user using username", description = "This will return an UserInfo object which has been deleted")
    public ResponseEntity<?> deleteUserByUserId(@PathVariable("username") String username) {
        return ResponseEntity.ok(userInfoService.deleteUserByUsername(username));
    }

}
