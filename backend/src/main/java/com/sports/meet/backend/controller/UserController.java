package com.sports.meet.backend.controller;
import static com.sports.meet.backend.config.AccessConfig.*;

import com.sports.meet.backend.dto.ApiResponse;
import com.sports.meet.backend.entity.Event;
import com.sports.meet.backend.entity.Registration;
import com.sports.meet.backend.entity.Result;
import com.sports.meet.backend.entity.SportsMeet;
import com.sports.meet.backend.entity.User;
import com.sports.meet.backend.service.EventService;
import com.sports.meet.backend.service.RegistrationService;
import com.sports.meet.backend.service.ResultService;
import com.sports.meet.backend.service.SportsMeetService;
import com.sports.meet.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 用户控制器
 * 提供用户功能接口，包括赛事查询、报名管理、成绩查询、个人信息管理等
 * 支持裁判员和运动员两种角色
 */
@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class UserController {

    @Autowired
    private EventService eventService;

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private ResultService resultService;

    @Autowired
    private UserService userService;

    @Autowired
    private SportsMeetService sportsMeetService;

    /**
     * 获取即将开始的赛事列表
     */
    @GetMapping("/events")
    public ApiResponse<List<Event>> getUpcomingEvents() {
        List<Event> events = eventService.getAllEvents();
        return ApiResponse.success(events);
    }

    /**
     * 获取运动会列表（供下拉选择使用）
     */
    @GetMapping("/sports-meets")
    public ApiResponse<List<SportsMeet>> getSportsMeetsForSelect() {
        try {
            List<SportsMeet> sportsMeets = sportsMeetService.getAllSportsMeets();
            return ApiResponse.success(sportsMeets);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error(500, "获取运动会列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取我的报名记录
     */
    @GetMapping("/registrations")
    public ApiResponse<List<Registration>> getMyRegistrations(@RequestParam Long userId) {
        List<Registration> registrations = registrationService.getRegistrationsByUserId(currentId());
        return ApiResponse.success(registrations);
    }

    /**
     * 报名参加赛事
     */
    @PostMapping("/registrations")
    public ApiResponse<Registration> registerEvent(@RequestBody Map<String, Object> request) {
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

            if (registrationService.isUserRegistered(userId, eventId)) {
                return ApiResponse.error(400, "您已经报名了该赛事");
            }

            Registration registration = new Registration();
            registration.setStatus("PENDING");

            // 创建报名记录
            Registration createdRegistration = registrationService.createRegistration(registration, userId, eventId);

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

    @DeleteMapping("/registrations/{id}")
    public ApiResponse<String> cancelRegistration(@PathVariable Long id) {
        if (!has("admin") && !registrationService.getRegistrationById(id)
                .map(r -> currentId().equals(r.getUser().getId()) && "PENDING".equalsIgnoreCase(r.getStatus()))
                .orElse(false)) return ApiResponse.error(403, "仅可取消本人的待审报名");
        try {
            registrationService.deleteRegistration(id);
            return ApiResponse.success("取消报名成功");
        } catch (Exception e) {
            return ApiResponse.error("取消报名失败");
        }
    }

    @GetMapping("/results")
    public ApiResponse<List<Result>> getResults(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long eventId) {
        if (has("athlete")) return ApiResponse.success(resultService.getResultsByUser(currentId()));
        List<Result> results;

        if (eventId != null) {
            // 按项目查询成绩
            results = resultService.getResultsByEvent(eventId);
        } else if (userId != null) {
            // 按用户查询成绩
            results = resultService.getResultsByUser(userId);
        } else {
            // 如果没有提供参数，返回空列表
            results = List.of();
        }

        return ApiResponse.success(results);
    }

    /**
     * 裁判员创建成绩记录
     */
    @PostMapping("/results")
    public ApiResponse<Result> createResult(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> registrationMap = (Map<String, Object>) request.get("registration");

            if (registrationMap == null) {
                return ApiResponse.error(400, "报名信息不能为空");
            }

            Long registrationId = Long.valueOf(registrationMap.get("id").toString());
            String scoreStr = (String) request.get("score");
            Integer rank = (Integer) request.get("rank");
            String remarks = (String) request.get("remarks");
            Long judgeId = currentId();
            if (scoreStr == null || scoreStr.trim().isEmpty()) {
                return ApiResponse.error(400, "成绩不能为空");
            }

            Result result = new Result();
            try {
                result.setScore(Integer.parseInt(scoreStr));
            } catch (NumberFormatException e) {
                // 如果成绩不是数字，可以存储为0或者在performance字段中
                result.setScore(0);
                result.setPerformance(scoreStr);
            }
            result.setRank(rank);
            result.setPerformance(remarks == null || remarks.isBlank() ? scoreStr : remarks);

            // 设置默认轮次
            if (!registrationService.getRegistrationById(registrationId)
                    .map(r -> "APPROVED".equalsIgnoreCase(r.getStatus())).orElse(false))
                return ApiResponse.error(400, "只有通过审核的报名可以录入成绩");
            result.setRound("final");

            // 设置裁判员信息
            if (judgeId != null) {
                Optional<User> judgeOpt = userService.getUserById(judgeId);
                if (judgeOpt.isPresent()) {
                    result.setJudge(judgeOpt.get());
                } else {
                    return ApiResponse.error(400, "裁判员信息不存在");
                }
            }

            Result savedResult = resultService.saveOrUpdateResult(result, registrationId);
            if (savedResult != null) {
                // 检查是新增还是更新
                Optional<Result> existingResult = resultService.findByRegistrationId(registrationId);
                boolean isUpdate = existingResult.isPresent() && existingResult.get().getId().equals(savedResult.getId());
                String message = isUpdate ? "成绩更新成功" : "成绩录入成功";
                return ApiResponse.success(message, savedResult);
            } else {
                return ApiResponse.error(500, "成绩保存失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error(500, "成绩录入失败：" + e.getMessage());
        }
    }

    /**
     * 裁判员更新成绩记录
     */
    @PutMapping("/results/{id}")
    public ApiResponse<Result> updateResult(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        try {
            String scoreStr = (String) request.get("score");
            Integer rank = (Integer) request.get("rank");
            String remarks = (String) request.get("remarks");

            Result result = new Result();
            try {
                result.setScore(Integer.parseInt(scoreStr));
            } catch (NumberFormatException e) {
                result.setScore(0);
            }
            result.setRank(rank);
            result.setPerformance(remarks == null || remarks.isBlank() ? scoreStr : remarks);

            Result updatedResult = resultService.updateResult(id, result);
            if (updatedResult != null) {
                return ApiResponse.success("成绩更新成功", updatedResult);
            } else {
                return ApiResponse.error(500, "成绩更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error(500, "成绩更新失败：" + e.getMessage());
        }
    }

    /**
     * 获取裁判员负责的项目列表
     */
    @GetMapping("/judge/events")
    public ApiResponse<List<Event>> getJudgeEvents(
            @RequestParam Long judgeId,
            @RequestParam(required = false) String eventName,
            @RequestParam(required = false) Long sportsMeetId) {
        try {
            User judge = userService.getUserById(currentId()).orElse(null);
            if (judge == null || !"judge".equals(judge.getRole())) {
                return ApiResponse.error(403, "只有裁判员可以查看负责项目");
            }

            // 获取所有项目作为裁判员负责的项目（实际项目中应该根据裁判员与项目的关联关系查询）
            List<Event> events = eventService.getAllEvents();

            // 根据查询条件过滤
            if (eventName != null && !eventName.trim().isEmpty()) {
                events = events.stream()
                    .filter(event -> event.getName().toLowerCase().contains(eventName.toLowerCase().trim()))
                    .collect(Collectors.toList());
            }

            if (sportsMeetId != null) {
                events = events.stream()
                    .filter(event -> event.getSportsMeet() != null && sportsMeetId.equals(event.getSportsMeet().getId()))
                    .collect(Collectors.toList());
            }

            return ApiResponse.success(events);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error(500, "获取项目列表失败：" + e.getMessage());
        }
    }

    /**
     * 裁判员获取报名列表
     */
    @GetMapping("/judge/registrations")
    public ApiResponse<List<Registration>> getJudgeRegistrations(
            @RequestParam(required = false) Long eventId,
            @RequestParam(required = false) String status) {
        try {
            List<Registration> registrations;

            if (eventId != null) {
                // 获取特定项目的报名列表
                registrations = registrationService.getRegistrationsByEventId(eventId);
            } else {
                // 获取所有报名列表
                registrations = registrationService.getAllRegistrations();
            }

            // 如果指定了状态，进行过滤
            if (status != null && !status.trim().isEmpty()) {
                registrations = registrations.stream()
                    .filter(reg -> status.equals(reg.getStatus()))
                    .collect(java.util.stream.Collectors.toList());
            }

            return ApiResponse.success(registrations);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error(500, "获取报名列表失败：" + e.getMessage());
        }
    }

    /**
     * 裁判员审核通过报名
     */
    @PutMapping("/judge/registrations/{id}/approve")
    public ApiResponse<Registration> judgeApproveRegistration(@PathVariable Long id) {
        try {
            Registration registration = registrationService.approveRegistration(id);
            if (registration != null) {
                return ApiResponse.success("报名已通过", registration);
            } else {
                return ApiResponse.error(404, "报名不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error(500, "审核失败：" + e.getMessage());
        }
    }

    /**
     * 裁判员审核拒绝报名
     */
    @PutMapping("/judge/registrations/{id}/reject")
    public ApiResponse<Registration> judgeRejectRegistration(@PathVariable Long id) {
        try {
            Registration registration = registrationService.rejectRegistration(id);
            if (registration != null) {
                return ApiResponse.success("报名已拒绝", registration);
            } else {
                return ApiResponse.error(404, "报名不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error(500, "审核失败：" + e.getMessage());
        }
    }

    /**
     * 裁判员批量审核通过报名
     */
    @PutMapping("/judge/registrations/batch-approve")
    public ApiResponse<String> judgeBatchApproveRegistrations(@RequestBody List<Long> ids) {
        try {
            int successCount = 0;
            int failCount = 0;

            for (Long id : ids) {
                try {
                    Registration registration = registrationService.approveRegistration(id);
                    if (registration != null) {
                        successCount++;
                    } else {
                        failCount++;
                    }
                } catch (Exception e) {
                    failCount++;
                }
            }

            if (failCount == 0) {
                return ApiResponse.success("批量审核通过成功，共处理 " + successCount + " 个报名");
            } else {
                return ApiResponse.error(500, "批量审核部分失败，成功：" + successCount + " 个，失败：" + failCount + " 个");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error(500, "批量审核失败：" + e.getMessage());
        }
    }

    /**
     * 裁判员批量审核拒绝报名
     */
    @PutMapping("/judge/registrations/batch-reject")
    public ApiResponse<String> judgeBatchRejectRegistrations(@RequestBody List<Long> ids) {
        try {
            int successCount = 0;
            int failCount = 0;

            for (Long id : ids) {
                try {
                    Registration registration = registrationService.rejectRegistration(id);
                    if (registration != null) {
                        successCount++;
                    } else {
                        failCount++;
                    }
                } catch (Exception e) {
                    failCount++;
                }
            }

            if (failCount == 0) {
                return ApiResponse.success("批量审核拒绝成功，共处理 " + successCount + " 个报名");
            } else {
                return ApiResponse.error(500, "批量审核部分失败，成功：" + successCount + " 个，失败：" + failCount + " 个");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error(500, "批量审核失败：" + e.getMessage());
        }
    }

    /**
     * 获取个人信息
     */
    @GetMapping("/profile")
    public ApiResponse<User> getProfile(@RequestParam Long userId) {
        try {
            Optional<User> userOpt = userService.getUserById(currentId());
            if (userOpt.isPresent()) {
                // 不返回密码信息
                User user = userOpt.get();
                user.setPassword(null);
                return ApiResponse.success(user);
            } else {
                return ApiResponse.error(404, "用户不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error(500, "获取个人信息失败：" + e.getMessage());
        }
    }

    /**
     * 更新个人信息
     */
    @PutMapping("/profile")
    public ApiResponse<User> updateProfile(@RequestBody User user) {
        try {
            Optional<User> existingUserOpt = userService.getUserById(currentId());
            if (existingUserOpt.isPresent()) {
                User existingUser = existingUserOpt.get();

                // 更新允许修改的字段 - 只更新非空字段
                if (user.getName() != null) {
                    existingUser.setName(user.getName());
                }
                if (user.getGender() != null) {
                    existingUser.setGender(user.getGender());
                }
                if (user.getCollege() != null) {
                    existingUser.setCollege(user.getCollege());
                }
                if (user.getContact() != null) {
                    existingUser.setContact(user.getContact());
                }
                if (user.getUsername() != null) {
                    existingUser.setUsername(user.getUsername());
                }
                if (user.getStudent() != null) {
                    existingUser.setStudent(user.getStudent());
                }

                User updatedUser = userService.saveProfile(existingUser);
                if (updatedUser != null) {
                    // 不返回密码信息
                    updatedUser.setPassword(null);
                    return ApiResponse.success("个人信息更新成功", updatedUser);
                } else {
                    return ApiResponse.error(500, "个人信息更新失败");
                }
            } else {
                return ApiResponse.error(404, "用户不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error(500, "个人信息更新失败：" + e.getMessage());
        }
    }

    /**
     * 修改密码
     */
    @PutMapping("/change-password")
    public ApiResponse<String> changePassword(@RequestBody Map<String, String> request) {
        try {
            Long userId = currentId();
            String oldPassword = request.get("oldPassword");
            String newPassword = request.get("newPassword");

            if (oldPassword == null || newPassword == null) {
                return ApiResponse.error(400, "原密码和新密码不能为空");
            }

            Optional<User> userOpt = userService.getUserById(currentId());
            if (userOpt.isPresent()) {
                User user = userOpt.get();

                // Verify current password before rotating credentials.
                if (!PASSWORDS.matches(oldPassword, user.getPassword())) {
                    return ApiResponse.error(400, "原密码错误");
                }

                // 更新密码
                user.setPassword(PASSWORDS.encode(newPassword));
                User updatedUser = userService.saveProfile(user);

                if (updatedUser != null) {
                    return ApiResponse.success("密码修改成功");
                } else {
                    return ApiResponse.error(500, "密码修改失败");
                }
            } else {
                return ApiResponse.error(404, "用户不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error(500, "密码修改失败：" + e.getMessage());
        }
    }
}