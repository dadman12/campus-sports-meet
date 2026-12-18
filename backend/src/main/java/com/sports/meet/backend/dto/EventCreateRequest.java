package com.sports.meet.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class EventCreateRequest {
    private String name;
    private String type;
    @JsonProperty("genderLimit")
    private String genderLimit;
    @JsonProperty("maxParticipants")
    private Integer maxParticipants;
    private String rules;
    @JsonProperty("eventTime")
    private String eventTime;
    @JsonProperty("registrationEnd")
    private String registrationEnd;
    private String location;
    @JsonProperty("sportsMeetId")
    private Long sportsMeetId;
    @JsonProperty("judgeId")
    private Long judgeId;

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getGenderLimit() {
        return genderLimit;
    }

    public void setGenderLimit(String genderLimit) {
        this.genderLimit = genderLimit;
    }

    public Integer getMaxParticipants() {
        return maxParticipants;
    }

    public void setMaxParticipants(Integer maxParticipants) {
        this.maxParticipants = maxParticipants;
    }

    public String getRules() {
        return rules;
    }

    public void setRules(String rules) {
        this.rules = rules;
    }

    public String getEventTime() {
        return eventTime;
    }

    public void setEventTime(String eventTime) {
        this.eventTime = eventTime;
    }

    public String getRegistrationEnd() {
        return registrationEnd;
    }

    public void setRegistrationEnd(String registrationEnd) {
        this.registrationEnd = registrationEnd;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Long getSportsMeetId() {
        return sportsMeetId;
    }

    public void setSportsMeetId(Long sportsMeetId) {
        this.sportsMeetId = sportsMeetId;
    }

    public Long getJudgeId() {
        return judgeId;
    }

    public void setJudgeId(Long judgeId) {
        this.judgeId = judgeId;
    }
}