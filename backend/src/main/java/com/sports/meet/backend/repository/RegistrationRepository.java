package com.sports.meet.backend.repository;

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
import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    List<Registration> findByUser(User user);
    List<Registration> findByEvent(Event event);
          Optional<Registration> findByUserAndEvent(User user, Event event);
    List<Registration> findByStatus(String status);

    @Query("SELECT r FROM Registration r WHERE r.event.id = :eventId")
    List<Registration> findByEventId(@Param("eventId") Long eventId);

    @Query("SELECT r FROM Registration r WHERE r.user.id = :userId")
    List<Registration> findByUserId(@Param("userId") Long userId);

    @Query("SELECT r FROM Registration r WHERE r.user.id = :userId AND r.event.id = :eventId")
    Optional<Registration> findByUserIdAndEventId(@Param("userId") Long userId, @Param("eventId") Long eventId);

    @Query("SELECT COUNT(r) FROM Registration r WHERE r.event.id = :eventId AND r.status = 'approved'")
    Long countApprovedByEventId(@Param("eventId") Long eventId);

    @Query("SELECT r FROM Registration r WHERE r.event.sportsMeet.id = :meetId AND r.user.id = :userId")
    List<Registration> findByMeetIdAndUserId(@Param("meetId") Long meetId, @Param("userId") Long userId);

    
    @Query("SELECT r FROM Registration r WHERE r.event.id = :eventId AND r.user.id = :userId")
    List<Registration> findByEventIdAndUserId(@Param("eventId") Long eventId, @Param("userId") Long userId);

    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM Registration r WHERE r.event.id = :eventId AND r.user.id = :userId")
    boolean existsByEventIdAndUserId(@Param("eventId") Long eventId, @Param("userId") Long userId);

    // 管理员端分页查询方法 - 使用正确的实体关系导航路径
    @Query("SELECT r FROM Registration r WHERE r.event.sportsMeet.id = :sportsMeetId")
    Page<Registration> findBySportsMeetId(@Param("sportsMeetId") Long sportsMeetId, Pageable pageable);

    @Query("SELECT r FROM Registration r WHERE r.event.id = :eventId")
    Page<Registration> findByEventId(@Param("eventId") Long eventId, Pageable pageable);

    Page<Registration> findByStatus(String status, Pageable pageable);

    @Query("SELECT r FROM Registration r WHERE r.event.sportsMeet.id = :sportsMeetId AND r.event.id = :eventId")
    Page<Registration> findBySportsMeetIdAndEventId(@Param("sportsMeetId") Long sportsMeetId, @Param("eventId") Long eventId, Pageable pageable);

    @Query("SELECT r FROM Registration r WHERE r.event.sportsMeet.id = :sportsMeetId AND r.status = :status")
    Page<Registration> findBySportsMeetIdAndStatus(@Param("sportsMeetId") Long sportsMeetId, @Param("status") String status, Pageable pageable);

    @Query("SELECT r FROM Registration r WHERE r.event.id = :eventId AND r.status = :status")
    Page<Registration> findByEventIdAndStatus(@Param("eventId") Long eventId, @Param("status") String status, Pageable pageable);

    @Query("SELECT r FROM Registration r WHERE r.event.sportsMeet.id = :sportsMeetId AND r.event.id = :eventId AND r.status = :status")
    Page<Registration> findBySportsMeetIdAndEventIdAndStatus(@Param("sportsMeetId") Long sportsMeetId, @Param("eventId") Long eventId, @Param("status") String status, Pageable pageable);

    @Query("SELECT COUNT(DISTINCT r.user.id) FROM Registration r WHERE r.event.sportsMeet.id = :meetId AND r.status = 'approved'")
    Long countApprovedParticipantsByMeetId(@Param("meetId") Long meetId);

    @Query("SELECT DISTINCT r FROM Registration r LEFT JOIN FETCH r.event LEFT JOIN FETCH r.event.sportsMeet WHERE r.user = :user")
    List<Registration> findByUserWithDetails(@Param("user") User user);

    // 管理员查询报名详情，包含所有关联信息
    @Query("SELECT r FROM Registration r LEFT JOIN FETCH r.event LEFT JOIN FETCH r.event.sportsMeet LEFT JOIN FETCH r.user")
    List<Registration> findAllWithDetails();

    // 管理员分页查询报名详情，包含所有关联信息
    @Query("SELECT r FROM Registration r LEFT JOIN FETCH r.event LEFT JOIN FETCH r.event.sportsMeet LEFT JOIN FETCH r.user WHERE " +
           "(:sportsMeetId IS NULL OR r.event.sportsMeet.id = :sportsMeetId) AND " +
           "(:eventId IS NULL OR r.event.id = :eventId) AND " +
           "(:status IS NULL OR r.status = :status)")
    Page<Registration> findWithFilters(@Param("sportsMeetId") Long sportsMeetId,
                                       @Param("eventId") Long eventId,
                                       @Param("status") String status,
                                       Pageable pageable);
}