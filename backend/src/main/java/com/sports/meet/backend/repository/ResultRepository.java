package com.sports.meet.backend.repository;

import com.sports.meet.backend.entity.Result;
import com.sports.meet.backend.entity.Registration;
import com.sports.meet.backend.entity.User;
import com.sports.meet.backend.entity.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResultRepository extends JpaRepository<Result, Long> {
    List<Result> findByRegistration(Registration registration);
    List<Result> findByJudge(User judge);
    List<Result> findByRound(String round);

    @Query("SELECT r FROM Result r WHERE r.registration.event.id = :eventId")
    List<Result> findByEventId(@Param("eventId") Long eventId);

    @Query("SELECT r FROM Result r WHERE r.registration.user.id = :userId")
    List<Result> findByUserId(@Param("userId") Long userId);

    @Query("SELECT r FROM Result r WHERE r.registration.event.id = :eventId ORDER BY r.rank ASC")
    List<Result> findByEventIdOrderByRank(@Param("eventId") Long eventId);

    @Query("SELECT r FROM Result r WHERE r.registration.event.id = :eventId AND r.round = :round ORDER BY r.rank ASC")
    List<Result> findByEventIdAndRoundOrderByRank(@Param("eventId") Long eventId, @Param("round") String round);

    @Query("SELECT r FROM Result r WHERE r.registration.user.id = :userId AND r.registration.event.sportsMeet.id = :meetId")
    List<Result> findByUserIdAndMeetId(@Param("userId") Long userId, @Param("meetId") Long meetId);

    @Query("SELECT r FROM Result r WHERE r.judge.id = :judgeId")
    List<Result> findByJudgeId(@Param("judgeId") Long judgeId);

    @Query("SELECT DISTINCT r FROM Result r " +
           "LEFT JOIN FETCH r.registration reg " +
           "LEFT JOIN FETCH reg.event " +
           "LEFT JOIN FETCH reg.user " +
           "LEFT JOIN FETCH r.judge " +
           "WHERE " +
           "(:eventName IS NULL OR LOWER(reg.event.name) LIKE LOWER(CONCAT('%', :eventName, '%'))) AND " +
           "(:athleteName IS NULL OR LOWER(reg.user.name) LIKE LOWER(CONCAT('%', :athleteName, '%')))")
    List<Result> searchResults(@Param("eventName") String eventName, @Param("athleteName") String athleteName);

    @Query("SELECT COUNT(DISTINCT r) FROM Result r " +
           "LEFT JOIN r.registration reg " +
           "LEFT JOIN reg.event " +
           "LEFT JOIN reg.user " +
           "WHERE " +
           "(:eventName IS NULL OR LOWER(reg.event.name) LIKE LOWER(CONCAT('%', :eventName, '%'))) AND " +
           "(:athleteName IS NULL OR LOWER(reg.user.name) LIKE LOWER(CONCAT('%', :athleteName, '%')))")
    long countSearchResults(@Param("eventName") String eventName, @Param("athleteName") String athleteName);

    // 分页查询方法
    default Page<Result> searchResults(String eventName, String athleteName, Pageable pageable) {
        long total = countSearchResults(eventName, athleteName);
        if (total == 0) {
            return Page.empty(pageable);
        }

        // 由于使用了JOIN FETCH，需要手动处理分页
        List<Result> results = searchResults(eventName, athleteName);

        // 手动分页
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), results.size());
        List<Result> pageContent = results.subList(start, end);

        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, total);
    }
}