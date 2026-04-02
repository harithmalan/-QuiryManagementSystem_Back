package com.geoedge.ims.service;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Service
public class KeycloakUserService {

    private static final Logger LOG = LoggerFactory.getLogger(KeycloakUserService.class);

    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_SUPPORT_OFFICER = "ROLE_SUPPORT_OFFICER";
    public static final String ROLE_TECHNICAL_OFFICER = "ROLE_TECHNICAL_OFFICER";
    public static final String ROLE_DEVELOPER = "ROLE_DEVELOPER";
    public static final String ROLE_MANAGER = "ROLE_MANAGER";
    public static final String ROLE_USER = "ROLE_USER";

    @Value("${spring.security.oauth2.client.provider.oidc.issuer-uri}")
    private String keycloakIssuerUri;

    @Value("${keycloak.password-verification.client-id:web_app}")
    private String passwordVerificationClientId;

    @Value("${keycloak.password-verification.client-secret:}")
    private String passwordVerificationClientSecret;

    @Value("${keycloak.admin.realm:master}")
    private String adminRealm;

    @Value("${keycloak.admin.client-id:admin-cli}")
    private String adminClientId;

    @Value("${keycloak.admin.client-secret:}")
    private String adminClientSecret;

    @Value("${keycloak.admin.username:admin}")
    private String adminUsername;

    @Value("${keycloak.admin.password:admin}")
    private String adminPassword;

    private final RestTemplate restTemplate;

    public KeycloakUserService(RestTemplateBuilder restTemplateBuilder) {
        this.restTemplate = restTemplateBuilder.build();
    }

    private Keycloak getKeycloakInstance() {
        KeycloakBuilder builder = KeycloakBuilder.builder().serverUrl(getKeycloakServerUrl()).realm(adminRealm).clientId(adminClientId);

        if (StringUtils.hasText(adminClientSecret)) {
            return builder.clientSecret(adminClientSecret).grantType(OAuth2Constants.CLIENT_CREDENTIALS).build();
        }

        if (StringUtils.hasText(adminUsername) && StringUtils.hasText(adminPassword)) {
            return builder.username(adminUsername).password(adminPassword).grantType(OAuth2Constants.PASSWORD).build();
        }

        throw new IllegalStateException("Keycloak admin credentials not configured. Set keycloak.admin.* in application.yml");
    }

    public String createUser(String username, String email, String firstName, String lastName, String password, String roleName) {
        LOG.info("Creating Keycloak user: {} with role: {}", username, roleName);

        try (Keycloak keycloak = getKeycloakInstance()) {
            RealmResource realmResource = keycloak.realm(getTargetRealm());
            UsersResource usersResource = realmResource.users();

            UserRepresentation user = new UserRepresentation();
            user.setUsername(username);
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEnabled(true);
            user.setEmailVerified(true);

            CredentialRepresentation credential = new CredentialRepresentation();
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(password);
            credential.setTemporary(false);
            user.setCredentials(Collections.singletonList(credential));

            String userId;
            try (Response response = usersResource.create(user)) {
                int status = response.getStatus();
                if (status == 409) {
                    throw new UserAlreadyExistsException("User with email " + email + " already exists in Keycloak");
                }
                if (status != 201) {
                    String body;
                    try {
                        body = response.readEntity(String.class);
                    } catch (Exception e) {
                        body = "<unavailable>";
                    }
                    throw new IllegalStateException("Keycloak user creation failed. status=" + status + ", body=" + body);
                }

                String location = response.getHeaderString("Location");
                if (!StringUtils.hasText(location)) {
                    throw new IllegalStateException("Keycloak user created but Location header missing");
                }
                userId = location.substring(location.lastIndexOf('/') + 1);
            }

            assignRealmRole(realmResource, userId, ROLE_USER);
            if (StringUtils.hasText(roleName) && !ROLE_USER.equals(roleName)) {
                assignRealmRole(realmResource, userId, roleName);
            }

            LOG.info("Keycloak user {} created with id {} and role {}", username, userId, roleName);
            return userId;
        } catch (UserAlreadyExistsException e) {
            throw e;
        } catch (Exception e) {
            LOG.error("Error creating Keycloak user {}", username, e);
            throw new RuntimeException("Failed to create Keycloak user: " + username, e);
        }
    }

