package com.example.thresholdalert.security;

import com.example.thresholdalert.model.User;
import com.example.thresholdalert.model.enums.Role;
import com.example.thresholdalert.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Locale;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserPrincipal loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email.toLowerCase(Locale.ROOT).trim())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return new UserPrincipal(user);
    }

    public UserPrincipal loadUserById(String userId) throws UsernameNotFoundException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return new UserPrincipal(user);
    }

    /** Authenticated principal carrying MongoDB userId, display name, email, and single Role. */
    public static class UserPrincipal implements UserDetails {
        private final String id;
        private final String name;
        private final String email;
        private final String passwordHash;
        private final Role role;
        private final List<GrantedAuthority> authorities;

        public UserPrincipal(User user) {
            this.id = user.getId();
            this.name = user.getName();
            this.email = user.getEmail();
            this.passwordHash = user.getPasswordHash();
            this.role = user.getRole();
            this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public Role getRole() {
            return role;
        }

        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
            return authorities;
        }

        @Override
        public String getPassword() {
            return passwordHash;
        }

        @Override
        public String getUsername() {
            return email;
        }
    }
}
