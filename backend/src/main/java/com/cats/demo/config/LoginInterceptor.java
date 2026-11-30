package com.cats.demo.config;

import com.cats.demo.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** Redirects any Thymeleaf page request to /login unless the cats_jwt cookie holds a valid, known researcher. */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    private final AuthService authService;

    public LoginInterceptor(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        boolean authenticated = WebRequestUtils.cookieValue(request, GlobalModelAttributes.JWT_COOKIE_NAME)
                .flatMap(authService::resolve)
                .isPresent();
        if (authenticated) {
            return true;
        }
        response.sendRedirect("/login");
        return false;
    }
}
