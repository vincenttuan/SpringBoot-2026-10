package com.example.demo.user;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
public class Add_User {
	
	@Test
	@Transactional
	@Commit
	public void add() {
		createUser("admin", "1234", "ADMIN");
		createUser("alice", "1111", "USER");
		createUser("bob",   "2222", "USER");
	}
	
	private void createUser(String username, String password, String role) {
		
	}
	
}
