package com.geoedge.ims.web.rest.errors;

import java.io.Serial;

/**
 * Email already used exception
 */
public class EmailAlreadyUsedException extends BadRequestAlertException {

    @Serial
    private static final long serialVersionUID = 1L;

    public EmailAlreadyUsedException() {
        super("Email is already in use!", "userManagement", "emailexists");
    }
}
