package com.sports.meet.backend.service;

import com.sports.meet.backend.entity.EventType;
import com.sports.meet.backend.repository.EventTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EventTypeService {

    @Autowired
    private EventTypeRepository eventTypeRepository;

    /**
     * 获取所有赛事类型
     * @return 赛事类型列表
     */
    public List<EventType> getAllEventTypes() {
        return eventTypeRepository.findAll();
    }

    /**
     * 获取所有启用的赛事类型，按排序字段排序
     * @return 赛事类型列表
     */
    public List<EventType> getAllActiveEventTypes() {
        return eventTypeRepository.findAllActive();
    }

    /**
     * 根据ID获取赛事类型
     * @param id 赛事类型ID
     * @return 赛事类型
     */
    public Optional<EventType> getEventTypeById(Long id) {
        return eventTypeRepository.findById(id);
    }

    /**
     * 根据名称获取赛事类型
     * @param name 赛事类型名称
     * @return 赛事类型
     */
    public Optional<EventType> getEventTypeByName(String name) {
        return eventTypeRepository.findByName(name);
    }

    /**
     * 根据名称获取赛事类型（忽略大小写）
     * @param name 赛事类型名称
     * @return 赛事类型
     */
    public Optional<EventType> getEventTypeByNameIgnoreCase(String name) {
        return eventTypeRepository.findByNameIgnoreCase(name);
    }

    /**
     * 创建赛事类型
     * @param eventType 赛事类型
     * @return 创建的赛事类型
     */
    public EventType createEventType(EventType eventType) {
        // 检查名称是否已存在
        if (eventTypeRepository.existsByName(eventType.getName())) {
            throw new IllegalArgumentException("赛事类型名称已存在: " + eventType.getName());
        }

        // 如果没有设置排序，设置为最大值+1
        if (eventType.getSortOrder() == null) {
            List<EventType> existingTypes = eventTypeRepository.findAll();
            int maxSort = existingTypes.stream()
                    .mapToInt(et -> et.getSortOrder() != null ? et.getSortOrder() : 0)
                    .max()
                    .orElse(0);
            eventType.setSortOrder(maxSort + 1);
        }

        return eventTypeRepository.save(eventType);
    }

    /**
     * 更新赛事类型
     * @param id 赛事类型ID
     * @param eventTypeDetails 更新的赛事类型信息
     * @return 更新后的赛事类型
     */
    public EventType updateEventType(Long id, EventType eventTypeDetails) {
        Optional<EventType> eventTypeOpt = eventTypeRepository.findById(id);
        if (eventTypeOpt.isPresent()) {
            EventType eventType = eventTypeOpt.get();

            // 检查名称是否已被其他记录使用
            if (!eventType.getName().equals(eventTypeDetails.getName()) &&
                eventTypeRepository.existsByNameAndIdNot(eventTypeDetails.getName(), id)) {
                throw new IllegalArgumentException("赛事类型名称已存在: " + eventTypeDetails.getName());
            }

            eventType.setName(eventTypeDetails.getName());
            eventType.setDescription(eventTypeDetails.getDescription());
            eventType.setSortOrder(eventTypeDetails.getSortOrder());
            eventType.setStatus(eventTypeDetails.getStatus());

            return eventTypeRepository.save(eventType);
        }
        return null;
    }

    /**
     * 删除赛事类型
     * @param id 赛事类型ID
     * @return 是否删除成功
     */
    public boolean deleteEventType(Long id) {
        if (eventTypeRepository.existsById(id)) {
            eventTypeRepository.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * 检查赛事类型是否存在
     * @param id 赛事类型ID
     * @return 是否存在
     */
    public boolean existsById(Long id) {
        return eventTypeRepository.existsById(id);
    }

    /**
     * 获取赛事类型总数
     * @return 总数
     */
    public long getEventTypeCount() {
        return eventTypeRepository.count();
    }

    /**
     * 根据状态获取赛事类型
     * @param status 状态
     * @return 赛事类型列表
     */
    public List<EventType> getEventTypesByStatus(Boolean status) {
        return eventTypeRepository.findByStatusOrderBySortOrder(status);
    }

    /**
     * 初始化默认赛事类型数据
     */
    public void initializeDefaultEventTypes() {
        // 检查是否已有数据
        if (eventTypeRepository.count() > 0) {
            return;
        }

        String[] defaultTypes = {"田径", "球类", "游泳", "其他"};
        String[] descriptions = {
            "跑步、跳远、跳高、铅球等传统田径项目",
            "篮球、足球、排球、羽毛球、网球等球类项目",
            "自由泳、蛙泳、蝶泳、仰泳等游泳项目",
            "其他类型的体育项目"
        };

        for (int i = 0; i < defaultTypes.length; i++) {
            EventType eventType = new EventType();
            eventType.setName(defaultTypes[i]);
            eventType.setDescription(descriptions[i]);
            eventType.setSortOrder(i + 1);
            eventType.setStatus(true);
            eventTypeRepository.save(eventType);
        }
    }

    /**
     * 根据名称搜索赛事类型
     * @param name 名称关键词
     * @return 赛事类型列表
     */
    public List<EventType> searchEventTypesByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return getAllEventTypes();
        }
        return eventTypeRepository.findByNameContaining(name.trim());
    }

    /**
     * 根据名称和状态搜索赛事类型
     * @param name 名称关键词
     * @param status 状态
     * @return 赛事类型列表
     */
    public List<EventType> searchEventTypesByNameAndStatus(String name, Boolean status) {
        if (name == null || name.trim().isEmpty()) {
            return getEventTypesByStatus(status);
        }
        return eventTypeRepository.findByNameContainingAndStatus(name.trim(), status);
    }
}

