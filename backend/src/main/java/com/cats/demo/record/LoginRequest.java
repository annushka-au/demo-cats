package com.cats.demo.record;

/** JSON body for POST /api/auth/login. */
public record LoginRequest(String username, String password) {
}
