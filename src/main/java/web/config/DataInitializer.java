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
        create("Admin", "admin@mail.ru", "admin", Set.of(admin, user));
        create("User", "user@mail.ru", "user", Set.of(user));
    }

    private Role role(String name) {
        return roleRepository.findByName(name).orElseGet(() -> roleRepository.save(new Role(name)));
    }

    private void create(String name, String email, String password, Set<Role> roles) {
        if (userService.findByEmail(email) != null) {
            return;
        }
        User user = new User();
        user.setFirstName(name);
        user.setLastName("Test");
        user.setEmail(email);
        user.setPassword(password);
        user.setRoles(new HashSet<>(roles));
        userService.save(user);
    }
}
