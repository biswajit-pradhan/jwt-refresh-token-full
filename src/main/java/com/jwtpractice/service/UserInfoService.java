package com.jwtpractice.service;

import com.jwtpractice.dto.JwtPracticeResponse;
import com.jwtpractice.entity.UserInfo;
import com.jwtpractice.exception.JwtPracticeException;
import com.jwtpractice.repo.RefreshTokenRepository;
import com.jwtpractice.repo.UserInfoRepository;
import com.jwtpractice.security.JwtHelper;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
public class UserInfoService {
    @Autowired
    private UserInfoRepository userInfoRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtHelper jwtHelper;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    public UserInfo addUser(UserInfo user) {
        // FIX: Use the repository to check existence directly in the database
        if (userInfoRepository.findByUserEmail(user.getUserEmail()).isPresent()) {
            throw new JwtPracticeException(JwtPracticeResponse.builder()
                    .message("User already exist with email " + user.getUserEmail()).status(HttpStatus.BAD_REQUEST).build());
        }
        user.setUserPassword(passwordEncoder.encode(user.getUserPassword()));
        return userInfoRepository.save(user);
    }

    public List<UserInfo> getAllUsers() {
        List<UserInfo> allUsers = userInfoRepository.findAll();
        if (allUsers.isEmpty()) {
            throw new JwtPracticeException(JwtPracticeResponse.builder().message("No Users available in database!!")
                    .status(HttpStatus.NOT_FOUND).build());
        }
        return allUsers;
    }

    public UserInfo deleteUserByUsername(String username) {
        Optional<UserInfo> isUserExist = userInfoRepository.findByUserEmail(username);
        if (isUserExist.isPresent()) {
            UserInfo data = UserInfo.builder().userId(isUserExist.get().getUserId())
                    .userEmail(isUserExist.get().getUserEmail()).userName(isUserExist.get().getUserName())
                    .userPassword(isUserExist.get().getUserPassword()).userRoles(isUserExist.get().getUserRoles()).build();
            userInfoRepository.deleteById(isUserExist.get().getUserId());
            return data;
        }
        throw new JwtPracticeException(JwtPracticeResponse.builder().status(HttpStatus.BAD_REQUEST)
                .message("No user available with username " + username).build());
    }

    public UserInfo deleteUserByUserId(Integer userId) {
        Optional<UserInfo> isUserExist = userInfoRepository.findById(userId);
        if (isUserExist.isPresent()) {
            if (isUserExist.get().getUserEmail().equals("admin@gmail.com")) {
                throw new JwtPracticeException(JwtPracticeResponse.builder().message("Super admin can't be deleted")
                        .status(HttpStatus.BAD_REQUEST).build());
            }
            UserInfo data = UserInfo.builder().userId(isUserExist.get().getUserId())
                    .userEmail(isUserExist.get().getUserEmail()).userName(isUserExist.get().getUserName())
                    .userPassword(isUserExist.get().getUserPassword()).userRoles(isUserExist.get().getUserRoles()).build();
            userInfoRepository.deleteById(isUserExist.get().getUserId());
            return data;
        }
        throw new JwtPracticeException(JwtPracticeResponse.builder().status(HttpStatus.BAD_REQUEST)
                .message("No user available with userId " + userId).build());
    }

    public UserInfo updatePasswordByUserId(Integer userId, String newPassword) {
        Optional<UserInfo> isUserExist = userInfoRepository.findById(userId);
        if (isUserExist.isPresent()) {
            isUserExist.get().setUserPassword(passwordEncoder.encode(newPassword));
            return userInfoRepository.save(isUserExist.get());
        }
        throw new JwtPracticeException(JwtPracticeResponse.builder().status(HttpStatus.BAD_REQUEST)
                .message("No user available with userId " + userId).build());
    }

    public UserInfo updatePasswordByUsername(String username, String newPassword) {
        Optional<UserInfo> isUserExist = userInfoRepository.findByUserEmail(username);
        System.out.println("New Password: " + newPassword);
        if (isUserExist.isPresent()) {
            isUserExist.get().setUserPassword(passwordEncoder.encode(newPassword));
            return userInfoRepository.save(isUserExist.get());
        }
        throw new JwtPracticeException(JwtPracticeResponse.builder().status(HttpStatus.BAD_REQUEST)
                .message("No user available with username " + username).build());
    }

    public String decodeJwt(String token) {
        String[] chunks = token.split("\\.");
        Base64.Decoder decoder = Base64.getUrlDecoder();

//		String header = new String(decoder.decode(chunks[0]));
        String payload = new String(decoder.decode(chunks[1]));

        return payload;

    }

    public UserInfo getUserByUserId(Integer userId) {
        Optional<UserInfo> isUserExist = userInfoRepository.findById(userId);
        if (isUserExist.isPresent()) {
            return isUserExist.get();
        }
        throw new JwtPracticeException(JwtPracticeResponse.builder().status(HttpStatus.BAD_REQUEST)
                .message("No user available with userId " + userId).build());
    }

    @Transactional
    public void logoutUser(String token) {
        String actualToken = token.startsWith("Bearer ") ? token.substring(7) : token;
        Optional<UserInfo> user = userInfoRepository.findByUserEmail(jwtHelper.getUsernameFromToken(actualToken));
        if (user.isEmpty()) {
            throw new JwtPracticeException(
                    JwtPracticeResponse.builder().status(HttpStatus.BAD_REQUEST).message("User not found").build());
        }
        refreshTokenRepository.deleteRefreshTokenByUserId(user.get().getUserId());
    }
}
