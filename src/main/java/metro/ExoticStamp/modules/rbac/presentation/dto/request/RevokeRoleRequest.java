package metro.ExoticStamp.modules.rbac.presentation.dto.request;

import metro.ExoticStamp.modules.rbac.domain.model.RoleName;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data @NoArgsConstructor @AllArgsConstructor
public class RevokeRoleRequest {

    @NotNull(message = "userId is required")
    private UUID userId;

    @NotNull(message = "roleName is required")
    private RoleName roleName;
}
