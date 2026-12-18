package com.sports.meet.backend.controller;

import com.sports.meet.backend.dto.ApiResponse;
import com.sports.meet.backend.dto.RegistrationDto;
import com.sports.meet.backend.entity.User;
import com.sports.meet.backend.entity.Event;
import com.sports.meet.backend.entity.EventType;
import com.sports.meet.backend.entity.SportsMeet;
import com.sports.meet.backend.entity.Registration;
import com.sports.meet.backend.entity.Result;
import com.sports.meet.backend.service.UserService;
import com.sports.meet.backend.service.EventService;
import com.sports.meet.backend.service.EventTypeService;
import com.sports.meet.backend.service.ResultService;
import com.sports.meet.backend.service.SportsMeetService;
import com.sports.meet.backend.service.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 管理员控制器
 * 提供系统管理功能，包括用户管理、运动会管理、赛事管理、报名管理、成绩管理等
 */
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:5175"})
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private EventService eventService;
    @Autowired
    private EventTypeService eventTypeService;

    @Autowired
    private ResultService resultService;

    @Autowired
    private SportsMeetService sportsMeetService;

    @Autowired
    private RegistrationService registrationService;

  

    /**
     * 获取系统统计数据
     * 包括用户数、赛事数、报名数、运动会数以及各项目报名统计
     */
    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userService.getAllUsers().size());
        stats.put("totalEvents", eventService.getAllEvents().size());
        stats.put("totalRegistrations", registrationService.getAllRegistrations().size());
        stats.put("totalMeets", sportsMeetService.getAllSportsMeets().size());

        // 各项目报名统计数据
        List<Map<String, Object>> eventStats = eventService.getAllEvents().stream()
            .map(event -> {
                Map<String, Object> eventStat = new HashMap<>();
                eventStat.put("eventName", event.getName());
                eventStat.put("registrationCount", registrationService.getRegistrationsByEventId(event.getId()).size());
                return eventStat;
            })
            .filter(eventStat -> (Integer) eventStat.get("registrationCount") > 0) // 只统计有报名记录的项目
            .sorted((a, b) -> Integer.compare((Integer) b.get("registrationCount"), (Integer) a.get("registrationCount"))) // 按报名人数降序排列
            .limit(6) // 最多统计6个项目
            .toList();
        stats.put("eventStats", eventStats);

        return ApiResponse.success(stats);
    }

    // 用户管理接口
    /**
     * 获取所有用户列表
     */
    @GetMapping("/users")
    public ApiResponse<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        // 不返回密码
        users.forEach(user -> user.setPassword(null));
        return ApiResponse.success(users);
    }

    /**
     * 创建用户
     */
    @PostMapping("/users")
    public ApiResponse<User> createUser(@RequestBody User user) {
        if (userService.existsByUsername(user.getUsername())) {
            return ApiResponse.error(400, "用户名已存在");
        }
        
        User createdUser = userService.createUser(user);
        createdUser.setPassword(null);
        return ApiResponse.success("用户创建成功", createdUser);
    }

    @PutMapping("/users/{id}")
    public ApiResponse<User> updateUser(@PathVariable Long id, @RequestBody User userDetails) {
        User updatedUser = userService.updateUser(id, userDetails);
        if (updatedUser != null) {
            updatedUser.setPassword(null);
            return ApiResponse.success("用户更新成功", updatedUser);
        } else {
            return ApiResponse.error(404, "用户不存在");
        }
    }

    @DeleteMapping("/users/{id}")
    public ApiResponse<String> deleteUser(@PathVariable Long id) {
        if (userService.deleteUser(id)) {
            return ApiResponse.success("用户删除成功");
        } else {
            return ApiResponse.error(404, "用户不存在");
        }
    }

    // 赛事类型管理
    @GetMapping("/event-types")
    public ApiResponse<List<EventType>> getAllEventTypes() {
        return ApiResponse.success(eventTypeService.getAllEventTypes());
    }

    @GetMapping("/event-types/active")
    public ApiResponse<List<EventType>> getAllActiveEventTypes() {
        return ApiResponse.success(eventTypeService.getAllActiveEventTypes());
    }

    @GetMapping("/event-types/search")
    public ApiResponse<List<EventType>> searchEventTypes(@RequestParam(required = false) String name) {
        List<EventType> eventTypes = eventTypeService.searchEventTypesByName(name);
        return ApiResponse.success(eventTypes);
    }

    @GetMapping("/event-types/{id}")
    public ApiResponse<EventType> getEventTypeById(@PathVariable Long id) {
        EventType eventType = eventTypeService.getEventTypeById(id).orElse(null);
        if (eventType != null) {
            return ApiResponse.success(eventType);
        } else {
            return ApiResponse.error(404, "赛事类型不存在");
        }
    }

    @PostMapping("/event-types")
    public ApiResponse<EventType> createEventType(@RequestBody EventType eventType) {
        try {
            EventType createdEventType = eventTypeService.createEventType(eventType);
            return ApiResponse.success("赛事类型创建成功", createdEventType);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    @PutMapping("/event-types/{id}")
    public ApiResponse<EventType> updateEventType(@PathVariable Long id, @RequestBody EventType eventTypeDetails) {
        try {
            EventType updatedEventType = eventTypeService.updateEventType(id, eventTypeDetails);
            if (updatedEventType != null) {
                return ApiResponse.success("赛事类型更新成功", updatedEventType);
            } else {
                return ApiResponse.error(404, "赛事类型不存在");
            }
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    @DeleteMapping("/event-types/{id}")
    public ApiResponse<String> deleteEventType(@PathVariable Long id) {
        if (eventTypeService.deleteEventType(id)) {
            return ApiResponse.success("赛事类型删除成功");
        } else {
            return ApiResponse.error(404, "赛事类型不存在");
        }
    }

    @PostMapping("/event-types/initialize")
    public ApiResponse<String> initializeDefaultEventTypes() {
        eventTypeService.initializeDefaultEventTypes();
        return ApiResponse.success("默认赛事类型初始化成功");
    }

    
    // 赛事管理
    @GetMapping("/events")
    public ApiResponse<List<Event>> getAllEvents() {
        return ApiResponse.success(eventService.getAllEvents());
    }

    @PostMapping("/events")
    public ApiResponse<Event> createEvent(@RequestBody Event event) {
        Event createdEvent = eventService.createEvent(event);
        return ApiResponse.success("赛事创建成功", createdEvent);
    }

    @PostMapping("/events/sports-meet/{sportsMeetId}")
    public ApiResponse<Event> createEventWithSportsMeet(@PathVariable Long sportsMeetId, @RequestBody Event event) {
        // 根据sportsMeetId查找SportsMeet实体
        Optional<SportsMeet> sportsMeetOpt = sportsMeetService.getSportsMeetById(sportsMeetId);
        if (sportsMeetOpt.isPresent()) {
            event.setSportsMeet(sportsMeetOpt.get());
            Event createdEvent = eventService.createEvent(event);
            return ApiResponse.success("赛事创建成功", createdEvent);
        } else {
            return ApiResponse.error(404, "运动会不存在");
        }
    }

    @PutMapping("/events/{id}")
    public ApiResponse<Event> updateEvent(@PathVariable Long id, @RequestBody Event eventDetails) {
        Event updatedEvent = eventService.updateEvent(id, eventDetails);
        if (updatedEvent != null) {
            return ApiResponse.success("赛事更新成功", updatedEvent);
        } else {
            return ApiResponse.error(404, "赛事不存在");
        }
    }

    @PutMapping("/events/{id}/sports-meet/{sportsMeetId}")
    public ApiResponse<Event> updateEventWithSportsMeet(@PathVariable Long id, @PathVariable Long sportsMeetId, @RequestBody Event eventDetails) {
        Optional<SportsMeet> sportsMeetOpt = sportsMeetService.getSportsMeetById(sportsMeetId);
        if (sportsMeetOpt.isPresent()) {
            eventDetails.setSportsMeet(sportsMeetOpt.get());
            Event updatedEvent = eventService.updateEvent(id, eventDetails);
            if (updatedEvent != null) {
                return ApiResponse.success("赛事更新成功", updatedEvent);
            } else {
                return ApiResponse.error(404, "赛事不存在");
            }
        } else {
            return ApiResponse.error(404, "运动会不存在");
        }
    }

    @DeleteMapping("/events/{id}")
    public ApiResponse<String> deleteEvent(@PathVariable Long id) {
        if (eventService.deleteEvent(id)) {
            return ApiResponse.success("赛事删除成功");
        } else {
            return ApiResponse.error(404, "赛事不存在");
        }
    }

    // 运动员管理（基于User表的athlete角色）
    @GetMapping("/athletes")
    public ApiResponse<List<User>> getAllAthletes() {
        List<User> athletes = userService.getAllAthletes();
        // 不返回密码
        athletes.forEach(user -> user.setPassword(null));
        return ApiResponse.success(athletes);
    }

    // 裁判员管理（基于User表的judge角色）
    @GetMapping("/judges")
    public ApiResponse<List<User>> getAllJudges() {
        List<User> judges = userService.getAllJudges();
        // 不返回密码
        judges.forEach(user -> user.setPassword(null));
        return ApiResponse.success(judges);
    }

    @PostMapping("/athletes")
    public ApiResponse<User> createAthlete(@RequestBody User athlete) {
        athlete.setRole("athlete");
        if (userService.existsByUsername(athlete.getUsername())) {
            return ApiResponse.error(400, "用户名已存在");
        }
        if (userService.existsByStudent(athlete.getStudent())) {
            return ApiResponse.error(400, "学号已存在");
        }

        User createdAthlete = userService.createUser(athlete);
        createdAthlete.setPassword(null);
        return ApiResponse.success("运动员创建成功", createdAthlete);
    }

    @PutMapping("/athletes/{id}")
    public ApiResponse<User> updateAthlete(@PathVariable Long id, @RequestBody User athleteDetails) {
        // 检查学号是否与其他运动员重复
        if (userService.existsByStudent(athleteDetails.getStudent())) {
            java.util.Optional<User> existingByStudentId = userService.getUserById(id);
            if (existingByStudentId.isPresent() && !existingByStudentId.get().getStudent().equals(athleteDetails.getStudent())) {
                return ApiResponse.error(400, "学号已存在");
            }
        }

        athleteDetails.setRole("athlete");
        User updatedAthlete = userService.updateUser(id, athleteDetails);
        if (updatedAthlete != null) {
            updatedAthlete.setPassword(null);
            return ApiResponse.success("运动员信息更新成功", updatedAthlete);
        } else {
            return ApiResponse.error(404, "运动员不存在");
        }
    }

    @DeleteMapping("/athletes/{id}")
    public ApiResponse<String> deleteAthlete(@PathVariable Long id) {
        if (userService.deleteUser(id)) {
            return ApiResponse.success("运动员删除成功");
        } else {
            return ApiResponse.error(404, "运动员不存在");
        }
    }

    // 运动会管理
    @GetMapping("/sports-meets")
    public ApiResponse<Page<SportsMeet>> getAllSportsMeets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<SportsMeet> sportsMeets = sportsMeetService.getAllSportsMeets(pageable);
        return ApiResponse.success(sportsMeets);
    }

    @GetMapping("/sports-meets/list")
    public ApiResponse<List<SportsMeet>> getAllSportsMeetsForSelect() {
        List<SportsMeet> sportsMeets = sportsMeetService.getAllSportsMeets();
        return ApiResponse.success(sportsMeets);
    }

    @GetMapping("/sports-meets/status/{status}")
    public ApiResponse<List<SportsMeet>> getSportsMeetsByStatus(@PathVariable String status) {
        List<SportsMeet> sportsMeets = sportsMeetService.getSportsMeetsByStatus(status);
        return ApiResponse.success(sportsMeets);
    }

    @GetMapping("/sports-meets/upcoming")
    public ApiResponse<List<SportsMeet>> getUpcomingSportsMeets() {
        List<SportsMeet> sportsMeets = sportsMeetService.getUpcomingSportsMeets();
        return ApiResponse.success(sportsMeets);
    }

    @GetMapping("/sports-meets/active")
    public ApiResponse<List<SportsMeet>> getActiveSportsMeets() {
        List<SportsMeet> sportsMeets = sportsMeetService.getActiveSportsMeets();
        return ApiResponse.success(sportsMeets);
    }

    @PostMapping("/sports-meets")
    public ApiResponse<SportsMeet> createSportsMeet(@RequestBody SportsMeet sportsMeet) {
        SportsMeet createdSportsMeet = sportsMeetService.createSportsMeet(sportsMeet);
        return ApiResponse.success("运动会创建成功", createdSportsMeet);
    }

    @GetMapping("/sports-meets/{id}")
    public ApiResponse<SportsMeet> getSportsMeetById(@PathVariable Long id) {
        SportsMeet sportsMeet = sportsMeetService.getSportsMeetById(id).orElse(null);
        if (sportsMeet != null) {
            return ApiResponse.success(sportsMeet);
        } else {
            return ApiResponse.error(404, "运动会不存在");
        }
    }

    @PutMapping("/sports-meets/{id}")
    public ApiResponse<SportsMeet> updateSportsMeet(@PathVariable Long id, @RequestBody SportsMeet sportsMeetDetails) {
        SportsMeet updatedSportsMeet = sportsMeetService.updateSportsMeet(id, sportsMeetDetails);
        if (updatedSportsMeet != null) {
            return ApiResponse.success("运动会更新成功", updatedSportsMeet);
        } else {
            return ApiResponse.error(404, "运动会不存在");
        }
    }

    @DeleteMapping("/sports-meets/{id}")
    public ApiResponse<String> deleteSportsMeet(@PathVariable Long id) {
        if (sportsMeetService.deleteSportsMeet(id)) {
            return ApiResponse.success("运动会删除成功");
        } else {
            return ApiResponse.error(404, "运动会不存在");
        }
    }

    // 报名管理接口
    @GetMapping("/registrations")
    public ApiResponse<Page<RegistrationDto>> getRegistrations(
            @RequestParam(required = false) Long sportsMeetId,
            @RequestParam(required = false) Long eventId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<RegistrationDto> registrations = registrationService.getRegistrationDtosWithFilters(sportsMeetId, eventId, status, page, size);
        return ApiResponse.success(registrations);
    }

    @PutMapping("/registrations/{id}/approve")
    public ApiResponse<Registration> approveRegistration(@PathVariable Long id) {
        Registration registration = registrationService.approveRegistration(id);
        if (registration != null) {
            return ApiResponse.success("报名已通过", registration);
        } else {
            return ApiResponse.error(404, "报名不存在");
        }
    }

    @PutMapping("/registrations/{id}/reject")
    public ApiResponse<Registration> rejectRegistration(@PathVariable Long id) {
        Registration registration = registrationService.rejectRegistration(id);
        if (registration != null) {
            return ApiResponse.success("报名已拒绝", registration);
        } else {
            return ApiResponse.error(404, "报名不存在");
        }
    }

    @DeleteMapping("/registrations/{id}")
    public ApiResponse<String> deleteRegistration(@PathVariable Long id) {
        if (registrationService.deleteRegistration(id)) {
            return ApiResponse.success("报名删除成功");
        } else {
            return ApiResponse.error(404, "报名不存在");
        }
    }

    // 成绩管理接口
    @GetMapping("/results")
    public ApiResponse<Page<Result>> getAllResults(
            @RequestParam(required = false) String eventName,
            @RequestParam(required = false) String athleteName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Result> results = resultService.searchResults(eventName, athleteName, pageable);
        return ApiResponse.success(results);
    }

    @PostMapping("/results")
    public ApiResponse<Result> createResult(@RequestBody Result result) {
        Result createdResult = resultService.createResult(result);
        return ApiResponse.success("成绩创建成功", createdResult);
    }

    @PutMapping("/results/{id}")
    public ApiResponse<Result> updateResult(@PathVariable Long id, @RequestBody Result resultDetails) {
        Result updatedResult = resultService.updateResult(id, resultDetails);
        if (updatedResult != null) {
            return ApiResponse.success("成绩更新成功", updatedResult);
        } else {
            return ApiResponse.error(404, "成绩不存在");
        }
    }

    @DeleteMapping("/results/{id}")
    public ApiResponse<String> deleteResult(@PathVariable Long id) {
        if (resultService.deleteResult(id)) {
            return ApiResponse.success("成绩删除成功");
        } else {
            return ApiResponse.error(404, "成绩不存在");
        }
    }

  }