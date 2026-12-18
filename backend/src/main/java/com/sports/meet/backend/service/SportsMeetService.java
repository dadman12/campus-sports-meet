package com.sports.meet.backend.service;

import com.sports.meet.backend.dto.SportsMeetWithStatsDto;
import com.sports.meet.backend.entity.SportsMeet;
import com.sports.meet.backend.repository.EventRepository;
import com.sports.meet.backend.repository.RegistrationRepository;
import com.sports.meet.backend.repository.SportsMeetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SportsMeetService {

    @Autowired
    private SportsMeetRepository sportsMeetRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private RegistrationRepository registrationRepository;

    public List<SportsMeet> getAllSportsMeets() {
        return sportsMeetRepository.findAll();
    }

    public Page<SportsMeet> getAllSportsMeets(Pageable pageable) {
        return sportsMeetRepository.findAll(pageable);
    }

    public Optional<SportsMeet> getSportsMeetById(Long id) {
        return sportsMeetRepository.findById(id);
    }

    public SportsMeet createSportsMeet(SportsMeet sportsMeet) {
        return sportsMeetRepository.save(sportsMeet);
    }

    public SportsMeet updateSportsMeet(Long id, SportsMeet sportsMeetDetails) {
        Optional<SportsMeet> sportsMeetOpt = sportsMeetRepository.findById(id);
        if (sportsMeetOpt.isPresent()) {
            SportsMeet sportsMeet = sportsMeetOpt.get();
            sportsMeet.setName(sportsMeetDetails.getName());
            sportsMeet.setDescription(sportsMeetDetails.getDescription());
            sportsMeet.setStartTime(sportsMeetDetails.getStartTime());
            sportsMeet.setEndTime(sportsMeetDetails.getEndTime());
            sportsMeet.setStatus(sportsMeetDetails.getStatus());
            return sportsMeetRepository.save(sportsMeet);
        }
        return null;
    }

    public boolean deleteSportsMeet(Long id) {
        if (sportsMeetRepository.existsById(id)) {
            sportsMeetRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public long getSportsMeetCount() {
        return sportsMeetRepository.count();
    }

    public List<SportsMeet> getSportsMeetsByStatus(String status) {
        return sportsMeetRepository.findByStatus(status);
    }

    public List<SportsMeet> getUpcomingSportsMeets() {
        return sportsMeetRepository.findByStartTimeAfterOrderByStartTimeAsc(LocalDateTime.now());
    }

    public List<SportsMeet> getActiveSportsMeets() {
        return sportsMeetRepository.findByStatusIn(List.of("registering", "ongoing"));
    }

    public List<SportsMeetWithStatsDto> getAllSportsMeetsWithStats() {
        List<SportsMeet> sportsMeets = sportsMeetRepository.findAll();
        return sportsMeets.stream().map(this::convertToDtoWithStats).toList();
    }

    public SportsMeetWithStatsDto getSportsMeetWithStatsById(Long id) {
        Optional<SportsMeet> sportsMeetOpt = sportsMeetRepository.findById(id);
        return sportsMeetOpt.map(this::convertToDtoWithStats).orElse(null);
    }

    private SportsMeetWithStatsDto convertToDtoWithStats(SportsMeet sportsMeet) {
        SportsMeetWithStatsDto dto = new SportsMeetWithStatsDto();
        dto.setId(sportsMeet.getId());
        dto.setName(sportsMeet.getName());
        dto.setDescription(sportsMeet.getDescription());
        dto.setStartTime(sportsMeet.getStartTime());
        dto.setEndTime(sportsMeet.getEndTime());
        dto.setStatus(sportsMeet.getStatus());
        dto.setCreatedAt(sportsMeet.getCreatedAt());
        dto.setUpdatedAt(sportsMeet.getUpdatedAt());

        // 添加异常处理，确保即使数据库查询失败也能返回合理的默认值
        Long eventCount = 0L;
        try {
            eventCount = eventRepository.countByMeetId(sportsMeet.getId());
        } catch (Exception e) {
            // 记录异常但不中断流程
            e.printStackTrace();
        }

        Long participantCount = 0L;
        try {
            participantCount = registrationRepository.countApprovedParticipantsByMeetId(sportsMeet.getId());
        } catch (Exception e) {
            // 记录异常但不中断流程
            e.printStackTrace();
        }

        dto.setEventCount(eventCount != null ? eventCount.intValue() : 0);
        dto.setParticipantCount(participantCount != null ? participantCount.intValue() : 0);

        dto.setLocation("学校田径场");

        // 设置合理的报名时间：在运动会开始前2周开始报名，开始前1天结束报名
        if (sportsMeet.getStartTime() != null) {
            dto.setRegistrationStart(sportsMeet.getStartTime().minusWeeks(2));
            dto.setRegistrationEnd(sportsMeet.getStartTime().minusDays(1));
        } else {
            // 当startTime为null时，使用当前时间作为默认值
            LocalDateTime now = LocalDateTime.now();
            dto.setRegistrationStart(now);
            dto.setRegistrationEnd(now.plusDays(7));
        }

        dto.setOrganizer("体育学院");

        return dto;
    }
}

