package ai.axonios.identity.repository;

import ai.axonios.identity.domain.AppRole;
import ai.axonios.identity.domain.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByTenant_IdAndEmail(UUID tenantId, String email);

    Optional<User> findByTenant_IdAndOauthProviderAndOauthSubjectId(UUID tenantId, String provider, String subjectId);

    boolean existsByTenant_IdAndEmail(UUID tenantId, String email);

    Page<User> findByTenant_Id(UUID tenantId, Pageable pageable);

    Page<User> findByTenant_IdAndEmailContainingIgnoreCase(UUID tenantId, String search, Pageable pageable);

    Page<User> findByTenant_IdAndRole(UUID tenantId, AppRole role, Pageable pageable);

    Page<User> findByTenant_IdAndEmailContainingIgnoreCaseAndRole(UUID tenantId, String search, AppRole role, Pageable pageable);
}
