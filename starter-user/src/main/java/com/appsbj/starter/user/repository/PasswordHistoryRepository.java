package com.appsbj.starter.user.repository;

import com.appsbj.starter.user.entity.PasswordHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * 密码历史记录Repository接口
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Repository
public interface PasswordHistoryRepository extends JpaRepository<PasswordHistory, UUID> {
    
    /**
     * 查找用户最近的N条密码历史记录（按创建时间倒序）
     * 
     * @param userId 用户ID
     * @param pageable 分页参数（用于限制数量）
     * @return 密码历史记录列表
     */
    @Query("SELECT ph FROM PasswordHistory ph WHERE ph.userId = :userId AND ph.status != -1 ORDER BY ph.createdAt DESC")
    List<PasswordHistory> findRecentByUserId(@Param("userId") UUID userId, org.springframework.data.domain.Pageable pageable);
    
    /**
     * 查找用户的所有密码历史记录（按创建时间倒序）
     * 
     * @param userId 用户ID
     * @return 密码历史记录列表
     */
    @Query("SELECT ph FROM PasswordHistory ph WHERE ph.userId = :userId AND ph.status != -1 ORDER BY ph.createdAt DESC")
    List<PasswordHistory> findAllByUserId(@Param("userId") UUID userId);
}
