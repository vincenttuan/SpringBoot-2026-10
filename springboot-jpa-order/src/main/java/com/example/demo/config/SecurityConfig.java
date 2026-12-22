package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	// 設定登入規則
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		
		http.authorizeHttpRequests(auth -> 
				auth.requestMatchers("/login", "/css/**", "/js/**", "/images/**").permitAll()
					.anyRequest().authenticated())
			.formLogin(form -> form.defaultSuccessUrl("/orders", true).permitAll())
			.logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll());
		
		return http.build();
		
	}
	
}
