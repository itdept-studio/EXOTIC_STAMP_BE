package metro.ExoticStamp.modules.user.infrastructure.persistence;

import metro.ExoticStamp.modules.user.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaUserRepository extends JpaRepository<User, UUID> {

    Optional<User>  findByEmail(String email);
    Optional<User>  findByUsername(String username);
    boolean         existsByEmail(String email);
    boolean         existsByUsername(String username);
    boolean         existsByPhoneNumber(String phoneNumber);

    // Spring Data auto generates SQL Query - no need @Query
    // Do not import out of infrastructure/persistence
}
