package tn.esprit.ezlearning.service;

import tn.esprit.ezlearning.entity.User;
import tn.esprit.ezlearning.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.List;
import java.util.Optional;
import java.util.Map;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ✅ GET ALL USERS
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // ✅ CREATE OR UPDATE USER
    public User createUser(User user) {
        return userRepository.save(user);
    }

    // ✅ FIND BY KEYCLOAK ID
    public Optional<User> getUserByKeycloakId(String keycloakId) {
        return userRepository.findByKeycloakId(keycloakId);
    }

    // ✅ DELETE USER MANUALLY
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    // 🔥 CHECK IF USER EXISTS IN KEYCLOAK
    public boolean existsInKeycloak(String keycloakId) {
        try {
            String url = "http://localhost:9090/admin/realms/Ezlearning/users/" + keycloakId;

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(getAdminToken());

            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response =
                    restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

            return response.getStatusCode().is2xxSuccessful();

        } catch (Exception e) {
            System.out.println("❌ User NOT found in Keycloak: " + keycloakId);
            return false;
        }
    }

    // 🔐 GET ADMIN TOKEN FROM KEYCLOAK
    private String getAdminToken() {
        String url = "http://localhost:9090/realms/master/protocol/openid-connect/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        String body = "client_id=admin-cli" +
                "&username=aymenselmi2169@gmail.com" +       // ⚠️ CHANGE THIS
                "&password=aymenselmi123" +       // ⚠️ CHANGE THIS
                "&grant_type=password";

        HttpEntity<String> request = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response =
                restTemplate.postForEntity(url, request, Map.class);

        return (String) response.getBody().get("access_token");
    }

    // 🔥 AUTO SYNC DELETED USERS
    @Scheduled(fixedRate = 30000) // every 30 seconds
    public void syncDeletedUsers() {
        System.out.println("🔄 Checking deleted users in Keycloak...");

        List<User> users = userRepository.findAll();

        for (User user : users) {
            boolean exists = existsInKeycloak(user.getKeycloakId());

            if (!exists) {
                userRepository.delete(user);
                System.out.println("🗑 Deleted from DB: " + user.getKeycloakId());
            }
        }
    }
}