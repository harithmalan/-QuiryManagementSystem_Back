package com.geoedge.ims.web.rest;

import com.geoedge.ims.domain.User;
import com.geoedge.ims.service.KeycloakUserService;
import com.geoedge.ims.service.UserService;
import com.geoedge.ims.web.rest.errors.EmailAlreadyUsedException;
import com.geoedge.ims.web.rest.errors.InvalidPasswordException;
import com.geoedge.ims.web.rest.errors.LoginAlreadyUsedException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serial;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for user registration.
 */
@RestController
@RequestMapping("/api")
public class RegisterResource {

    private static final Logger LOG = LoggerFactory.getLogger(RegisterResource.class);

    private final UserService userService;
    private final KeycloakUserService keycloakUserService;

    public RegisterResource(UserService userService, KeycloakUserService keycloakUserService) {
        this.userService = userService;
        this.keycloakUserService = keycloakUserService;
    }

    /**
     * {@code POST /register} : register a new user.
     *
     * @param registerUserDTO the user to register.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)}, or with status {@code 400 (Bad Request)} if the login or email is already in use.
     * @throws InvalidPasswordException {@code 400 (Bad Request)} if the password is incorrect.
     * @throws EmailAlreadyUsedException {@code 400 (Bad Request)} if the email is already used.
     * @throws LoginAlreadyUsedException {@code 400 (Bad Request)} if the login is already used.
     */
    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterUserDTO registerUserDTO) {
        LOG.debug("REST request to register user: {}", registerUserDTO.login);
        User user = userService.createUser(
            registerUserDTO.login,
            registerUserDTO.email,
            registerUserDTO.password,
            registerUserDTO.firstName,
            registerUserDTO.lastName,
            registerUserDTO.langKey
        );

        try {
            keycloakUserService.createUser(
                registerUserDTO.login,
                registerUserDTO.email,
                registerUserDTO.firstName != null ? registerUserDTO.firstName : registerUserDTO.login,
                registerUserDTO.lastName != null ? registerUserDTO.lastName : "",
                registerUserDTO.password,
                KeycloakUserService.ROLE_USER
            );
        } catch (Exception e) {
            LOG.error(
                "Keycloak sync failed for user {} - user saved in DB but not Keycloak. Error: {}",
                registerUserDTO.login,
                e.getMessage()
            );
        }

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    static class RegisterUserDTO {

        @NotBlank
        @Size(max = 50)
        public String login;

        @NotBlank
        @Email
        @Size(min = 5, max = 254)
        public String email;

        @NotBlank
        public String password;

        @Size(max = 50)
        public String firstName;

        @Size(max = 50)
        public String lastName;

        @Size(min = 2, max = 10)
        public String langKey;
    }
}
