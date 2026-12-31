package web.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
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
    public String list(Model model) {
        model.addAttribute("users", userService.findAll());
        return "users";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("allRoles", roleRepository.findAll());
        return "user-form";
    }

    @GetMapping("/edit")
    public String editForm(@RequestParam(name = "id") Long id, Model model) {
        User user = userService.findById(id);
        if (user == null) {
            return "redirect:/admin";
        }
        model.addAttribute("user", user);
        model.addAttribute("allRoles", roleRepository.findAll());
        return "user-form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("user") User user, BindingResult result,
                       @RequestParam(name = "roleIds", required = false) List<Long> roleIds, Model model) {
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
            model.addAttribute("allRoles", roleRepository.findAll());
            return "user-form";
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
}
