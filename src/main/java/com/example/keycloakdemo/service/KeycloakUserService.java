package com.example.keycloakdemo.service;

import com.example.keycloakdemo.dto.UserCreateResponse;
import com.example.keycloakdemo.dto.UserRequest;
import com.example.keycloakdemo.exception.KeycloakOperationException;
import com.example.keycloakdemo.exception.RoleNotFoundException;
import com.example.keycloakdemo.exception.UserAlreadyExistsException;
import com.example.keycloakdemo.exception.UserNotFoundException;
import jakarta.ws.rs.core.Response;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class KeycloakUserService {
    private final Keycloak keycloak;
    private final String realm;

    public KeycloakUserService(Keycloak keycloak,
                               @Value("${keycloak.realm}") String realm) {
        this.keycloak = keycloak;
        this.realm = realm;
    }

    private RealmResource realm() {
        return keycloak.realm(realm);
    }

    public UserCreateResponse createUser(UserRequest request){

        checkUserExists(request.getUsername());
        UserRepresentation user = buildUserRepresentation(request);

        String userId;
        try (Response response = realm().users().create(user)) {
            if (response.getStatus() != 201) {
                throw new KeycloakOperationException(
                        "Failed to create user. Status: " + response.getStatus());
            }
            userId = CreatedResponseUtil.getCreatedId(response);
        }

        assignRole(userId, request.getRole());

        return new UserCreateResponse(userId, "User created successfully");
    }

    private void checkUserExists(String username) {
        var users = realm().users().search(username, true);
        boolean exists = users.stream()
                .anyMatch(u -> username.equalsIgnoreCase(u.getUsername()));

        if (exists) {
            throw new UserAlreadyExistsException("User already exists: " + username);
        }
    }

    private UserRepresentation buildUserRepresentation(UserRequest request) {
        UserRepresentation user = new UserRepresentation();
        user.setUsername(request.getUsername());
        user.setEnabled(true);

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setTemporary(false);
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(request.getPassword());

        user.setCredentials(List.of(credential));
        return user;
    }

    private UserResource getUserResource(String userId) {
        UserResource userResource = realm().users().get(userId);
        if (userResource == null) {
            throw new UserNotFoundException("User not found: " + userId);
        }
        return userResource;
    }

    private void assignRole(String userId, String roleName){
        RoleRepresentation role;
        try {
            role = realm().roles().get(roleName).toRepresentation();
        } catch (Exception e) {
            throw new RoleNotFoundException("Role not found: " + roleName);
        }

        UserResource userResource = getUserResource(userId);
        userResource.roles().realmLevel().add(List.of(role));
    }
}
