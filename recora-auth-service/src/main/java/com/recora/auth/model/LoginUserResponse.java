package com.recora.auth.model;

public record LoginUserResponse(String access_token,
                                String refresh_token,
                                String expiry_Time) {
}
