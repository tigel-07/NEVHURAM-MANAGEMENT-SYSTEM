package com.nevhuram.management.projects;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProjectRepository extends JpaRepository<CompanyProject, UUID> {
    Optional<CompanyProject> findByProjectReference(String projectReference);
    @Query("""
        select p from CompanyProject p
        where (:includeArchived = true or p.archivedAt is null)
          and (:clientId is null or p.client.id = :clientId)
          and (:status is null or p.status = :status)
          and (:query = '' or lower(p.projectReference) like lower(concat('%', :query, '%'))
               or lower(p.name) like lower(concat('%', :query, '%'))
               or lower(p.siteLocation) like lower(concat('%', :query, '%')))
        """)
    Page<CompanyProject> search(@Param("query") String query, @Param("clientId") UUID clientId, @Param("status") ProjectStatus status,
                                @Param("includeArchived") boolean includeArchived, Pageable pageable);
}
