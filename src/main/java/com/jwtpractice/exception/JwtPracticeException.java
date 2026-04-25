package com.jwtpractice.exception;


import com.jwtpractice.dto.JwtPracticeResponse;

public class JwtPracticeException extends RuntimeException{

    private static final long serialVersionUID = 1L;
    private JwtPracticeResponse jwtPracticeException;

    public JwtPracticeException(JwtPracticeResponse jwtPracticeException) {
        this.jwtPracticeException = jwtPracticeException;
    }

    public JwtPracticeResponse getJwtPracticeException() {
        return jwtPracticeException;
    }
}
