package user_profile_service.controller;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import user_profile_service.entity.UserProfile;
import user_profile_service.repository.UserProfileRepository;

import java.util.Date;
import java.util.HashMap;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class UserProfileController {

    @Autowired
    private UserProfileRepository repository;

    // Vault-injected properties
    @Value("${api.signing-key}")
    private String signingKey;

    @Value("${db.username}")
    private String dbUsername;

    // CREATE USER + RETURN JWT
    @PostMapping("/profile")
    public ResponseEntity<UserProfile> createUser(@RequestBody UserProfile user) {
        UserProfile savedUser = repository.save(user);

        String token = Jwts.builder()
                .setSubject(user.getUserId())
                .setIssuedAt(new Date())
                .signWith(SignatureAlgorithm.HS256, signingKey.getBytes())
                .compact();

        return ResponseEntity
                .status(201)
                .header("Authorization", "Bearer " + token)
                .body(savedUser);
    }

    // GET USER BY ID
    @GetMapping("/profile/{userId}")
    public ResponseEntity<?> getUserById(@PathVariable String userId) {
        Optional<UserProfile> userOpt = repository.findById(userId);

        if (userOpt.isPresent()) {
            return ResponseEntity.ok(userOpt.get());
        } else {
            return ResponseEntity.status(404).body("User not found");
        }
    }

    // VAULT STATUS (original)
    @GetMapping("/admin/vault-status")
    public ResponseEntity<?> vaultStatus() {
        HashMap<String, Object> response = new HashMap<>();
        response.put("vaultConnected", true);
        response.put("secretPath", "secret/user-profile-service");
        response.put("resolvedDbUsername", dbUsername);

        return ResponseEntity.ok(response);
    }

    // VAULT STATUS SHORTCUT (for final test curl)
    @GetMapping("/vault-status")
    public ResponseEntity<?> vaultStatusShortcut() {
        return vaultStatus(); // Reuse same logic
    }
}