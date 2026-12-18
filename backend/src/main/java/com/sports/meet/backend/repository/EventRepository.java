package com.sports.meet.backend.repository;

import com.sports.meet.backend.entity.Event;
import com.sports.meet.backend.entity.EventType;
import com.sports.meet.backend.entity.SportsMeet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findBySportsMeet(SportsMeet sportsMeet);
    List<Event> findByEventType(EventType eventType);
    List<Event> findByGenderLimit(String genderLimit);

    @Query("SELECT e FROM Event e WHERE e.sportsMeet.id = :meetId")
    List<Event> findByMeetId(@Param("meetId") Long meetId);

    @Query("SELECT e FROM Event e WHERE e.sportsMeet.id = :meetId AND e.eventType.id = :eventTypeId")
    List<Event> findByMeetIdAndEventTypeId(@Param("meetId") Long meetId, @Param("eventTypeId") Long eventTypeId);

    @Query("SELECT e FROM Event e WHERE e.sportsMeet.id = :meetId AND e.eventType.name = :eventTypeName")
    List<Event> findByMeetIdAndEventTypeName(@Param("meetId") Long meetId, @Param("eventTypeName") String eventTypeName);

    @Query("SELECT e FROM Event e WHERE e.sportsMeet.id = :meetId AND e.genderLimit = :genderLimit")
    List<Event> findByMeetIdAndGenderLimit(@Param("meetId") Long meetId, @Param("genderLimit") String genderLimit);

    @Query("SELECT COUNT(e) FROM Event e WHERE e.sportsMeet.id = :meetId")
    Long countByMeetId(@Param("meetId") Long meetId);
}