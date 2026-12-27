package com.staj.talepyonetimi.repository.postgres;

import com.staj.talepyonetimi.model.WorkRequest;
import com.staj.talepyonetimi.repository.RequestRepository;
import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;

public interface PostgresRequestRepository extends RequestRepository, Repository<WorkRequest, String> {
    @Query(value = "select nextval('request_number_seq')", nativeQuery = true)
    long nextSequence();

    default String nextNumber() {
        return String.format(java.util.Locale.ROOT, "R-%04d", nextSequence());
    }

    @Query(value = """
        select exists(select 1 from requests where lower(title) = lower(?1)
            and created_by_id = ?2 and status not in ('COMPLETED','REJECTED','CANCELLED'))
        """, nativeQuery = true)
    boolean existsActiveRequestByTitleAndCreatedBy(String title, String userId);
}
