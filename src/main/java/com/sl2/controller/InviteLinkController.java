package com.sl2.controller;

import com.sl2.dto.ApiResponse;
import com.sl2.model.entity.Batch;
import com.sl2.model.entity.InviteLink;
import com.sl2.security.UserPrincipal;
import com.sl2.service.InviteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/invites")
@RequiredArgsConstructor
public class InviteLinkController {
    
    private final InviteService inviteService;
    
    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generateInviteLink(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody Map<String, Object> request) {
        try {
            Long batchId = Long.parseLong(request.get("batchId").toString());
            Integer maxUses = request.get("maxUses") != null ? 
                Integer.parseInt(request.get("maxUses").toString()) : null;
            String expiresAt = request.get("expiresAt") != null ? 
                request.get("expiresAt").toString() : null;
            
            LocalDateTime expiresAtDateTime = null;
            if (expiresAt != null) {
                expiresAtDateTime = LocalDateTime.parse(expiresAt);
            }
            
            InviteLink inviteLink = inviteService.generateInviteLink(
                batchId, userPrincipal.getId(), maxUses, expiresAtDateTime);
            
            Map<String, Object> response = new HashMap<>();
            response.put("token", inviteLink.getToken());
            response.put("batchId", inviteLink.getBatchId());
            response.put("maxUses", inviteLink.getMaxUses());
            response.put("expiresAt", inviteLink.getExpiresAt());
            response.put("usesCount", inviteLink.getUsesCount());
            
            return ResponseEntity.ok(ApiResponse.success("Invite link generated", response));
        } catch (Exception e) {
            log.error("Failed to generate invite link:", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/validate")
    public ResponseEntity<ApiResponse<Batch>> validateInviteLink(@RequestParam String token) {
        try {
            Batch batch = inviteService.getBatchByInviteToken(token);
            return ResponseEntity.ok(ApiResponse.success("Valid invite link", batch));
        } catch (Exception e) {
            log.error("Failed to validate invite link:", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @DeleteMapping("/{inviteLinkId}")
    public ResponseEntity<ApiResponse<Void>> deactivateInviteLink(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long inviteLinkId) {
        try {
            inviteService.deactivateInviteLink(inviteLinkId, userPrincipal.getId());
            return ResponseEntity.ok(ApiResponse.success("Invite link deactivated", null));
        } catch (Exception e) {
            log.error("Failed to deactivate invite link:", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
