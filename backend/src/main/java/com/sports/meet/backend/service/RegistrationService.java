package com.sports.meet.backend.service;

import com.sports.meet.backend.entity.Registration;
import com.sports.meet.backend.entity.User;
import com.sports.meet.backend.entity.Event;
import com.sports.meet.backend.dto.RegistrationDto;
import com.sports.meet.backend.repository.RegistrationRepository;
import com.sports.meet.backend.repository.UserRepository;
import com.sports.meet.backend.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RegistrationService {

    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    public List<Registration> getAllRegistrations() {
        return registrationRepository.findAll();
    }

    public List<Registration> getRegistrationsByUserId(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        return userOpt.map(registrationRepository::findByUser).orElse(List.of());
    }

    public List<Registration> getRegistrationsByUserIdWithDetails(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            // 使用JOIN FETCH来加载关联的event和sportsMeet数据
            return registrationRepository.findByUserWithDetails(userOpt.get());
        }
        return List.of();
    }

    public List<Registration> getRegistrationsByEventId(Long eventId) {
        Optional<Event> eventOpt = eventRepository.findById(eventId);
        return eventOpt.map(registrationRepository::findByEvent).orElse(List.of());
    }

    public Registration createRegistration(Registration registration, Long userId, Long eventId) {
        Optional<User> userOpt = userRepository.findById(userId);
        Optional<Event> eventOpt = eventRepository.findById(eventId);

        if (userOpt.isPresent() && eventOpt.isPresent()) {
            registration.setUser(userOpt.get());
            registration.setEvent(eventOpt.get());
            return registrationRepository.save(registration);
        }
        return null;
    }

    public Registration createRegistration(Registration registration) {
        return registrationRepository.save(registration);
    }

    public Registration updateRegistration(Long id, Registration registrationDetails) {
        Optional<Registration> registrationOpt = registrationRepository.findById(id);
        if (registrationOpt.isPresent()) {
            Registration registration = registrationOpt.get();
            registration.setEvent(registrationDetails.getEvent());
            registration.setUser(registrationDetails.getUser());
                                  registration.setStatus(registrationDetails.getStatus());
            return registrationRepository.save(registration);
        }
        return null;
    }

    public boolean isUserRegistered(Long userId, Long eventId) {
        return registrationRepository.existsByEventIdAndUserId(eventId, userId);
    }

    public boolean deleteRegistration(Long id) {
        if (registrationRepository.existsById(id)) {
            registrationRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public Optional<Registration> getRegistrationById(Long id) {
        return registrationRepository.findById(id);
    }

    
    public List<Registration> getRegistrationsByStatus(String status) {
        return registrationRepository.findByStatus(status);
    }

    public Long getApprovedCountByEvent(Long eventId) {
        return registrationRepository.countApprovedByEventId(eventId);
    }

    public List<Registration> getRegistrationsByEventAndUser(Long eventId, Long userId) {
        return registrationRepository.findByEventIdAndUserId(eventId, userId);
    }

    public List<Registration>  getRegistrationsByMeetAndUser(Long meetId, Long userId) {
        return registrationRepository.findByMeetIdAndUserId(meetId, userId);
    }

    // 管理员端报名管理方法
    public Registration approveRegistration(Long id) {
        Optional<Registration> registrationOpt = registrationRepository.findById(id);
        if (registrationOpt.isPresent()) {
            Registration registration = registrationOpt.get();
            registration.setStatus("APPROVED");
            return registrationRepository.save(registration);
        }
        return null;
    }

    public Registration rejectRegistration(Long id) {
        Optional<Registration> registrationOpt = registrationRepository.findById(id);
        if (registrationOpt.isPresent()) {
            Registration registration = registrationOpt.get();
            registration.setStatus("REJECTED");
            return registrationRepository.save(registration);
        }
        return null;
    }

    public Page<Registration> getRegistrationsWithFilters(Long sportsMeetId, Long eventId, String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        if (sportsMeetId != null && eventId != null && status != null) {
            return registrationRepository.findBySportsMeetIdAndEventIdAndStatus(sportsMeetId, eventId, status, pageable);
        } else if (sportsMeetId != null && eventId != null) {
            return registrationRepository.findBySportsMeetIdAndEventId(sportsMeetId, eventId, pageable);
        } else if (sportsMeetId != null && status != null) {
            return registrationRepository.findBySportsMeetIdAndStatus(sportsMeetId, status, pageable);
        } else if (eventId != null && status != null) {
            return registrationRepository.findByEventIdAndStatus(eventId, status, pageable);
        } else if (sportsMeetId != null) {
            return registrationRepository.findBySportsMeetId(sportsMeetId, pageable);
        } else if (eventId != null) {
            return registrationRepository.findByEventId(eventId, pageable);
        } else if (status != null) {
            return registrationRepository.findByStatus(status, pageable);
        } else {
            return registrationRepository.findAll(pageable);
        }
    }

    // 转换Registration为RegistrationDto
    private RegistrationDto convertToDto(Registration registration) {
        RegistrationDto dto = new RegistrationDto();
        dto.setId(registration.getId());
        dto.setStatus(registration.getStatus());
        dto.setRegistrationTime(registration.getCreatedAt());

        if (registration.getUser() != null) {
            dto.setAthleteName(registration.getUser().getName());
            dto.setPhone(registration.getUser().getContact());
            dto.setAthleteId(registration.getUser().getId());
        }

        if (registration.getEvent() != null) {
            dto.setEventName(registration.getEvent().getName());
            dto.setEventId(registration.getEvent().getId());

            if (registration.getEvent().getSportsMeet() != null) {
                dto.setSportsMeetName(registration.getEvent().getSportsMeet().getName());
                dto.setSportsMeetId(registration.getEvent().getSportsMeet().getId());
            }
        }

        return dto;
    }

    // 管理员端获取报名列表（带DTO转换）
    public Page<RegistrationDto> getRegistrationDtosWithFilters(Long sportsMeetId, Long eventId, String status, int page, int size) {
        Page<Registration> registrationPage = getRegistrationsWithFilters(sportsMeetId, eventId, status, page, size);
        return registrationPage.map(this::convertToDto);
    }

    // 根据ID获取报名详情DTO
    public Optional<RegistrationDto> getRegistrationDtoById(Long id) {
        return getRegistrationById(id).map(this::convertToDto);
    }
}