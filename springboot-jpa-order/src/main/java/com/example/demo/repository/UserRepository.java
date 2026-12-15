package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.User;

public interface UserRepository extends JpaRepository<User, Integer> {
	
	// 根據登入帳號查詢使用者
	Optional<User> findByUsername(String username);
	
}
