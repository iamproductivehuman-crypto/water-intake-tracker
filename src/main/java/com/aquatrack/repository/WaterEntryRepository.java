package com.aquatrack.repository;

import com.aquatrack.model.WaterEntry;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WaterEntryRepository extends JpaRepository<WaterEntry, Long> {

    @Query("""
            select e from WaterEntry e
            where e.account.id = :accountId and e.consumedAt >= :from and e.consumedAt < :to
            order by e.consumedAt desc""")
    List<WaterEntry> findForAccount(@Param("accountId") Long accountId,
                                    @Param("from") LocalDateTime from,
                                    @Param("to") LocalDateTime to);

    @Query("""
            select e from WaterEntry e join fetch e.account
            where e.consumedAt >= :from and e.consumedAt < :to""")
    List<WaterEntry> findAllBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("select e from WaterEntry e where e.id = :id and e.account.id = :accountId")
    Optional<WaterEntry> findOwned(@Param("id") Long id, @Param("accountId") Long accountId);

    @Modifying
    @Query("delete from WaterEntry e where e.account.id = :accountId")
    void deleteAllForAccount(@Param("accountId") Long accountId);
}
