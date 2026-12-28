package com.appsbj.starter.system.repository;

import com.appsbj.starter.system.entity.OperationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

/**
 * 操作日志数据访问层
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Repository
public interface OperationLogRepository extends JpaRepository<OperationLog, UUID> {
    
    /**
     * 根据资源ID查找日志（用于合同操作记录）
     * 注意：JPQL中的 -1 等同于 BaseObj.DELETED
     */
    @Query("SELECT ol FROM OperationLog ol WHERE ol.resourceId = :resourceId AND ol.status != -1 ORDER BY ol.createdAt DESC")
    Page<OperationLog> findByResourceId(@Param("resourceId") UUID resourceId, Pageable pageable);
    
    /**
     * 根据用户ID查找日志
     * 
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 日志分页对象
     */
    @Query("SELECT ol FROM OperationLog ol WHERE ol.userId = :userId ORDER BY ol.createdAt DESC")
    Page<OperationLog> findByUserId(@Param("userId") UUID userId, Pageable pageable);
    
    /**
     * 根据资源类型查找日志
     * 
     * @param resourceType 资源类型
     * @param pageable 分页参数
     * @return 日志分页对象
     */
    @Query("SELECT ol FROM OperationLog ol WHERE ol.resourceType = :resourceType ORDER BY ol.createdAt DESC")
    Page<OperationLog> findByResourceType(@Param("resourceType") String resourceType, Pageable pageable);
    
    /**
     * 根据时间范围查找日志
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 日志分页对象
     */
    @Query("SELECT ol FROM OperationLog ol WHERE ol.createdAt >= :startTime AND ol.createdAt <= :endTime AND ol.status != -1 ORDER BY ol.createdAt DESC")
    Page<OperationLog> findByTimeRange(@Param("startTime") LocalDateTime startTime, 
                                            @Param("endTime") LocalDateTime endTime, 
                                            Pageable pageable);
    
    /**
     * 根据用户ID列表查找日志（带状态过滤）
     */
    @Query("SELECT ol FROM OperationLog ol WHERE ol.userId IN :userIds AND ol.status != :status ORDER BY ol.createdAt DESC")
    Page<OperationLog> findByUserIdInAndStatusNot(@Param("userIds") Set<UUID> userIds, @Param("status") Integer status, Pageable pageable);
    
    /**
     * 根据资源类型和用户ID列表查找日志
     */
    @Query("SELECT ol FROM OperationLog ol WHERE ol.resourceType = :resourceType AND ol.userId IN :userIds AND ol.status != :status ORDER BY ol.createdAt DESC")
    Page<OperationLog> findByResourceTypeAndUserIdInAndStatusNot(
            @Param("resourceType") String resourceType, 
            @Param("userIds") Set<UUID> userIds, 
            @Param("status") Integer status, 
            Pageable pageable);
    
    /**
     * 根据资源类型和用户ID列表和时间范围查找日志
     */
    @Query("SELECT ol FROM OperationLog ol WHERE ol.resourceType = :resourceType AND ol.userId IN :userIds AND " +
           "ol.createdAt >= :startTime AND ol.createdAt <= :endTime AND ol.status != :status ORDER BY ol.createdAt DESC")
    Page<OperationLog> findByResourceTypeAndUserIdInAndCreatedAtBetweenAndStatusNot(
            @Param("resourceType") String resourceType, 
            @Param("userIds") Set<UUID> userIds, 
            @Param("startTime") LocalDateTime startTime, 
            @Param("endTime") LocalDateTime endTime, 
            @Param("status") Integer status, 
            Pageable pageable);
    
    /**
     * 根据用户ID列表和时间范围查找日志（带状态过滤）
     */
    @Query("SELECT ol FROM OperationLog ol WHERE ol.userId IN :userIds AND " +
           "ol.createdAt >= :startTime AND ol.createdAt <= :endTime AND ol.status != :status ORDER BY ol.createdAt DESC")
    Page<OperationLog> findByUserIdInAndCreatedAtBetweenAndStatusNot(
            @Param("userIds") Set<UUID> userIds, 
            @Param("startTime") LocalDateTime startTime, 
            @Param("endTime") LocalDateTime endTime, 
            @Param("status") Integer status, 
            Pageable pageable);
    
    /**
     * 根据资源类型查找日志（无时间范围）
     */
    @Query("SELECT ol FROM OperationLog ol WHERE ol.resourceType = :resourceType AND ol.status != :status ORDER BY ol.createdAt DESC")
    Page<OperationLog> findByResourceTypeAndStatusNot(@Param("resourceType") String resourceType, @Param("status") Integer status, Pageable pageable);
    
    /**
     * 根据资源类型和时间范围查找日志
     */
    @Query("SELECT ol FROM OperationLog ol WHERE ol.resourceType = :resourceType AND " +
           "ol.createdAt >= :startTime AND ol.createdAt <= :endTime AND ol.status != :status ORDER BY ol.createdAt DESC")
    Page<OperationLog> findByResourceTypeAndCreatedAtBetweenAndStatusNot(
            @Param("resourceType") String resourceType, 
            @Param("startTime") LocalDateTime startTime, 
            @Param("endTime") LocalDateTime endTime, 
            @Param("status") Integer status, 
            Pageable pageable);
    
    /**
     * 根据用户ID查找日志（带状态过滤）
     */
    Page<OperationLog> findByUserIdAndStatusNot(UUID userId, Integer status, Pageable pageable);
    
    /**
     * 根据资源类型和用户ID查找日志
     */
    Page<OperationLog> findByResourceTypeAndUserIdAndStatusNot(
            String resourceType, UUID userId, Integer status, Pageable pageable);
    
    /**
     * 根据资源类型和用户ID和时间范围查找日志
     */
    Page<OperationLog> findByResourceTypeAndUserIdAndCreatedAtBetweenAndStatusNot(
            String resourceType, UUID userId, LocalDateTime startTime, LocalDateTime endTime, 
            Integer status, Pageable pageable);
    
    /**
     * 根据用户ID和时间范围查找日志（带状态过滤）
     */
    Page<OperationLog> findByUserIdAndCreatedAtBetweenAndStatusNot(
            UUID userId, LocalDateTime startTime, LocalDateTime endTime, Integer status, Pageable pageable);
    
    /**
     * 根据时间范围查找日志（无资源类型）
     */
    @Query("SELECT ol FROM OperationLog ol WHERE ol.createdAt >= :startTime AND ol.createdAt <= :endTime AND ol.status != :status ORDER BY ol.createdAt DESC")
    Page<OperationLog> findByCreatedAtBetweenAndStatusNot(
            @Param("startTime") LocalDateTime startTime, 
            @Param("endTime") LocalDateTime endTime, 
            @Param("status") Integer status, 
            Pageable pageable);
    
    /**
     * 查找所有日志（无筛选条件）
     */
    @Query("SELECT ol FROM OperationLog ol WHERE ol.status != :status ORDER BY ol.createdAt DESC")
    Page<OperationLog> findByStatusNot(@Param("status") Integer status, Pageable pageable);
    
    /**
     * 根据用户ID和时间范围查找日志
     * 
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 日志分页对象
     */
    @Query("SELECT ol FROM OperationLog ol WHERE ol.userId = :userId AND " +
           "ol.createdAt >= :startTime AND ol.createdAt <= :endTime AND ol.status != -1 " +
           "ORDER BY ol.createdAt DESC")
    Page<OperationLog> findByUserIdAndTimeRange(@Param("userId") UUID userId,
                                                @Param("startTime") LocalDateTime startTime,
                                                @Param("endTime") LocalDateTime endTime,
                                                Pageable pageable);
}
