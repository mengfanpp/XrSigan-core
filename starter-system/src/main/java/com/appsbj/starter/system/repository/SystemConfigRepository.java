package com.appsbj.starter.system.repository;

import com.appsbj.starter.system.entity.SystemConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 系统配置Repository接口
 *
 * @author XrSigan
 * @version 1.0.0
 */
@Repository
public interface SystemConfigRepository extends JpaRepository<SystemConfig, UUID> {
    
    /**
     * 根据配置键查找配置（排除已删除）
     * 
     * @param configKey 配置键
     * @return 配置对象
     */
    @Query("SELECT sc FROM SystemConfig sc WHERE sc.configKey = :configKey AND sc.status != -1")
    Optional<SystemConfig> findByConfigKey(@Param("configKey") String configKey);
    
    /**
     * 检查配置键是否存在（排除已删除）
     * 
     * @param configKey 配置键
     * @return 是否存在
     */
    @Query("SELECT COUNT(sc) > 0 FROM SystemConfig sc WHERE sc.configKey = :configKey AND sc.status != -1")
    boolean existsByConfigKey(@Param("configKey") String configKey);
    
    /**
     * 查找所有未删除的配置
     * 
     * @param status 要排除的状态（-1表示已删除）
     * @return 配置列表
     */
    @Query("SELECT sc FROM SystemConfig sc WHERE sc.status != :status ORDER BY sc.configKey")
    List<SystemConfig> findByStatusNot(@Param("status") Integer status);
    
    /**
     * 查找所有未删除的配置
     * 
     * @return 配置列表
     */
    @Query("SELECT sc FROM SystemConfig sc WHERE sc.status != -1 ORDER BY sc.configKey")
    List<SystemConfig> findAllNotDeleted();
}
