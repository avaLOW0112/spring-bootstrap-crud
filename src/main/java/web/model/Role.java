package web.model;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;

import java.util.Objects;

@Entity
@Table(name = "roles")
public class Role implements GrantedAuthority {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    public Role() { }
    public Role(String name) { this.name = name; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getShortName() { return name.replace("ROLE_", ""); }

    @Override
    public String getAuthority() { return name; }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Role r && Objects.equals(name, r.name));
    }

    @Override
    public int hashCode() { return Objects.hash(name); }
}
