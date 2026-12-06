package co.piieel.web.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.WebAttributes;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/admin/login")
    public String login(HttpSession sesion, Model modelo) {
        if (sesion.getAttribute(WebAttributes.AUTHENTICATION_EXCEPTION) instanceof AuthenticationException causa) {
            modelo.addAttribute("error", causa.getMessage());
            sesion.removeAttribute(WebAttributes.AUTHENTICATION_EXCEPTION);
        }
        return "admin/login";
    }
}
