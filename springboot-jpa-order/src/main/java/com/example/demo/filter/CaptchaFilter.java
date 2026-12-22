package com.example.demo.filter;

import java.io.IOException;

import org.springframework.web.filter.OncePerRequestFilter;

import com.example.demo.controller.CaptchaController;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class CaptchaFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // 1. 只檢查送出登入表單的 POST /login。
        boolean loginRequest =
                "POST".equalsIgnoreCase(request.getMethod())
                && "/login".equals(request.getServletPath());

        if (!loginRequest) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. 取得既有 Session；沒有就回傳 null，不建立新的。
        HttpSession session = request.getSession(false);

        // 3. 取得伺服器保存的正確答案。


        String expectedCode = session == null
                ? null
                : (String) session.getAttribute(
                        CaptchaController.CAPTCHA_SESSION_KEY);

        // 4. 取得使用者在表單輸入的檢核碼。
        String inputCode = request.getParameter("captcha");

        // 5. 沒有答案、沒有輸入，或比對錯誤，都拒絕登入。
        //    本課程採不分大小寫，並移除輸入前後空白。
        if (expectedCode == null
                || inputCode == null
                || !expectedCode.equalsIgnoreCase(inputCode.trim())) {

            response.sendRedirect(
                    request.getContextPath() + "/login?captchaError");

            // 必須停止，不能繼續往下驗證帳密。
            return;
        }

        // 6. 檢核碼正確，交給後面的 Spring Security 驗證帳密。
        filterChain.doFilter(request, response);
    }
}