package com.sports.meet.backend.controller;

import com.sports.meet.backend.dto.ApiResponse;
import com.sports.meet.backend.dto.SportsMeetWithStatsDto;
import com.sports.meet.backend.entity.SportsMeet;
import com.sports.meet.backend.service.SportsMeetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 运动会控制器
 * 提供运动会查询功能，包括获取所有运动会、按ID查询等
 */
@RestController
@RequestMapping("/api/sports-meets")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class SportsMeetController {

    @Autowired
    private SportsMeetService sportsMeetService;

    /**
     * 获取所有运动会列表（包含统计信息）
     */
    @GetMapping
    public ApiResponse<List<SportsMeetWithStatsDto>> getAllSportsMeets() {
        List<SportsMeetWithStatsDto> sportsMeets = sportsMeetService.getAllSportsMeetsWithStats();
        return ApiResponse.success(sportsMeets);
    }

    /**
     * 根据ID获取运动会详情
     */
    @GetMapping("/{id}")
    public ApiResponse<SportsMeet> getSportsMeetById(@PathVariable Long id) {
        SportsMeet sportsMeet = sportsMeetService.getSportsMeetById(id)
                .orElse(null);
        if (sportsMeet != null) {
            return ApiResponse.success(sportsMeet);
        } else {
            return ApiResponse.error(404, "运动会不存在");
        }
    }

    @PostMapping
    public ApiResponse<SportsMeet> createSportsMeet(@RequestBody SportsMeet sportsMeet) {
        SportsMeet createdSportsMeet = sportsMeetService.createSportsMeet(sportsMeet);
        return ApiResponse.success("运动会创建成功", createdSportsMeet);
    }

    @PutMapping("/{id}")
    public ApiResponse<SportsMeet> updateSportsMeet(@PathVariable Long id, @RequestBody SportsMeet sportsMeetDetails) {
        SportsMeet updatedSportsMeet = sportsMeetService.updateSportsMeet(id, sportsMeetDetails);
        if (updatedSportsMeet != null) {
            return ApiResponse.success("运动会更新成功", updatedSportsMeet);
        } else {
            return ApiResponse.error(404, "运动会不存在");
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteSportsMeet(@PathVariable Long id) {
        if (sportsMeetService.deleteSportsMeet(id)) {
            return ApiResponse.success("运动会删除成功");
        } else {
            return ApiResponse.error(404, "运动会不存在");
        }
    }

    @GetMapping("/status/{status}")
    public ApiResponse<List<SportsMeet>> getSportsMeetsByStatus(@PathVariable String status) {
        List<SportsMeet> sportsMeets = sportsMeetService.getSportsMeetsByStatus(status);
        return ApiResponse.success(sportsMeets);
    }

    @GetMapping("/upcoming")
    public ApiResponse<List<SportsMeet>> getUpcomingSportsMeets() {
        List<SportsMeet> sportsMeets = sportsMeetService.getUpcomingSportsMeets();
        return ApiResponse.success(sportsMeets);
    }

    @GetMapping("/active")
    public ApiResponse<List<SportsMeet>> getActiveSportsMeets() {
        List<SportsMeet> sportsMeets = sportsMeetService.getActiveSportsMeets();
        return ApiResponse.success(sportsMeets);
    }
}