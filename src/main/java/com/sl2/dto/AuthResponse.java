package com.sl2.dto;

import com.sl2.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for authentication.
 * Contains JWT token, user info, and dashboard redirect URL.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    
    private String token;
    private Long userId;
    private String email;
    private String name;
    private Role role;
    private Long institutionId;
    private Long batchId;
    private String dashboardUrl;
    
    public static AuthResponse create(String token, com.sl2.model.entity.User user, String dashboardUrl) {
        return AuthResponse.builder()
            .token(token)
            .userId(user.getId())
            .email(user.getEmail())
            .name(user.getName())
            .role(user.getRole())
            .institutionId(user.getInstitutionId())
            .batchId(user.getBatchId())
            .dashboardUrl(dashboardUrl)
            .build();
    }
}
