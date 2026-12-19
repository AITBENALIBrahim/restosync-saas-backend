package com.example.RestoSync.dto;

import java.util.Set;

public record JwtResponse(
        String token,
        String username,
        Set<String> roles
) {
}
