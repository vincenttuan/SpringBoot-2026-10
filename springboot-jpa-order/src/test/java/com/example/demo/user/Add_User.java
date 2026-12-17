package com.example.demo.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.Commit;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;

@SpringBootTest
public class Add_User {
	
	@Autowired
	private UserRepository userRepository;
	
	// 自行建立密碼編碼器
	private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
	
	@Test
	@Transactional
	@Commit
	public void add() {
		createUser("admin", "1234", "ADMIN");
		createUser("alice", "1111", "USER");
		createUser("bob",   "2222", "USER");
		
		createUser("jason", "3333", "USER");
	}
	
	private void createUser(String username, String password, String role) {
		
		// 過濾已存在的帳號
		if(userRepository.findByUsername(username).isPresent()) {
			System.out.printf("%s 帳號已存在無法新增%n", username);
			return;
		}
		
		// 建立使用者
		User user = new User();
		user.setUsername(username);
		user.setPassword(passwordEncoder.encode(password)); // 將密碼雜湊
		user.setRole(role);
		user.setEnabled(true);
		
		// 儲存
		userRepository.save(user);
		System.out.printf("%s 帳號新增成功%n", username);
		
	}
	
}
