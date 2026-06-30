package com.grama.waste.config;

import jakarta.servlet.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        switch (role) {
            case "ROLE_ADMIN"   -> response.sendRedirect("/admin/dashboard");
            case "ROLE_CITIZEN" -> response.sendRedirect("/citizen/dashboard");
            case "ROLE_CLEANER" -> response.sendRedirect("/cleaner/dashboard");
            default             -> response.sendRedirect("/landing");
        }
    }
}
