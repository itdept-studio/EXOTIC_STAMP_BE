package metro.ExoticStamp.modules.rbac.presentation;

import metro.ExoticStamp.common.response.ApiResponse;
import metro.ExoticStamp.modules.rbac.application.RoleCommandService;
import metro.ExoticStamp.modules.rbac.application.RoleQueryService;
import metro.ExoticStamp.modules.rbac.application.command.AssignRoleCommand;
import metro.ExoticStamp.modules.rbac.application.command.RevokeRoleCommand;
import metro.ExoticStamp.modules.rbac.application.mapper.RoleAppMapper;
import metro.ExoticStamp.modules.rbac.presentation.dto.request.AssignRoleRequest;
import metro.ExoticStamp.modules.rbac.presentation.dto.request.RevokeRoleRequest;
import metro.ExoticStamp.modules.rbac.presentation.dto.response.PermissionResponse;
import metro.ExoticStamp.modules.rbac.presentation.dto.response.RoleResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleCommandService commandService;
    private final RoleQueryService queryService;

    // GET /api/v1/roles — list all roles
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getAllRoles() {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getAllRoles()));
    }

    // GET /api/v1/roles/{userId}/roles — get roles of a user
    @GetMapping("/{userId}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getUserRoles(
            @PathVariable UUID userId) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getRolesByUserId(userId)));
    }

    // POST /api/v1/roles/assign — assign role to user
    @PostMapping("/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> assignRole(
            @Valid @RequestBody AssignRoleRequest req) {
        AssignRoleCommand cmd = RoleAppMapper.toAssignCommand(req);
        commandService.assignRole(cmd);
        return ResponseEntity.ok(ApiResponse.ok("Role assigned successfully", null));
    }

    // POST /api/v1/roles/revoke — revoke role from user
    @PostMapping("/revoke")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> revokeRole(
            @Valid @RequestBody RevokeRoleRequest req) {
        RevokeRoleCommand cmd = RoleAppMapper.toRevokeCommand(req);
        commandService.revokeRole(cmd);
        return ResponseEntity.ok(ApiResponse.ok("Role revoked successfully", null));
    }

    // GET /api/v1/roles/{roleId}/permissions
    @GetMapping("/{roleId}/permissions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<PermissionResponse>>> getPermissions(
            @PathVariable UUID roleId) {
        return ResponseEntity.ok(ApiResponse.ok(
                queryService.getPermissionsByRoleId(roleId)));
    }
}
