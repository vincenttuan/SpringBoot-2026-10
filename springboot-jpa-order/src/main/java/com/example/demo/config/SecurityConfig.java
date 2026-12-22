package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.demo.filter.CaptchaFilter;

@Configuration
public class SecurityConfig {
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	// 設定登入規則
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		
		http.authorizeHttpRequests(auth -> auth
					.requestMatchers("/login", "/css/**", "/js/**", "/images/**", "/captcha").permitAll()
					.anyRequest().authenticated()
			)
			.formLogin(form -> form
					//.defaultSuccessUrl("/orders", true).permitAll()
					.loginPage("/login") // GET 請求
					.loginProcessingUrl("/login") // POST 請求 (要與 Login 表單的 action 設定請求一致 )
					.defaultSuccessUrl("/orders", true)
					.failureUrl("/login?error")
					.permitAll()
			)
			.logout(logout -> logout
					.logoutSuccessUrl("/login?logout")
					.permitAll()
			);
		
		// 驗證檢核碼的 filter, 要在 Spring Security 驗證帳號與密碼之前
		http.addFilterBefore(new CaptchaFilter(), UsernamePasswordAuthenticationFilter.class);
		
		
		return http.build();
		
	}
	
}
