package com.inventra.inventorymanagement.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "users")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    private Role role;

    private String firstName;
    private String lastName;

    @Column(length = 100, unique = true, nullable = false)
    private String email;

    @Column(length = 50, unique = true, nullable = false)
    private String username;

    @Column(length = 255, nullable = false)
    private String hash_password;

    private String phoneNumber;
    private String address;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<LoginHistory> loginHistories;

    // === UserDetails method implementations ===

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(() -> "ROLE_" + role.name());
    }

    @Override
    public String getPassword() {
        return hash_password;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // You can customize this based on your logic
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // You can customize this based on your logic
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // You can customize this based on your logic
    }

    @Override
    public boolean isEnabled() {
        return true; // You can customize this based on your logic
    }

    public String getName() {
        return (firstName != null ? firstName : "") +
                (lastName != null && !lastName.isBlank() ? " " + lastName : "");
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            this.firstName = null;
            this.lastName = null;
            return;
        }
        String[] parts = name.trim().split("\\s+", 2);
        this.firstName = parts[0];
        this.lastName = parts.length > 1 ? parts[1] : "";
    }
}
