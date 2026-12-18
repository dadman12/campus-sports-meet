package com.sports.meet.backend.repository;

import com.sports.meet.backend.entity.EventType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventTypeRepository extends JpaRepository<EventType, Long> {

    /**
     * 根据状态查找所有赛事类型
     * @param status 状态
     * @return 赛事类型列表
     */
    List<EventType> findByStatus(Boolean status);

    /**
     * 根据状态查找所有赛事类型，按排序字段排序
     * @param status 状态
     * @return 赛事类型列表
     */
    @Query("SELECT et FROM EventType et WHERE et.status = :status ORDER BY et.sortOrder ASC, et.id ASC")
    List<EventType> findByStatusOrderBySortOrder(@Param("status") Boolean status);

    /**
     * 根据名称查找赛事类型
     * @param name 名称
     * @return 赛事类型
     */
    Optional<EventType> findByName(String name);

    /**
     * 根据名称查找赛事类型（忽略大小写）
     * @param name 名称
     * @return 赛事类型
     */
    Optional<EventType> findByNameIgnoreCase(String name);

    /**
     * 检查名称是否存在
     * @param name 名称
     * @return 是否存在
     */
    boolean existsByName(String name);

    /**
     * 检查名称是否存在（排除指定ID）
     * @param name 名称
     * @param id 排除的ID
     * @return 是否存在
     */
    @Query("SELECT COUNT(et) > 0 FROM EventType et WHERE et.name = :name AND et.id != :id")
    boolean existsByNameAndIdNot(@Param("name") String name, @Param("id") Long id);

    /**
     * 查找所有启用的赛事类型，按排序字段排序
     * @return 赛事类型列表
     */
    @Query("SELECT et FROM EventType et WHERE et.status = true ORDER BY et.sortOrder ASC, et.id ASC")
    List<EventType> findAllActive();

    /**
     * 根据名称模糊搜索赛事类型
     * @param name 名称关键词
     * @return 赛事类型列表
     */
    @Query("SELECT et FROM EventType et WHERE et.name LIKE %:name% ORDER BY et.sortOrder ASC, et.id ASC")
    List<EventType> findByNameContaining(@Param("name") String name);

    /**
     * 根据名称模糊搜索赛事类型（包含状态筛选）
     * @param name 名称关键词
     * @param status 状态
     * @return 赛事类型列表
     */
    @Query("SELECT et FROM EventType et WHERE et.name LIKE %:name% AND et.status = :status ORDER BY et.sortOrder ASC, et.id ASC")
    List<EventType> findByNameContainingAndStatus(@Param("name") String name, @Param("status") Boolean status);
}