package com.example.demo.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;

@SpringBootTest
public class CheckPassword_User {
	
	@Autowired
	private UserRepository userRepository;
	
	private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
	
	@Test
	public void check() {
		// 模擬使用者輸入
		String username = "alice";
		String password = "1111";
		
		// 1.查詢 [使用者] 帳號資訊
		User user = userRepository.findByUsername(username).get();
		
		// 2.取得 [使用者] 密碼的雜湊值
		String encodePassword = user.getPassword();
		
		// 3.比對密碼
		boolean correct = passwordEncoder.matches(password, encodePassword);
		
		// 4.印出結果
		System.out.printf("密碼輸入: %s 比對結果: %b%n", password, correct);
	}
	
}
