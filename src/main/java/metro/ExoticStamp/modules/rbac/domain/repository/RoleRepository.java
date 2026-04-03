package metro.ExoticStamp.modules.rbac.domain.repository;

import metro.ExoticStamp.modules.rbac.domain.model.Role;
import metro.ExoticStamp.modules.rbac.domain.model.RoleName;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Domain interface — không import Spring/JPA
public interface RoleRepository {
    Optional<Role> findById(UUID id);
    Optional<Role> findByRoleName(RoleName roleName);
    List<Role> findAll();
    Role save(Role role);
}