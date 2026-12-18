package web.trabalhodaw1.core.security.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login(HtmxRequest htmxRequest) {
        return htmxRequest.isHtmxRequest() ? "login :: formulario" : "login";
    }

    @PostMapping("/login-error")
    public String loginError(String username, Model model) {
        model.addAttribute("username", username);
        model.addAttribute("erroLogin", true);
        return "login :: formulario";
    }
}
