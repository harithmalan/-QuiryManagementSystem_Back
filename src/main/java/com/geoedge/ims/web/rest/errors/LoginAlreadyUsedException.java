package com.geoedge.ims.web.rest.errors;

import java.io.Serial;

/**
 * Login already used exception
 */
public class LoginAlreadyUsedException extends BadRequestAlertException {

    @Serial
    private static final long serialVersionUID = 1L;

    public LoginAlreadyUsedException() {
        super("Login already used!", "userManagement", "userexists");
    }
}
