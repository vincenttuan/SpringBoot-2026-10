package com.example.demo.controller;


import java.io.IOException;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class CaptchaController {
	
	public static final String CAPTCHA_SESSION_KEY = "20261222";
	
	@GetMapping(value = "/captcha", produces = MediaType.IMAGE_PNG_VALUE)
	public void captcha(HttpSession session, HttpServletResponse response) throws IOException {
		// 1.產生檢核碼
		// 寬 160 高 60 字元 4 個 20 條干擾線
		LineCaptcha captcha = CaptchaUtil.createLineCaptcha(160, 60, 4, 20);
		
		// 2.將答案保存在 session 變數中
		session.setAttribute(CAPTCHA_SESSION_KEY, captcha.getCode());
		
		// 3.告訴瀏覽器說我要回應內容是 png 圖片
		response.setContentType(MediaType.IMAGE_PNG_VALUE);
		
		// 避免瀏覽器快取舊圖片(強制使用最新圖片)
		response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
		response.setHeader("Pragma", "no-cache");
		response.setDateHeader("Expires", 0);
		
		// 4.將圖片直接輸出給瀏覽器
		captcha.write(response.getOutputStream());
		
	}
}
