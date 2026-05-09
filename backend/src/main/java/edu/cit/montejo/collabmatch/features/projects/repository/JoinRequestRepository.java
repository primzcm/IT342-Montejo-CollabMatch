package edu.cit.montejo.collabmatch.features.projects.repository;

import edu.cit.montejo.collabmatch.features.projects.domain.JoinRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JoinRequestRepository extends JpaRepository<JoinRequest, Long> {
    boolean existsByProjectIdAndRequesterId(Long projectId, Long requesterId);
}
