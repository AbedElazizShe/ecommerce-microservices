package com.ecommerce.user.service.impl;

import com.ecommerce.user.dto.UserRequest;
import com.ecommerce.user.service.KeyCloakAdminService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class KeyCloakAdminServiceImpl implements KeyCloakAdminService {

    @Value("${keycloak.admin.username}")
    private String adminUsername;

    @Value("${keycloak.admin.password}")
    private String adminPassword;

    @Value("${keycloak.admin.realm}")
    private String realm;

    @Value("${keycloak.admin.client-id}")
    private String clientId;

    @Value("${keycloak.admin.client-uuid}")
    private String clientUuid;

    private final WebClient webClient;

    @Override
    public String getAdminAccessToken() {
        MultiValueMap<@NonNull String, String> params = new LinkedMultiValueMap<>();
        params.add("client_id", clientId);
        params.add("grant_type", "password");
        params.add("username", adminUsername);
        params.add("password", adminPassword);

        Map<String, Object> response = webClient
                .post()
                .uri("/realms/" + realm + "/protocol/openid-connect/token")
                .bodyValue(params)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
                })
                .block();

        return response != null ? (String) response.get("access_token") : null;
    }

    @Override
    public String createUser(String token, UserRequest userRequest) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("username", userRequest.getUsername());
        payload.put("email", userRequest.getEmail());
        payload.put("enabled", true);
        payload.put("firstName", userRequest.getFirstname());
        payload.put("lastName", userRequest.getLastname());

        Map<String, Object> credentials = new HashMap<>();
        credentials.put("type", "password");
        credentials.put("value", userRequest.getPassword());
        credentials.put("temporary", false);

        payload.put("credentials", List.of(credentials));
        ResponseEntity<Void> response = webClient
                .post()
                .uri("/admin/realms/" + realm + "/users")
                .header("Authorization", "Bearer " + getAdminAccessToken())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .retrieve()
                .toEntity(Void.class)
                .block();

        if (!response.getStatusCode().is2xxSuccessful() || response.getHeaders().getLocation() == null) {
            throw new RuntimeException("Failed: " + response.getBody());
        }

        String path = response.getHeaders().getLocation().getPath();
        return path.substring(path.lastIndexOf("/") + 1);
    }

    private Map<String, Object> getRealmRoleRepresentation(String token, String roleName) {
        Map<String, Object> response = webClient
                .get()
                .uri("/admin/realms/" + realm + "/clients/" + clientUuid + "/roles/" + roleName)
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
                })
                .block();

        return response;
    }

    public void assignRoleToUser(String token, String userId, String roleName) {

        Map<String, Object> payload = getRealmRoleRepresentation(token, roleName);

        ResponseEntity<Void> response = webClient
                .post()
                .uri("/admin/realms/" + realm + "/users/" + userId + "/role-mappings/clients/" + clientUuid)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(List.of(payload))
                .retrieve()
                .toEntity(Void.class)
                .block();

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Failed: " + response.getBody());
        }
    }
}
