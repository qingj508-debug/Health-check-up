package com.qinlin.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    @Autowired
    private SpringSecurityUserService springSecurityUserService;

    //密码加密器
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    //认证提供者，替代旧的 AuthenticationManagerBuilder
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(springSecurityUserService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 双层lambda，关闭X-Frame-Options，允许iframe嵌套页面
                .headers(headers -> headers.frameOptions(frameConfig -> frameConfig.disable()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/static/**", "/css/**", "/img/**", "/plugins/**", "/js/**", "/login.html").permitAll()
                        .requestMatchers("/pages/**").authenticated()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login.html")
                        .loginProcessingUrl("/login.do")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/pages/main.html", true)
                        .failureForwardUrl("/login.html")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login.html")
                        .clearAuthentication(true)
                        .invalidateHttpSession(true)
                        .deleteCookies("usernameCookie", "urlCookie")
                )
                .csrf(csrf -> csrf.disable());

        return http.build();
    }
}