    public void setUserActive(String keycloakId, boolean active) {
        LOG.info("Setting Keycloak user {} active={}", keycloakId, active);
        try (Keycloak keycloak = getKeycloakInstance()) {
            RealmResource realmResource = keycloak.realm(getTargetRealm());
            UserResource userResource = realmResource.users().get(keycloakId);
            UserRepresentation user = userResource.toRepresentation();
            user.setEnabled(active);
            userResource.update(user);
            LOG.info("Keycloak user {} set to enabled={}", keycloakId, active);
        } catch (NotFoundException e) {
            throw new KeycloakUserNotFoundException("Keycloak user not found");
        } catch (Exception e) {
            LOG.error("Failed to set active={} for Keycloak user {}", active, keycloakId, e);
            throw new RuntimeException("Failed to update Keycloak user active status: " + keycloakId, e);
        }
    }

    public void updateUserRole(String keycloakId, String newRole) {
        LOG.info("Updating role for Keycloak user {} to {}", keycloakId, newRole);
        try (Keycloak keycloak = getKeycloakInstance()) {
            RealmResource realmResource = keycloak.realm(getTargetRealm());
            List<String> staffRoles = List.of(ROLE_SUPPORT_OFFICER, ROLE_TECHNICAL_OFFICER, ROLE_DEVELOPER, ROLE_MANAGER, ROLE_ADMIN);
            removeRoles(realmResource, keycloakId, staffRoles);

            if (StringUtils.hasText(newRole) && !ROLE_USER.equals(newRole)) {
                assignRealmRole(realmResource, keycloakId, newRole);
            }

            LOG.info("Role updated to {} for Keycloak user {}", newRole, keycloakId);
        } catch (Exception e) {
            LOG.error("Failed to update role for Keycloak user {}", keycloakId, e);
            throw new RuntimeException("Failed to update role in Keycloak for user: " + keycloakId, e);
        }
    }

    public void changePassword(String keycloakId, String login, String currentPassword, String newPassword) {
        LOG.info("Changing password for Keycloak user {}", login);
        try (Keycloak keycloak = getKeycloakInstance()) {
            verifyCurrentPassword(login, currentPassword);
            RealmResource realmResource = keycloak.realm(getTargetRealm());
            resetPassword(realmResource.users().get(keycloakId), newPassword);
            LOG.info("Password changed successfully for Keycloak user {}", login);
        } catch (InvalidCurrentPasswordException e) {
            throw e;
        } catch (Exception e) {
            LOG.error("Failed to change password for Keycloak user {}", login, e);
            throw new RuntimeException("Failed to change password in Keycloak for user: " + login, e);
        }
    }

    public void adminResetPassword(String keycloakId, String newPassword) {
        LOG.info("Admin resetting password for Keycloak user {}", keycloakId);
        try (Keycloak keycloak = getKeycloakInstance()) {
            RealmResource realmResource = keycloak.realm(getTargetRealm());
            resetPassword(realmResource.users().get(keycloakId), newPassword);
            LOG.info("Admin password reset complete for Keycloak user {}", keycloakId);
        } catch (Exception e) {
            LOG.error("Admin failed to reset password for Keycloak user {}", keycloakId, e);
            throw new RuntimeException("Admin failed to reset Keycloak password for user: " + keycloakId, e);
        }
    }

    public void deleteUser(String keycloakId) {
        LOG.info("Deleting Keycloak user {}", keycloakId);
        try (Keycloak keycloak = getKeycloakInstance()) {
            RealmResource realmResource = keycloak.realm(getTargetRealm());
            realmResource.users().get(keycloakId).remove();
            LOG.info("Keycloak user {} deleted", keycloakId);
        } catch (NotFoundException e) {
            throw new KeycloakUserNotFoundException("Keycloak user not found");
        } catch (Exception e) {
            LOG.error("Failed to delete Keycloak user {}", keycloakId, e);
            throw new RuntimeException("Failed to delete Keycloak user: " + keycloakId, e);
        }
    }

