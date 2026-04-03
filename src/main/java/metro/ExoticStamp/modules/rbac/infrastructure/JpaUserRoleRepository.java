package metro.ExoticStamp.modules.rbac.infrastructure;

import metro.ExoticStamp.modules.rbac.domain.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JpaUserRoleRepository
        extends JpaRepository<UserRole, Integer> {

    List<UserRole> findAllByUserId(UUID userId);
    boolean         existsByUserIdAndRoleId(UUID userId, Integer roleId);
    void             deleteByUserIdAndRoleId(UUID userId, Integer roleId);
}