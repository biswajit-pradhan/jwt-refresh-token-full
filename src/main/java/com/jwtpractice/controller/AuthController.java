package com.jwtpractice.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jwtpractice.dto.JwtRequest;
import com.jwtpractice.dto.JwtResponse;
import com.jwtpractice.dto.RefreshTokenRequest;
import com.jwtpractice.entity.RefreshToken;
import com.jwtpractice.entity.UserInfo;
import com.jwtpractice.security.JwtHelper;
import com.jwtpractice.service.RefreshTokenService;
import com.jwtpractice.service.UserInfoService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = { "*" })
@Slf4j
public class AuthController {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private AuthenticationManager manager;

    @Autowired
    private JwtHelper helper;

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @DeleteMapping("/logout")
    @Operation(summary = "Logout the user", description = "This will delete the refresh token from db")
    public ResponseEntity<Void> logoutUser(@RequestHeader("Authorization") String token) {
        userInfoService.logoutUser(token);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/signup")
    @Operation(summary = "Signup the user", description = "This will return an UserInfo object")
    public ResponseEntity<UserInfo> createUser(@RequestBody UserInfo user) {
        return ResponseEntity.ok(userInfoService.addUser(user));
    }

    @PostMapping("/login")
    @Operation(summary = "Login the user", description = "This will return a JwtResponse object")
    public ResponseEntity<JwtResponse> login(@RequestBody JwtRequest request) {
        this.doAuthenticate(request.getUsername(), request.getPassword());

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        String token = this.helper.generateToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getUsername());
        JwtResponse response = JwtResponse.builder().jwtToken(token).refreshToken(refreshToken.getRefreshToken())
                .build();

        log.info("Login Details");
        log.info("==============");
        log.info("username= \"{}\" Roles= {}", userDetails.getUsername(), userDetails.getAuthorities());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/updatePasswordByUserId/{userId}")
    @Operation(summary = "Update password of an user using userId", description = "This will return an UserInfo object whose password has updated")
    public ResponseEntity<UserInfo> updatePasswordByUserId(@PathVariable("userId") Integer userId,
                                                           @RequestParam("newPassword") String newPassword) {
        return ResponseEntity.ok(userInfoService.updatePasswordByUserId(userId, newPassword));
    }

    @PatchMapping("/updatePasswordByUsername/{username}")
    @Operation(summary = "Update password of an user using username", description = "This will return an UserInfo object whose password has updated")
    public ResponseEntity<UserInfo> updatePasswordByUsername(@PathVariable("username") String username,
                                                             @RequestParam("newPassword") String newPassword) {
        return ResponseEntity.ok(userInfoService.updatePasswordByUsername(username, newPassword));
    }

    @GetMapping("/decodeJwt")
    @Operation(summary = "Decode the Jwt", description = "This will return a string of payload from jwt token")
    public ResponseEntity<String> decodeJwt(@RequestParam(name = "token") String token) {
        return ResponseEntity.ok(userInfoService.decodeJwt(token));
    }

    @PostMapping("/refreshToken")
    @Operation(summary = "create a refresh token", description = "This will return a new jwt token")
    public JwtResponse refreshToken(@RequestBody RefreshTokenRequest refreshTokenRequest) {
        RefreshToken oldToken = refreshTokenService.verifyRefreshToken(refreshTokenRequest.getRefreshToken());
        UserInfo userInfo = oldToken.getUserInfo();
        
        // 1. Generate new tokens
        UserDetails userDetails = userDetailsService.loadUserByUsername(userInfo.getUserEmail());
        String newJwtToken = this.helper.generateToken(userDetails);
        
        // 2. ROTATE: Create a brand new refresh token and delete the old one
        RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(userInfo.getUserEmail());
        
        return JwtResponse.builder()
                .jwtToken(newJwtToken)
                .refreshToken(newRefreshToken.getRefreshToken()) // Return the new one
                .build();
    }


    private void doAuthenticate(String username, String password) {

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(username,
                password);
        try {
            manager.authenticate(authentication);

        } catch (Exception e) {
            throw new BadCredentialsException(" Invalid Username or Password  !!");
        }

    }

}
