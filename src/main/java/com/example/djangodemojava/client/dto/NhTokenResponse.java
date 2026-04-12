package com.example.djangodemojava.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record NhTokenResponse(
        @JsonProperty("access_token") String accessToken,
        @JsonProperty("token_type") String tokenType,
        @JsonProperty("expires_in") Long expiresIn,
        String scope
) {
}
