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
	
	// 不需要寫 post login
	// login 驗證是由 SpringSecurity 來處理
	// 前端帳號密碼的欄位名稱一定要是 username/password
	
}
