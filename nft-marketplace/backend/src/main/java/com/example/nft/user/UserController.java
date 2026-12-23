package com.example.nft.user;

import java.math.BigDecimal;
import java.security.Principal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class UserController {

    private final AuthService auth;
    private final UserRepository users;

    public UserController(AuthService auth, UserRepository users) {
        this.auth = auth;
        this.users = users;
    }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthService.Session register(@Valid @RequestBody Credentials body) {
        return auth.register(body.username(), body.password());
    }

    @PostMapping("/auth/login")
    public AuthService.Session login(@Valid @RequestBody Credentials body) {
        return auth.login(body.username(), body.password());
    }

    @GetMapping("/me")
    public Profile me(Principal principal) {
        return users.findByUsername(principal.getName())
                .map(user -> new Profile(user.getUsername(), user.getBalance()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    public record Credentials(
            @NotNull(message = "Enter a username")
            @Pattern(regexp = "[A-Za-z0-9_]{3,20}",
                    message = "Username must be 3 to 20 letters, numbers or underscores")
            String username,
            @NotNull(message = "Enter a password")
            @Size(min = 8, max = 72, message = "Password must be 8 to 72 characters")
            String password) {
    }

    public record Profile(String username, BigDecimal balance) {
    }
}
