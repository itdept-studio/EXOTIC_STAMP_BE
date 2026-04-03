package metro.ExoticStamp.modules.rbac.domain.exception;

import metro.ExoticStamp.modules.rbac.domain.model.RoleName;

import java.util.UUID;

public class RoleNotFoundException extends RuntimeException {

    public RoleNotFoundException(RoleName roleName) {
        super("Role not found with: " + roleName.name());
    }

    public RoleNotFoundException(UUID identifier) {super("Role not found with id: " + identifier);}

}
