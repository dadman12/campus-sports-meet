package com.sports.meet.backend.dto;

public class EventAvailableInfoDto {
    private Long id;
    private String name;
    private String type;
    private String genderLimit;
    private Integer maxParticipants;
    private String rules;
    private Long currentRegistrations;
    private boolean availableForRegistration;

    public EventAvailableInfoDto() {}

    public EventAvailableInfoDto(Long id, String name, String type, String genderLimit,
                                Integer maxParticipants, String rules, Long currentRegistrations,
                                boolean availableForRegistration) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.genderLimit = genderLimit;
        this.maxParticipants = maxParticipants;
        this.rules = rules;
        this.currentRegistrations = currentRegistrations;
        this.availableForRegistration = availableForRegistration;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Long getCurrentRegistrations() {
        return currentRegistrations;
    }

    public void setCurrentRegistrations(Long currentRegistrations) {
        this.currentRegistrations = currentRegistrations;
    }

    public boolean isAvailableForRegistration() {
        return availableForRegistration;
    }

    public void setAvailableForRegistration(boolean availableForRegistration) {
        this.availableForRegistration = availableForRegistration;
    }
}