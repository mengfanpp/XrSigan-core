package com.appsbj.starter.system.repository;

import com.appsbj.starter.system.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 标签Repository接口
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Repository
public interface TagRepository extends JpaRepository<Tag, UUID> {
    
    /**
     * 根据名称和类型查找标签（排除已删除）
     */
    @Query("SELECT t FROM Tag t WHERE t.name = :name AND t.tagType = :tagType AND t.status != -1")
    Optional<Tag> findByNameAndTagType(@Param("name") String name, @Param("tagType") String tagType);
    
    /**
     * 根据类型查找所有标签（排除已删除，按idx排序）
     */
    @Query("SELECT t FROM Tag t WHERE t.tagType = :tagType AND t.status != -1 ORDER BY t.idx ASC, t.name ASC")
    List<Tag> findByTagType(@Param("tagType") String tagType);
    
    /**
     * 根据类型和父标签查找子标签（排除已删除，按idx排序）
     */
    @Query("SELECT t FROM Tag t WHERE t.tagType = :tagType AND t.parent = :parent AND t.status != -1 ORDER BY t.idx ASC, t.name ASC")
    List<Tag> findByTagTypeAndParent(@Param("tagType") String tagType, @Param("parent") Tag parent);
    /**
     * 根据类型查找根标签（排除已删除，按idx排序）
     */
    @Query("SELECT t FROM Tag t WHERE t.tagType = :tagType AND t.parent IS NULL AND t.status != -1 ORDER BY t.idx ASC, t.name ASC")
    List<Tag> findRootTagsByTagType(@Param("tagType") String tagType);
    
    /**
     * 检查名称和类型是否存在（排除指定ID和已删除）
     */
    @Query("SELECT COUNT(t) > 0 FROM Tag t WHERE t.name = :name AND t.tagType = :tagType AND t.id != :id AND t.status != -1")
    boolean existsByNameAndTagTypeAndIdNot(@Param("name") String name, @Param("tagType") String tagType, @Param("id") UUID id);
    
    /**
     * 查找所有未删除的标签（按类型和idx排序）
     */
    @Query("SELECT t FROM Tag t WHERE t.status != -1 ORDER BY t.tagType ASC, t.idx ASC, t.name ASC")
    List<Tag> findAllNotDeleted();
    
    /**
     * 根据类型查找标签数量
     */
    @Query("SELECT COUNT(t) FROM Tag t WHERE t.tagType = :tagType AND t.status != -1")
    long countByTagType(@Param("tagType") String tagType);
}
