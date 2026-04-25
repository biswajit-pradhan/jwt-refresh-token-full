package com.jwtpractice.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JwtRequest {

    @Schema(example = "admin@gmail.com")
    private String username;

    @Schema(example = "Admin@123")
    private String password;

}