    private void verifyCurrentPassword(String login, String currentPassword) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add(OAuth2Constants.GRANT_TYPE, OAuth2Constants.PASSWORD);
        form.add(OAuth2Constants.CLIENT_ID, passwordVerificationClientId);
        form.add(OAuth2Constants.USERNAME, login);
        form.add(OAuth2Constants.PASSWORD, currentPassword);
        form.add(OAuth2Constants.SCOPE, "openid");
        if (StringUtils.hasText(passwordVerificationClientSecret)) {
            form.add(OAuth2Constants.CLIENT_SECRET, passwordVerificationClientSecret);
        }

        try {
            restTemplate.postForEntity(getTokenEndpoint(), new HttpEntity<>(form, headers), Map.class);
        } catch (HttpClientErrorException ex) {
            String body = ex.getResponseBodyAsString();
            if (body != null && body.contains("invalid_grant")) {
                throw new InvalidCurrentPasswordException("Current password is incorrect");
            }
            LOG.error("Keycloak password verification failed for {}. status={}, body={}", login, ex.getStatusCode(), body);
            throw new RuntimeException("Failed to verify current password with Keycloak", ex);
        }
    }

    private void resetPassword(UserResource userResource, String newPassword) {
        try {
            CredentialRepresentation credential = new CredentialRepresentation();
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(newPassword);
            credential.setTemporary(false);
            userResource.resetPassword(credential);
        } catch (NotFoundException ex) {
            throw new KeycloakUserNotFoundException("Keycloak user not found");
        }
    }

    private void assignRealmRole(RealmResource realmResource, String userId, String roleName) {
        try {
            RoleRepresentation role = realmResource.roles().get(roleName).toRepresentation();
            realmResource.users().get(userId).roles().realmLevel().add(List.of(role));
        } catch (Exception e) {
            LOG.warn("Role {} not found in Keycloak realm - skipping assignment", roleName);
        }
    }

    private void removeRoles(RealmResource realmResource, String userId, List<String> roleNames) {
        List<RoleRepresentation> rolesToRemove = roleNames
            .stream()
            .map(name -> {
                try {
                    return realmResource.roles().get(name).toRepresentation();
                } catch (Exception e) {
                    return null;
                }
            })
            .filter(Objects::nonNull)
            .toList();

        if (!rolesToRemove.isEmpty()) {
            realmResource.users().get(userId).roles().realmLevel().remove(rolesToRemove);
        }
    }

    private String getKeycloakServerUrl() {
        URI issuer = URI.create(keycloakIssuerUri);
        String path = issuer.getPath();
        int realmsIndex = path.indexOf("/realms/");
        String basePath = realmsIndex >= 0 ? path.substring(0, realmsIndex) : path;
        String serverUrl = issuer.getScheme() + "://" + issuer.getAuthority();
        return StringUtils.hasText(basePath) ? serverUrl + basePath : serverUrl;
    }

    private String getTargetRealm() {
        URI issuer = URI.create(keycloakIssuerUri);
        String path = issuer.getPath();
        String realmPrefix = "/realms/";
        int realmIndex = path.indexOf(realmPrefix);
        if (realmIndex < 0) {
            throw new IllegalStateException("Cannot resolve realm from issuer URI: " + keycloakIssuerUri);
        }
        return path.substring(realmIndex + realmPrefix.length());
    }

    private String getTokenEndpoint() {
        return keycloakIssuerUri + "/protocol/openid-connect/token";
    }

    public static class InvalidCurrentPasswordException extends RuntimeException {

        public InvalidCurrentPasswordException(String message) {
            super(message);
        }
    }

    public static class KeycloakUserNotFoundException extends RuntimeException {

        public KeycloakUserNotFoundException(String message) {
            super(message);
        }
    }

    public static class UserAlreadyExistsException extends RuntimeException {

        public UserAlreadyExistsException(String message) {
            super(message);
        }
    }
}
