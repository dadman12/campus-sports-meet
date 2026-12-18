package com.sports.meet.backend.service;

import com.sports.meet.backend.dto.EventCreateRequest;
import com.sports.meet.backend.entity.Event;
import com.sports.meet.backend.entity.EventType;
import com.sports.meet.backend.entity.SportsMeet;
import com.sports.meet.backend.entity.User;
import com.sports.meet.backend.repository.EventRepository;
import com.sports.meet.backend.repository.SportsMeetRepository;
import com.sports.meet.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private EventTypeService eventTypeService;

    @Autowired
    private SportsMeetRepository sportsMeetRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public Optional<Event> getEventById(Long id) {
        return eventRepository.findById(id);
    }

    public Event createEvent(Event event) {
        return eventRepository.save(event);
    }

    public Event updateEvent(Long id, Event eventDetails) {
        Optional<Event> eventOpt = eventRepository.findById(id);
        if (eventOpt.isPresent()) {
            Event event = eventOpt.get();
            event.setName(eventDetails.getName());
            event.setEventType(eventDetails.getEventType());
            event.setGenderLimit(eventDetails.getGenderLimit());
            event.setMaxParticipants(eventDetails.getMaxParticipants());
            event.setRules(eventDetails.getRules());
            event.setEventTime(eventDetails.getEventTime());
            event.setRegistrationEnd(eventDetails.getRegistrationEnd());
            event.setLocation(eventDetails.getLocation());
            // 如果提供了新的运动会关联，则更新
            if (eventDetails.getSportsMeet() != null) {
                event.setSportsMeet(eventDetails.getSportsMeet());
            }
            // 如果提供了新的裁判员关联，则更新
            if (eventDetails.getJudge() != null) {
                event.setJudge(eventDetails.getJudge());
            }
            return eventRepository.save(event);
        }
        return null;
    }

    public boolean deleteEvent(Long id) {
        if (eventRepository.existsById(id)) {
            eventRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<Event> getEventsBySportsMeet(Long meetId) {
        return eventRepository.findByMeetId(meetId);
    }

    public long getEventCount() {
        return eventRepository.count();
    }

    public Event createEventFromRequest(EventCreateRequest request) {
        // 根据sportsMeetId查找运动会
        Optional<SportsMeet> sportsMeetOpt = sportsMeetRepository.findById(request.getSportsMeetId());
        if (sportsMeetOpt.isEmpty()) {
            throw new RuntimeException("运动会不存在");
        }

        // 创建赛事
        Event event = new Event();
        event.setSportsMeet(sportsMeetOpt.get());
        event.setName(request.getName());
        // 根据type字符串查找对应的EventType实体
        Optional<EventType> eventTypeOpt = eventTypeService.getEventTypeByName(request.getType());
        if (eventTypeOpt.isEmpty()) {
            // 尝试忽略大小写查找
            eventTypeOpt = eventTypeService.getEventTypeByNameIgnoreCase(request.getType());
            if (eventTypeOpt.isEmpty()) {
                List<EventType> allTypes = eventTypeService.getAllActiveEventTypes();
                throw new IllegalArgumentException("无效的赛事类型: " + request.getType() + "，可用的类型: " +
                    allTypes.stream().map(EventType::getName).reduce("", (a, b) -> a + (a.isEmpty() ? "" : ", ") + b));
            }
        }
        event.setEventType(eventTypeOpt.get());
        event.setType(eventTypeOpt.get().getName()); // 设置type字段的值
        event.setGenderLimit(request.getGenderLimit());
        event.setMaxParticipants(request.getMaxParticipants());
        event.setRules(request.getRules());
        event.setLocation(request.getLocation());

        // 处理时间字段
        if (request.getEventTime() != null && !request.getEventTime().isEmpty()) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                event.setEventTime(LocalDateTime.parse(request.getEventTime(), formatter));
            } catch (Exception e) {
                // 如果解析失败，设置为null
                event.setEventTime(null);
            }
        }

        if (request.getRegistrationEnd() != null && !request.getRegistrationEnd().isEmpty()) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                event.setRegistrationEnd(LocalDateTime.parse(request.getRegistrationEnd(), formatter));
            } catch (Exception e) {
                // 如果解析失败，设置为null
                event.setRegistrationEnd(null);
            }
        }

        // 设置裁判员（可选）
        if (request.getJudgeId() != null) {
            Optional<User> judgeOpt = userRepository.findById(request.getJudgeId());
            judgeOpt.ifPresent(event::setJudge);
        }

        return eventRepository.save(event);
    }
}

