package com.sports.meet.backend.repository;

import com.sports.meet.backend.entity.SportsMeet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SportsMeetRepository extends JpaRepository<SportsMeet, Long> {
    List<SportsMeet> findByStatus(String status);

    @Query("SELECT sm FROM SportsMeet sm WHERE sm.startTime > :now ORDER BY sm.startTime ASC")
    List<SportsMeet> findByStartTimeAfterOrderByStartTimeAsc(@Param("now") LocalDateTime now);

    @Query("SELECT sm FROM SportsMeet sm WHERE sm.status IN :statuses")
    List<SportsMeet> findByStatusIn(@Param("statuses") List<String> statuses);

    @Query("SELECT sm FROM SportsMeet sm WHERE sm.startTime > :now")
    List<SportsMeet> findUpcoming(@Param("now") LocalDateTime now);

    @Query("SELECT sm FROM SportsMeet sm WHERE sm.startTime <= :now AND sm.endTime >= :now")
    List<SportsMeet> findOngoing(@Param("now") LocalDateTime now);

    @Query("SELECT sm FROM SportsMeet sm WHERE sm.endTime < :now")
    List<SportsMeet> findFinished(@Param("now") LocalDateTime now);

    boolean existsByName(String name);
}