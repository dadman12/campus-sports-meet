package com.sports.meet.backend.controller;

import com.sports.meet.backend.dto.ApiResponse;
import com.sports.meet.backend.dto.EventAvailableInfoDto;
import com.sports.meet.backend.dto.EventCreateRequest;
import com.sports.meet.backend.entity.Event;
import com.sports.meet.backend.service.EventService;
import com.sports.meet.backend.service.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 赛事控制器
 * 提供赛事查询功能，包括获取所有赛事、按ID查询、按运动会查询等
 */
@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class EventController {

    @Autowired
    private EventService eventService;

    @Autowired
    private RegistrationService registrationService;

    /**
     * 获取所有赛事列表
     */
    @GetMapping
    public ApiResponse<List<Event>> getAllEvents() {
        List<Event> events = eventService.getAllEvents();
        return ApiResponse.success(events);
    }

    /**
     * 根据ID获取赛事详情
     */
    @GetMapping("/{id}")
    public ApiResponse<Event> getEventById(@PathVariable Long id) {
        return eventService.getEventById(id)
                .map(event -> ApiResponse.success(event))
                .orElse(ApiResponse.error(404, "赛事不存在"));
    }

    /**
     * 根据运动会ID获取赛事列表
     */
    @GetMapping("/sports-meet/{meetId}")
    public ApiResponse<List<Event>> getEventsBySportsMeet(@PathVariable Long meetId) {
        List<Event> events = eventService.getEventsBySportsMeet(meetId);
        return ApiResponse.success(events);
    }

    /**
     * 创建新赛事
     */
    @PostMapping
    public ApiResponse<Event> createEvent(@RequestBody EventCreateRequest request) {
        Event createdEvent = eventService.createEventFromRequest(request);
        return ApiResponse.success("赛事创建成功", createdEvent);
    }

    @PutMapping("/{id}")
    public ApiResponse<Event> updateEvent(@PathVariable Long id, @RequestBody Event eventDetails) {
        Event updatedEvent = eventService.updateEvent(id, eventDetails);
        if (updatedEvent != null) {
            return ApiResponse.success("赛事更新成功", updatedEvent);
        } else {
            return ApiResponse.error(404, "赛事不存在");
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteEvent(@PathVariable Long id) {
        if (eventService.deleteEvent(id)) {
            return ApiResponse.success("赛事删除成功");
        } else {
            return ApiResponse.error(404, "赛事不存在");
        }
    }

    @GetMapping("/{eventId}/available-info")
    public ApiResponse<EventAvailableInfoDto> getEventAvailableInfo(@PathVariable Long eventId) {
        return eventService.getEventById(eventId)
                .map(event -> {
                    long currentRegistrations = registrationService.getApprovedCountByEvent(eventId);
                    EventAvailableInfoDto info = new EventAvailableInfoDto(
                        event.getId(),
                        event.getName(),
                        event.getType(),
                        event.getGenderLimit(),
                        event.getMaxParticipants(),
                        event.getRules(),
                        currentRegistrations,
                        currentRegistrations < event.getMaxParticipants()
                    );
                    return ApiResponse.success(info);
                })
                .orElse(ApiResponse.error(404, "赛事不存在"));
    }

    @GetMapping("/count")
    public ApiResponse<Long> getEventCount() {
        Long count = eventService.getEventCount();
        return ApiResponse.success(count);
    }
}