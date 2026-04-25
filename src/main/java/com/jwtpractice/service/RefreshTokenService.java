package com.jwtpractice.service;


import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.jwtpractice.entity.RefreshToken;
import com.jwtpractice.entity.UserInfo;
import com.jwtpractice.repo.RefreshTokenRepository;
import com.jwtpractice.repo.UserInfoRepository;



@Service
public class RefreshTokenService {

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserInfoRepository userInfoRepository;

    @Value("${auth.jwt-refresh-token-validity}")
    private long JWT_REFRESH_TOKEN_VALIDITY;

    public RefreshToken createRefreshToken(String username) {

        UserInfo user = userInfoRepository.findByUserEmail(username).get();
        RefreshToken refreshToken = user.getRefreshToken();

        if (refreshToken == null) {
            refreshToken = RefreshToken.builder().userInfo(user).refreshToken(UUID.randomUUID().toString())
                    .expiry(Instant.now().plusMillis(JWT_REFRESH_TOKEN_VALIDITY)).build();
        } else {
            refreshToken.setExpiry(Instant.now().plusMillis(JWT_REFRESH_TOKEN_VALIDITY));
        }
        user.setRefreshToken(refreshToken);

        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken verifyRefreshToken(String refreshToken) {

        RefreshToken token = refreshTokenRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Given token does not exist in db"));

        if (token.getExpiry().compareTo(Instant.now()) < 0) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException(
                    token.getRefreshToken() + " Refresh token was expired. Please make a new signin request");
        }

        return token;
    }

}
