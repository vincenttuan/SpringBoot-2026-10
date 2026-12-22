package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class LoginController {
	
	// Login 登入頁
	@GetMapping("/login")
	public String login() {
		return "login";
	}
	
}
