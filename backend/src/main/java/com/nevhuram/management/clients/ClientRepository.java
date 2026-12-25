package com.nevhuram.management.clients;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClientRepository extends JpaRepository<Client, UUID> {
    @Query("""
        select c from Client c
        where (:includeArchived = true or c.archivedAt is null)
          and (:query = '' or lower(c.name) like lower(concat('%', :query, '%'))
               or lower(c.phone) like lower(concat('%', :query, '%'))
               or lower(coalesce(c.email, '')) like lower(concat('%', :query, '%')))
        """)
    Page<Client> search(@Param("query") String query, @Param("includeArchived") boolean includeArchived, Pageable pageable);
}
