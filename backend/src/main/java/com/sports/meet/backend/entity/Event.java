package com.sports.meet.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "events")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "meet_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private SportsMeet sportsMeet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "judge_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User judge;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_type_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private EventType eventType;

    @Column(nullable = false)
    @JsonProperty("name")
    private String name;

    @Column(name = "gender_limit", nullable = false)
    @JsonProperty("genderLimit")
    private String genderLimit;

    @Column(name = "max_participants", nullable = false)
    @JsonProperty("maxParticipants")
    private Integer maxParticipants;

    @Column(columnDefinition = "TEXT")
    @JsonProperty("rules")
    private String rules;

    @Column(name = "event_time")
    @JsonProperty("eventTime")
    private LocalDateTime eventTime;

    @Column(name = "registration_end")
    @JsonProperty("registrationEnd")
    private LocalDateTime registrationEnd;

    @Column(name = "location")
    @JsonProperty("location")
    private String location;

    // 为了兼容数据库中已存在的type字段，添加映射
    @Column(name = "type")
    @JsonProperty("type")
    private String type;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Event() {}

    public Event(SportsMeet sportsMeet, EventType eventType, String name, String genderLimit, Integer maxParticipants, String rules) {
        this.sportsMeet = sportsMeet;
        this.eventType = eventType;
        this.name = name;
        this.genderLimit = genderLimit;
        this.maxParticipants = maxParticipants;
        this.rules = rules;
    }

    public Event(SportsMeet sportsMeet, EventType eventType, String name, String genderLimit, Integer maxParticipants, String rules, LocalDateTime eventTime, LocalDateTime registrationEnd, String location) {
        this.sportsMeet = sportsMeet;
        this.eventType = eventType;
        this.name = name;
        this.genderLimit = genderLimit;
        this.maxParticipants = maxParticipants;
        this.rules = rules;
        this.eventTime = eventTime;
        this.registrationEnd = registrationEnd;
        this.location = location;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SportsMeet getSportsMeet() {
        return sportsMeet;
    }

    public void setSportsMeet(SportsMeet sportsMeet) {
        this.sportsMeet = sportsMeet;
    }

    public User getJudge() {
        return judge;
    }

    public void setJudge(User judge) {
        this.judge = judge;
    }

    public EventType getEventType() {
        return eventType;
    }

    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }

    // type字段的getter方法
    public String getType() {
        return type;
    }

    // type字段的setter方法
    public void setType(String type) {
        this.type = type;
    }

    // 为了兼容前端，添加计算属性方法
    @JsonProperty("computedType")
    public String getComputedType() {
        return eventType != null ? eventType.getName() : null;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public LocalDateTime getEventTime() {
        return eventTime;
    }

    public void setEventTime(LocalDateTime eventTime) {
        this.eventTime = eventTime;
    }

    public LocalDateTime getRegistrationEnd() {
        return registrationEnd;
    }

    public void setRegistrationEnd(LocalDateTime registrationEnd) {
        this.registrationEnd = registrationEnd;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}