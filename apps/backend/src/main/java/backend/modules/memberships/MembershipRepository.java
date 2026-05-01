package backend.modules.memberships;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MembershipRepository extends JpaRepository<Membership, Long> {

    Optional<Membership> findByUserIdAndOrganizationIdAndActiveTrue(Long userId, Long organizationId);

    List<Membership> findByUserIdAndActiveTrue(Long userId);

    List<Membership> findByOrganizationIdAndActiveTrue(Long organizationId);
    
    boolean existsByUserIdAndOrganizationId(Long userId, Long organizationId);
} 
