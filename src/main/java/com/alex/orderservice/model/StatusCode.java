package com.alex.orderservice.model;

public enum StatusCode {
    Created(201),
    Accepted(202),
    NoContent(204),
    Forbidden(403),
    Unauthorized(401),
    NotFound(404),
    InternalServerError(500),
    Ok(200),
    BadRequest(400);

    private final int code;

    StatusCode(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
