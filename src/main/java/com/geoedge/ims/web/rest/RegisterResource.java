package com.geoedge.ims.web.rest;

import com.geoedge.ims.domain.User;
import com.geoedge.ims.service.UserService;
import com.geoedge.ims.web.rest.errors.EmailAlreadyUsedException;
import com.geoedge.ims.web.rest.errors.InvalidPasswordException;
import com.geoedge.ims.web.rest.errors.LoginAlreadyUsedException;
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

    public RegisterResource(UserService userService) {
        this.userService = userService;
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
    public ResponseEntity<Void> register(@RequestBody RegisterUserDTO registerUserDTO) {
        LOG.debug("REST request to register user: {}", registerUserDTO.login);
        userService.createUser(
            registerUserDTO.login,
            registerUserDTO.email,
            registerUserDTO.password,
            registerUserDTO.firstName,
            registerUserDTO.lastName,
            registerUserDTO.langKey
        );
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    static class RegisterUserDTO {

        public String login;
        public String email;
        public String password;
        public String firstName;
        public String lastName;
        public String langKey;
    }
}
