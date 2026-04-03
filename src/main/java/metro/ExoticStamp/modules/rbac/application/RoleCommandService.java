package metro.ExoticStamp.modules.rbac.application;

import metro.ExoticStamp.modules.rbac.application.command.AssignRoleCommand;
import metro.ExoticStamp.modules.rbac.application.command.RevokeRoleCommand;
import metro.ExoticStamp.modules.rbac.domain.exception.RoleAlreadyAssignedException;
import metro.ExoticStamp.modules.rbac.domain.exception.RoleNotFoundException;
import metro.ExoticStamp.modules.rbac.domain.model.Role;
import metro.ExoticStamp.modules.rbac.domain.model.UserRole;
import metro.ExoticStamp.modules.rbac.domain.repository.RoleRepository;
import metro.ExoticStamp.modules.rbac.domain.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RoleCommandService {

    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;

    @Transactional
    public void assignRole(AssignRoleCommand cmd) {
        // 1. Tìm role theo tên — throw nếu không tồn tại
        Role role = roleRepository.findByRoleName(cmd.getRoleName())
            .orElseThrow(() -> new RoleNotFoundException(cmd.getRoleName()));

        // 2. Kiểm tra user đã có role này chưa
        boolean alreadyAssigned = userRoleRepository
            .existsByUserIdAndRoleId(cmd.getUserId(), role.getId());
        if (alreadyAssigned)
            throw new RoleAlreadyAssignedException(
                cmd.getUserId(), cmd.getRoleName());

        // 3. Assign — lưu userId như foreign key, không import User entity
        UserRole userRole = UserRole.builder()
            .userId(cmd.getUserId())
            .role(role)
            .build();
        userRoleRepository.save(userRole);
    }

    @Transactional
    public void revokeRole(RevokeRoleCommand cmd) {
        Role role = roleRepository.findByRoleName(cmd.getRoleName())
            .orElseThrow(() -> new RoleNotFoundException(cmd.getRoleName()));

        userRoleRepository.deleteByUserIdAndRoleId(
            cmd.getUserId(), role.getId());
    }
}