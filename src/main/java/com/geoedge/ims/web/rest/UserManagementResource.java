package com.geoedge.ims.web.rest;

import com.geoedge.ims.service.KeycloakUserService;
import com.geoedge.ims.service.UserProfileService;
import com.geoedge.ims.service.dto.UserProfileDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/user-management")
public class UserManagementResource {

    private static final Logger LOG = LoggerFactory.getLogger(UserManagementResource.class);

    private final KeycloakUserService keycloakUserService;
    private final UserProfileService userProfileService;

    public UserManagementResource(KeycloakUserService keycloakUserService, UserProfileService userProfileService) {
        this.keycloakUserService = keycloakUserService;
        this.userProfileService = userProfileService;
    }

    @PostMapping("/create")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<UserProfileDTO> createStaffUser(@Valid @RequestBody CreateStaffUserRequest request) {
        String keycloakId = keycloakUserService.createUser(
            request.getEmail(),
            request.getEmail(),
            request.getFirstName(),
            request.getLastName(),
            request.getPassword(),
            request.getRole()
        );

        try {
            UserProfileDTO dto = new UserProfileDTO();
            dto.setKeycloakId(keycloakId);
            dto.setFirstName(request.getFirstName());
            dto.setLastName(request.getLastName());
            dto.setEmail(request.getEmail());
            dto.setDepartment(request.getDepartment());
            dto.setJobTitle(request.getJobTitle());
            dto.setPhone(request.getPhone());
            dto.setIsActive(true);

            UserProfileDTO saved = userProfileService.save(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (RuntimeException ex) {
            try {
                keycloakUserService.deleteUser(keycloakId);
            } catch (RuntimeException cleanupEx) {
                LOG.error("Failed to roll back Keycloak user {} after user profile save failure", keycloakId, cleanupEx);
            }
            throw ex;
        }
    }

    @PatchMapping("/{keycloakId}/activate")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Void> activateUser(@PathVariable String keycloakId) {
        keycloakUserService.setUserActive(keycloakId, true);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{keycloakId}/deactivate")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Void> deactivateUser(@PathVariable String keycloakId) {
        keycloakUserService.setUserActive(keycloakId, false);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{keycloakId}/role")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Void> updateUserRole(@PathVariable String keycloakId, @RequestBody Map<String, String> body) {
        String role = body.get("role");
        if (!StringUtils.hasText(role)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "role is required");
        }
        keycloakUserService.updateUserRole(keycloakId, role);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{keycloakId}/reset-password")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Void> adminResetPassword(@PathVariable String keycloakId, @RequestBody Map<String, String> body) {
        String password = body.get("password");
        if (!StringUtils.hasText(password)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "password is required");
        }
        keycloakUserService.adminResetPassword(keycloakId, password);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{keycloakId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable String keycloakId, @RequestParam Long profileId) {
        keycloakUserService.deleteUser(keycloakId);
        userProfileService.delete(profileId);
        return ResponseEntity.noContent().build();
    }

    public static class CreateStaffUserRequest {

        @NotBlank
        @Size(max = 50)
        private String firstName;

        @NotBlank
        @Size(max = 50)
        private String lastName;

        @NotBlank
        @Email
        @Size(max = 100)
        private String email;

        @NotBlank
        private String password;

        @NotBlank
        private String role;

        @Size(max = 100)
        private String department;

        @Size(max = 100)
        private String jobTitle;

        @Size(max = 20)
        private String phone;

        public String getFirstName() {
            return firstName;
        }

        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }

        public String getLastName() {
            return lastName;
        }

        public void setLastName(String lastName) {
            this.lastName = lastName;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getDepartment() {
            return department;
        }

        public void setDepartment(String department) {
            this.department = department;
        }

        public String getJobTitle() {
            return jobTitle;
        }

        public void setJobTitle(String jobTitle) {
            this.jobTitle = jobTitle;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }
    }
}
