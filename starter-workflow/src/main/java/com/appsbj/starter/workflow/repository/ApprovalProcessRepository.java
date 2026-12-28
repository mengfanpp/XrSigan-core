package com.appsbj.starter.workflow.repository;

import com.appsbj.starter.workflow.entity.ApprovalProcess;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 审批流程Repository接口
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Repository
public interface ApprovalProcessRepository extends JpaRepository<ApprovalProcess, UUID> {
    
    /**
     * 根据流程标识查找流程（排除已删除）
     */
    @Query("SELECT p FROM ApprovalProcess p WHERE p.processKey = :processKey AND p.status != -1")
    List<ApprovalProcess> findByProcessKey(@Param("processKey") String processKey);
    
    /**
     * 根据流程标识查找活跃的流程（排除已删除）
     */
    @Query("SELECT p FROM ApprovalProcess p WHERE p.processKey = :processKey AND p.isActive = true AND p.status != -1")
    List<ApprovalProcess> findByProcessKeyAndIsActiveTrue(@Param("processKey") String processKey);
    
    /**
     * 查找活跃的流程（排除已删除）
     */
    @Query("SELECT p FROM ApprovalProcess p WHERE p.isActive = true AND p.status != -1")
    List<ApprovalProcess> findByIsActiveTrue();
    
    /**
     * 查找活跃的流程（分页，排除已删除）
     */
    @Query("SELECT p FROM ApprovalProcess p WHERE p.isActive = true AND p.status != -1")
    Page<ApprovalProcess> findByIsActiveTrue(Pageable pageable);
    
    /**
     * 根据名称查找流程（排除已删除）
     */
    @Query("SELECT p FROM ApprovalProcess p WHERE p.name = :name AND p.status != -1")
    Optional<ApprovalProcess> findByName(@Param("name") String name);
    
    /**
     * 检查名称是否存在（排除已删除）
     */
    @Query("SELECT COUNT(p) > 0 FROM ApprovalProcess p WHERE p.name = :name AND p.status != -1")
    boolean existsByName(@Param("name") String name);
    
    /**
     * 检查名称是否存在（排除指定ID和已删除）
     */
    @Query("SELECT COUNT(p) > 0 FROM ApprovalProcess p WHERE p.name = :name AND p.id != :id AND p.status != -1")
    boolean existsByNameAndIdNot(@Param("name") String name, @Param("id") UUID id);
    
    /**
     * 根据关键词搜索流程（排除已删除）
     */
    @Query("SELECT p FROM ApprovalProcess p WHERE p.status != -1 AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<ApprovalProcess> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 统计活跃流程数量（排除已删除）
     */
    @Query("SELECT COUNT(p) FROM ApprovalProcess p WHERE p.isActive = true AND p.status != -1")
    long countByIsActiveTrue();
    
    /**
     * 查找所有未删除的流程（分页）
     */
    @Query("SELECT p FROM ApprovalProcess p WHERE p.status != -1")
    Page<ApprovalProcess> findAllNotDeleted(Pageable pageable);
}
