package web.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import web.model.User;
import web.service.UserService;

@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/user")
    public String profile(@AuthenticationPrincipal User principal, Model model) {
        User current = userService.findById(principal.getId());
        model.addAttribute("current", current != null ? current : principal);
        return "user";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
