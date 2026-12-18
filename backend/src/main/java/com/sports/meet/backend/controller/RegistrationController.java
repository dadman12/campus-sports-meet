package com.sports.meet.backend.controller;
import static com.sports.meet.backend.config.AccessConfig.*;

import com.sports.meet.backend.dto.ApiResponse;
import com.sports.meet.backend.entity.Registration;
import com.sports.meet.backend.entity.User;
import com.sports.meet.backend.entity.Event;
import com.sports.meet.backend.service.RegistrationService;
import com.sports.meet.backend.service.UserService;
import com.sports.meet.backend.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 报名控制器
 * 提供报名管理功能，包括报名查询、创建、取消等
 */
@RestController
@RequestMapping("/api/registrations")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class RegistrationController {

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private UserService userService;

    @Autowired
    private EventService eventService;

    /**
     * 获取所有报名记录
     */
    @GetMapping
    public ApiResponse<List<Registration>> getAllRegistrations() {
        List<Registration> registrations = registrationService.getAllRegistrations();
        return ApiResponse.success(registrations);
    }

    @GetMapping("/{id}")
    public ApiResponse<Registration> getRegistrationById(@PathVariable Long id) {
        Registration registration = registrationService.getRegistrationById(id).orElse(null);
        if (registration != null) {
            return ApiResponse.success(registration);
        } else {
            return ApiResponse.error(404, "报名记录不存在");
        }
    }

    /**
     * 创建报名记录
     */
    @PostMapping
    public ApiResponse<Registration> createRegistration(@RequestBody Map<String, Object> request) {
        try {
            // 处理前端发送的复杂数据结构
            @SuppressWarnings("unchecked")
            Map<String, Object> userMap = (Map<String, Object>) request.get("user");
            @SuppressWarnings("unchecked")
            Map<String, Object> eventMap = (Map<String, Object>) request.get("event");

            Long userId = has("admin") && userMap != null ? Long.valueOf(userMap.get("id").toString()) : currentId();
            Long eventId = eventMap != null ? Long.valueOf(eventMap.get("id").toString()) : null;

            if (userId == null || eventId == null) {
                return ApiResponse.error(400, "用户ID和赛事ID不能为空");
            }

            // 检查是否已经报名
            if (registrationService.isUserRegistered(userId, eventId)) {
                return ApiResponse.error(400, "您已经报名了该赛事");
            }

            // 验证用户和赛事是否存在
            Optional<User> userOpt = userService.getUserById(userId);
            Optional<Event> eventOpt = eventService.getEventById(eventId);

            if (userOpt.isEmpty() || eventOpt.isEmpty()) {
                return ApiResponse.error(404, "用户或赛事不存在");
            }

            // 创建报名记录
            Registration registration = new Registration();
            registration.setUser(userOpt.get());
            registration.setEvent(eventOpt.get());
            registration.setStatus("PENDING");

            Registration createdRegistration = registrationService.createRegistration(registration);

            if (createdRegistration != null) {
                return ApiResponse.success("报名成功", createdRegistration);
            } else {
                return ApiResponse.error(500, "报名失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error(500, "报名失败：" + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ApiResponse<Registration> updateRegistration(@PathVariable Long id, @RequestBody Registration registrationDetails) {
        Registration updatedRegistration = registrationService.updateRegistration(id, registrationDetails);
        if (updatedRegistration != null) {
            return ApiResponse.success("报名记录更新成功", updatedRegistration);
        } else {
            return ApiResponse.error(404, "报名记录不存在");
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteRegistration(@PathVariable Long id) {
        if (!has("admin") && !registrationService.getRegistrationById(id)
                .map(r -> currentId().equals(r.getUser().getId()) && "PENDING".equalsIgnoreCase(r.getStatus()))
                .orElse(false)) return ApiResponse.error(403, "仅可取消本人的待审报名");
        // 首先获取报名记录
        Optional<Registration> registrationOpt = registrationService.getRegistrationById(id);
        if (registrationOpt.isEmpty()) {
            return ApiResponse.error(404, "报名记录不存在");
        }

        Registration registration = registrationOpt.get();

  // 允许删除待审核和已拒绝的报名记录
        if (!"PENDING".equals(registration.getStatus()) && !"REJECTED".equals(registration.getStatus())) {
            return ApiResponse.error(400, "只能取消待审核或已拒绝的报名记录");
        }

        if (registrationService.deleteRegistration(id)) {
            return ApiResponse.success("报名记录删除成功");
        } else {
            return ApiResponse.error(500, "删除失败");
        }
    }

    @GetMapping("/event/{eventId}")
    public ApiResponse<List<Registration>> getRegistrationsByEvent(@PathVariable Long eventId) {
        List<Registration> registrations = registrationService.getRegistrationsByEventId(eventId);
        return ApiResponse.success(registrations);
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<List<Registration>> getRegistrationsByUser(@PathVariable Long userId) {
        List<Registration> registrations = registrationService.getRegistrationsByUserId(has("admin") ? userId : currentId());
        return ApiResponse.success(registrations);
    }

    
    @GetMapping("/status/{status}")
    public ApiResponse<List<Registration>> getRegistrationsByStatus(@PathVariable String status) {
        List<Registration> registrations = registrationService.getRegistrationsByStatus(status);
        return ApiResponse.success(registrations);
    }

    @GetMapping("/event/{eventId}/user/{userId}")
    public ApiResponse<List<Registration>> getRegistrationsByEventAndUser(@PathVariable Long eventId, @PathVariable Long userId) {
        List<Registration> registrations = registrationService.getRegistrationsByEventAndUser(eventId, userId);
        return ApiResponse.success(registrations);
    }

    @GetMapping("/event/{eventId}/count/approved")
    public ApiResponse<Long> getApprovedCountByEvent(@PathVariable Long eventId) {
        Long count = registrationService.getApprovedCountByEvent(eventId);
        return ApiResponse.success(count);
    }

    @GetMapping("/meet/{meetId}/user/{userId}")
    public ApiResponse<List<Registration>> getRegistrationsByMeetAndUser(@PathVariable Long meetId, @PathVariable Long userId) {
        List<Registration> registrations = registrationService.getRegistrationsByMeetAndUser(meetId, userId);
        return ApiResponse.success(registrations);
    }

    @GetMapping("/check/{userId}/{eventId}")
    public ApiResponse<Boolean> checkUserRegistered(@PathVariable Long userId, @PathVariable Long eventId) {
        boolean isRegistered = registrationService.isUserRegistered(has("admin") ? userId : currentId(), eventId);
        return ApiResponse.success(isRegistered);
    }

    @GetMapping("/user/{userId}/with-details")
    public ApiResponse<List<Registration>> getRegistrationsByUserWithDetails(@PathVariable Long userId) {
        List<Registration> registrations = registrationService.getRegistrationsByUserIdWithDetails(userId);
        return ApiResponse.success(registrations);
    }
}