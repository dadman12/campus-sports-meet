package com.sports.meet.backend.service;

import com.sports.meet.backend.entity.Result;
import com.sports.meet.backend.entity.User;
import com.sports.meet.backend.entity.Registration;
import com.sports.meet.backend.repository.ResultRepository;
import com.sports.meet.backend.repository.UserRepository;
import com.sports.meet.backend.repository.RegistrationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ResultService {

    @Autowired
    private ResultRepository resultRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RegistrationRepository registrationRepository;

    public List<Result> getAllResults() {
        return resultRepository.findAll();
    }

    public Optional<Result> getResultById(Long id) {
        return resultRepository.findById(id);
    }

    public Result createResult(Result result) {
        return resultRepository.save(result);
    }

    public Result createResult(Result result, Long registrationId) {
        // 根据registrationId查找对应的Registration并设置到result中
        Optional<Registration> registrationOpt = registrationRepository.findById(registrationId);
        if (registrationOpt.isPresent()) {
            result.setRegistration(registrationOpt.get());
            return resultRepository.save(result);
        } else {
            throw new RuntimeException("报名记录不存在，ID: " + registrationId);
        }
    }

    public Result updateResult(Long id, Result resultDetails) {
        Optional<Result> resultOpt = resultRepository.findById(id);
        if (resultOpt.isPresent()) {
            Result result = resultOpt.get();
            result.setRank(resultDetails.getRank());
            result.setScore(resultDetails.getScore());
            result.setPerformance(resultDetails.getPerformance());
            return resultRepository.save(result);
        }
        return null;
    }

    public boolean deleteResult(Long id) {
        if (resultRepository.existsById(id)) {
            resultRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<Result> getResultsByUser(Long userId) {
        return resultRepository.findByUserId(userId);
    }

    public List<Result> getResultsByEvent(Long eventId) {
        return resultRepository.findByEventId(eventId);
    }

    public long getResultCount() {
        return resultRepository.count();
    }

    public Optional<Result> findByRegistrationId(Long registrationId) {
        return resultRepository.findAll().stream()
            .filter(r -> r.getRegistration().getId().equals(registrationId))
            .findFirst();
    }

    public Result saveOrUpdateResult(Result result, Long registrationId) {
        // 先查找是否已存在该报名记录的成绩
        Optional<Result> existingResult = findByRegistrationId(registrationId);

        if (existingResult.isPresent()) {
            // 更新现有记录
            Result existing = existingResult.get();
            existing.setScore(result.getScore());
            existing.setRank(result.getRank());
            existing.setPerformance(result.getPerformance());
            existing.setJudge(result.getJudge());
            existing.setRound(result.getRound());
            return resultRepository.save(existing);
        } else {
            // 创建新记录
            Optional<Registration> registrationOpt = registrationRepository.findById(registrationId);
            if (registrationOpt.isPresent()) {
                result.setRegistration(registrationOpt.get());
                return resultRepository.save(result);
            } else {
                throw new RuntimeException("报名记录不存在，ID: " + registrationId);
            }
        }
    }

    public List<Result> searchResults(String eventName, String athleteName) {
        // 如果两个查询参数都为空，返回所有结果
        if ((eventName == null || eventName.trim().isEmpty()) &&
            (athleteName == null || athleteName.trim().isEmpty())) {
            return getAllResults();
        }

        // 调用Repository的模糊查询方法
        String searchEventName = eventName != null && !eventName.trim().isEmpty() ? eventName.trim() : null;
        String searchAthleteName = athleteName != null && !athleteName.trim().isEmpty() ? athleteName.trim() : null;

        return resultRepository.searchResults(searchEventName, searchAthleteName);
    }

    public Page<Result> searchResults(String eventName, String athleteName, Pageable pageable) {
        // 调用Repository的分页模糊查询方法
        String searchEventName = eventName != null && !eventName.trim().isEmpty() ? eventName.trim() : null;
        String searchAthleteName = athleteName != null && !athleteName.trim().isEmpty() ? athleteName.trim() : null;

        return resultRepository.searchResults(searchEventName, searchAthleteName, pageable);
    }
}