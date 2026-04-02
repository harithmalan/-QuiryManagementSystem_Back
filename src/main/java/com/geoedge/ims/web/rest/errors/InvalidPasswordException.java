package com.geoedge.ims.web.rest.errors;

import java.io.Serial;

/**
 * Invalid password exception
 */
public class InvalidPasswordException extends BadRequestAlertException {

    @Serial
    private static final long serialVersionUID = 1L;

    public InvalidPasswordException() {
        super("Incorrect password", "userManagement", "invalidpassword");
    }
}
