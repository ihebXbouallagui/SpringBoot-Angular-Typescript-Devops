package tn.esprit.ezlearning.controller;

import tn.esprit.ezlearning.entity.User;
import tn.esprit.ezlearning.service.UserService;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "http://localhost:4200") // allow Angular
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ✅ EXISTING: Get all users
    @GetMapping
    public List<User> getUsers() {
        return userService.getAllUsers();
    }

    // ✅ EXISTING: Create user manually
    @PostMapping
    public User createUser(@RequestBody User user) {
        return userService.createUser(user);
    }

    // ✅ EXISTING: Get user by Keycloak ID
    @GetMapping("/keycloak/{id}")
    public Optional<User> getUserByKeycloakId(@PathVariable String id) {
        return userService.getUserByKeycloakId(id);
    }

    // ✅ EXISTING: Delete user
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }


    @PostMapping("/sync")
    public ResponseEntity<?> syncUser(@AuthenticationPrincipal Jwt jwt) {

        try {
            if (jwt == null) {
                return ResponseEntity.status(401).body("Unauthorized - JWT is missing");
            }

            String keycloakId = jwt.getSubject();
            String email = jwt.getClaim("email");
            String username = jwt.getClaim("preferred_username");

            System.out.println("✅ USER FROM TOKEN:");
            System.out.println("ID: " + keycloakId);
            System.out.println("EMAIL: " + email);
            System.out.println("USERNAME: " + username);

            // 🔥 CHECK IF USER EXISTS
            Optional<User> existingUser = userService.getUserByKeycloakId(keycloakId);

            if (existingUser.isPresent()) {
                User user = existingUser.get();
                user.setEmail(email);
                user.setUsername(username);

                userService.createUser(user); // UPDATE

                return ResponseEntity.ok("User updated successfully");
            }

            // 🔥 CREATE NEW USER
            User user = new User();
            user.setKeycloakId(keycloakId);
            user.setEmail(email);
            user.setUsername(username);
            user.setRole("USER");
            user.setCredits(1);

            // 🔥 SAVE USER
            User savedUser = userService.createUser(user);

            System.out.println("✅ User saved successfully with ID: " + savedUser.getId());

            return ResponseEntity.ok("User created successfully");

        } catch (Exception e) {

            // 🔥 FULL ERROR LOG
            System.err.println("❌ ERROR while saving user:");
            e.printStackTrace();

            return ResponseEntity
                    .status(500)
                    .body("Error while saving user: " + e.getMessage());
        }
    }
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@AuthenticationPrincipal Jwt jwt) {

        if (jwt == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        String keycloakId = jwt.getSubject();

        Optional<User> user = userService.getUserByKeycloakId(keycloakId);

        if (user.isPresent()) {
            return ResponseEntity.ok(user.get());
        } else {
            return ResponseEntity.status(404).body("User not found in DB");
        }
    }
    @PostMapping("/{id}/credits/add")
    public ResponseEntity<?> addCredits(@PathVariable Long id, @RequestParam int amount) {
        Optional<User> userOpt = userService.getUserById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body("User not found");
        }

        User user = userOpt.get();
        user.setCredits((user.getCredits() == null ? 0 : user.getCredits()) + amount);
        userService.createUser(user); // save updated user

        return ResponseEntity.ok(user);
    }
}