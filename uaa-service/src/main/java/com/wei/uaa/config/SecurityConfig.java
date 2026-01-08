package com.wei.uaa.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wei.uaa.entity.UserRole;
import com.wei.uaa.repository.UserRepository;
import com.wei.uaa.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;
import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    
    @Autowired(required = false)
    private AuthenticationProvider ldapAuthenticationProvider;
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            LambdaQueryWrapper<com.wei.uaa.entity.User> userQuery = new LambdaQueryWrapper<>();
            userQuery.eq(com.wei.uaa.entity.User::getUsername, username);
            com.wei.uaa.entity.User user = userRepository.selectOne(userQuery);
            
            if (user == null) {
                throw new UsernameNotFoundException("User not found: " + username);
            }
            
            LambdaQueryWrapper<UserRole> roleQuery = new LambdaQueryWrapper<>();
            roleQuery.eq(UserRole::getUserId, user.getId());
            List<UserRole> userRoles = userRoleRepository.selectList(roleQuery);
            
            List<String> roleNames = userRoles.stream()
                    .map(userRole -> "ROLE_" + userRole.getRoleId())
                    .collect(Collectors.toList());
            
            return User.withUsername(user.getUsername())
                    .password(user.getPassword())
                    .authorities(roleNames.stream()
                            .map(SimpleGrantedAuthority::new)
                            .collect(Collectors.toList()))
                    .build();
        };
    }
    
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService());
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }
    
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/oauth2/**", "/login/**", "/error").permitAll()
                        .anyRequest().authenticated()
                );
        return http.build();
    }
}