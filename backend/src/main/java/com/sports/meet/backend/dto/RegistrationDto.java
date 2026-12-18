package com.sports.meet.backend.dto;

import java.time.LocalDateTime;

public class RegistrationDto {
    private Long id;
    private String athleteName;
    private String sportsMeetName;
    private String eventName;
    private LocalDateTime registrationTime;
    private String status;
    private String phone;
    private String remarks;
    private Long athleteId;
    private Long sportsMeetId;
    private Long eventId;

    public RegistrationDto() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAthleteName() {
        return athleteName;
    }

    public void setAthleteName(String athleteName) {
        this.athleteName = athleteName;
    }

    public String getSportsMeetName() {
        return sportsMeetName;
    }

    public void setSportsMeetName(String sportsMeetName) {
        this.sportsMeetName = sportsMeetName;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public LocalDateTime getRegistrationTime() {
        return registrationTime;
    }

    public void setRegistrationTime(LocalDateTime registrationTime) {
        this.registrationTime = registrationTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Long getAthleteId() {
        return athleteId;
    }

    public void setAthleteId(Long athleteId) {
        this.athleteId = athleteId;
    }

    public Long getSportsMeetId() {
        return sportsMeetId;
    }

    public void setSportsMeetId(Long sportsMeetId) {
        this.sportsMeetId = sportsMeetId;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }
}