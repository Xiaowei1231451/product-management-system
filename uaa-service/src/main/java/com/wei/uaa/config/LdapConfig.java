package com.wei.uaa.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.ldap.query.LdapQueryBuilder;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.List;

@Configuration
@ConditionalOnProperty(name = "ldap.enabled", havingValue = "true")
@RequiredArgsConstructor
public class LdapConfig {
    
    @Bean
    public LdapContextSource ldapContextSource() {
        LdapContextSource contextSource = new LdapContextSource();
        contextSource.setUrl("ldap://ldap:389");
        contextSource.setBase("dc=example,dc=com");
        contextSource.setUserDn("cn=admin,dc=example,dc=com");
        contextSource.setPassword("admin");
        contextSource.afterPropertiesSet();
        return contextSource;
    }
    
    @Bean
    public LdapTemplate ldapTemplate(LdapContextSource ldapContextSource) {
        return new LdapTemplate(ldapContextSource);
    }
    
    @Bean
    public AuthenticationProvider ldapAuthenticationProvider(LdapContextSource ldapContextSource) {
        return new AuthenticationProvider() {
            @Override
            public Authentication authenticate(Authentication authentication) throws AuthenticationException {
                String username = authentication.getName();
                String password = authentication.getCredentials().toString();
                
                try {
                    LdapTemplate ldapTemplate = new LdapTemplate(ldapContextSource);
                    
                    String userDn = String.format("cn=%s,ou=users,dc=example,dc=com", username);
                    
                    ldapTemplate.authenticate(LdapQueryBuilder.query().where("objectClass").is("person")
                            .and("cn").is(username), password);
                    
                    List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                    authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                    
                    UserDetails userDetails = User.builder()
                            .username(username)
                            .password(password)
                            .authorities(authorities)
                            .build();
                    
                    return new UsernamePasswordAuthenticationToken(userDetails, password, authorities);
                } catch (Exception e) {
                    throw new BadCredentialsException("LDAP authentication failed: " + e.getMessage());
                }
            }
            
            @Override
            public boolean supports(Class<?> authentication) {
                return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
            }
        };
    }
}