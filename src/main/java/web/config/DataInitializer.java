package web.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import web.model.Role;
import web.model.User;
import web.repository.RoleRepository;
import web.service.UserService;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserService userService;

    public DataInitializer(RoleRepository roleRepository, UserService userService) {
        this.roleRepository = roleRepository;
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        Role admin = role("ROLE_ADMIN");
        Role user = role("ROLE_USER");
        create("Admin", 28, "admin@mail.ru", "admin", Set.of(admin));
        create("User", 38, "user@mail.ru", "user", Set.of(user));
    }

    private Role role(String name) {
        return roleRepository.findByName(name).orElseGet(() -> roleRepository.save(new Role(name)));
    }

    private void create(String name, int age, String email, String password, Set<Role> roles) {
        if (userService.findByEmail(email) != null) {
            return;
        }
        User user = new User();
        user.setFirstName(name);
        user.setLastName(name);
        user.setAge(age);
        user.setEmail(email);
        user.setPassword(password);
        user.setRoles(new HashSet<>(roles));
        userService.save(user);
    }
}
