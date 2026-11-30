package com.cats.demo.controller.view;

import com.cats.demo.config.GlobalModelAttributes;
import com.cats.demo.dto.LoginResponseDTO;
import com.cats.demo.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

/** The Thymeleaf login gate: sets the same JWT the REST API issues, but as an HttpOnly cookie instead of a Bearer header. */
@Controller
public class LoginViewController {

    private final AuthService authService;
    private final long cookieMaxAgeSeconds;

    public LoginViewController(AuthService authService, @Value("${app.jwt.expiration-minutes}") long expirationMinutes) {
        this.authService = authService;
        this.cookieMaxAgeSeconds = expirationMinutes * 60;
    }

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password,
                         HttpServletResponse response, Model model) {
        try {
            LoginResponseDTO result = authService.login(username, password);
            Cookie cookie = new Cookie(GlobalModelAttributes.JWT_COOKIE_NAME, result.getToken());
            cookie.setHttpOnly(true);
            cookie.setPath("/");
            cookie.setMaxAge((int) cookieMaxAgeSeconds);
            response.addCookie(cookie);
            return "redirect:/";
        } catch (ResponseStatusException e) {
            model.addAttribute("error", "Invalid username or password.");
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        Cookie cookie = new Cookie(GlobalModelAttributes.JWT_COOKIE_NAME, "");
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        return "redirect:/login";
    }
}
