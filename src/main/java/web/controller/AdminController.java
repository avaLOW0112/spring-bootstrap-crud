package web.controller;

import jakarta.validation.Valid;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import web.model.User;
import web.repository.RoleRepository;
import web.service.UserService;

import java.util.HashSet;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final RoleRepository roleRepository;

    public AdminController(UserService userService, RoleRepository roleRepository) {
        this.userService = userService;
        this.roleRepository = roleRepository;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal User principal, Model model) {
        model.addAttribute("newUser", new User());
        model.addAttribute("tab", "all");
        fill(principal, model);
        return "admin";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("newUser") User user, BindingResult result,
                       @RequestParam(name = "roleIds", required = false) List<Long> roleIds,
                       @AuthenticationPrincipal User principal, Model model,
                       RedirectAttributes attributes) {
        if (roleIds == null) {
            result.rejectValue("roles", "empty", "Choose at least one role");
        } else {
            user.setRoles(new HashSet<>(roleRepository.findAllById(roleIds)));
        }
        if (user.getId() == null && (user.getPassword() == null || user.getPassword().isBlank())) {
            result.rejectValue("password", "empty", "Password is required");
        }
        User same = userService.findByEmail(user.getEmail());
        if (same != null && !same.getId().equals(user.getId())) {
            result.rejectValue("email", "duplicate", "Email is already used");
        }
        if (result.hasErrors()) {
            if (user.getId() != null) {
                attributes.addFlashAttribute("errors", result.getAllErrors().stream()
                        .map(DefaultMessageSourceResolvable::getDefaultMessage).toList());
                return "redirect:/admin";
            }
            model.addAttribute("tab", "new");
            fill(principal, model);
            return "admin";
        }
        if (user.getId() == null) {
            userService.save(user);
        } else {
            userService.update(user);
        }
        return "redirect:/admin";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam(name = "id") Long id) {
        userService.delete(id);
        return "redirect:/admin";
    }

    private void fill(User principal, Model model) {
        User current = userService.findById(principal.getId());
        model.addAttribute("current", current != null ? current : principal);
        model.addAttribute("users", userService.findAll());
        model.addAttribute("allRoles", roleRepository.findAll());
    }
}
