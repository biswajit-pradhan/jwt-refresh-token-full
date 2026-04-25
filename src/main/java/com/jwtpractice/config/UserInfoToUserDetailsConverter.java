package com.jwtpractice.config;


import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.jwtpractice.entity.UserInfo;


public class UserInfoToUserDetailsConverter implements UserDetails {

    private static final long serialVersionUID = 1L;
    private String username;
    private String password;
    private List<GrantedAuthority> authorities;
    private String userName;

    public UserInfoToUserDetailsConverter(UserInfo userInfo) {
        this.username = userInfo.getUserEmail();
        this.password = userInfo.getUserPassword();
        this.authorities = Arrays.stream(userInfo.getUserRoles().split(",")).map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
        this.userName = userInfo.getUserName();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    public String getUserName() {
        return userName;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
