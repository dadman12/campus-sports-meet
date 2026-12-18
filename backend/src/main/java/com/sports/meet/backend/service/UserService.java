package com.sports.meet.backend.service;
import static com.sports.meet.backend.config.AccessConfig.*;

import com.sports.meet.backend.dto.LoginRequest;
import com.sports.meet.backend.dto.RegisterRequest;
import com.sports.meet.backend.entity.User;
import com.sports.meet.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User login(LoginRequest loginRequest) {
        Optional<User> userOpt = userRepository.findByUsername(loginRequest.getUsername());
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // Verify the salted PBKDF2 digest.
            if (user.getPassword() != null && PASSWORDS.matches(loginRequest.getPassword(), user.getPassword())) {
                return user;
            }
        }
        return null;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> getUsersByRole(String role) {
        return userRepository.findByRole(role);
    }

    public List<User> getAllAthletes() {
        return userRepository.findAllAthletes();
    }

    public List<User> getAllJudges() {
        return userRepository.findAllJudges();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> getUserByStudent(String student) {
        return userRepository.findByStudent(student);
    }

    public User saveProfile(User user) { return userRepository.save(user); }

    public User createUser(User user) {
        user.setId(null);
        user.setPassword(PASSWORDS.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public User updateUser(Long id, User userDetails) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setName(userDetails.getName());
            user.setGender(userDetails.getGender());
            user.setCollege(userDetails.getCollege());
            user.setContact(userDetails.getContact());
            user.setRole(userDetails.getRole());
            user.setStudent(userDetails.getStudent());
            if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
                if (user != userDetails) user.setPassword(PASSWORDS.encode(userDetails.getPassword()));
            }
            return userRepository.save(user);
        }
        return null;
    }

    public boolean deleteUser(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean existsByStudent(String student) {
        return userRepository.existsByStudent(student);
    }

    public long getUserCount() {
        return userRepository.count();
    }

    /**
     * 用户注册
     * @param registerRequest 注册请求信息
     * @return 注册成功的用户信息
     * @throws RuntimeException 当用户名或学号已存在时抛出异常
     */
    public User register(RegisterRequest registerRequest) {
        // 检查用户名是否已存在
        if (existsByUsername(registerRequest.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }

        // 创建新用户
        User newUser = new User();
        newUser.setUsername(registerRequest.getUsername());
        newUser.setName(registerRequest.getName());
        newUser.setPassword(PASSWORDS.encode(registerRequest.getPassword()));
        // 默认角色为运动员
        newUser.setRole("athlete");

        return userRepository.save(newUser);
    }
}