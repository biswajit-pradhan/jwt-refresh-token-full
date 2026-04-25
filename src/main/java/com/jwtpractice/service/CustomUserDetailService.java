package com.jwtpractice.service;


import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.jwtpractice.config.UserInfoToUserDetailsConverter;
import com.jwtpractice.entity.UserInfo;
import com.jwtpractice.repo.UserInfoRepository;



@Service
public class CustomUserDetailService implements UserDetailsService {

    @Autowired
    private UserInfoRepository userInfoRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<UserInfo> userInfo = userInfoRepository.findByUserEmail(username);
        return userInfo.map(UserInfoToUserDetailsConverter::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username:" + username));

    }

}
