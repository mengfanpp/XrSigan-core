package com.appsbj.starter.system.service;

import com.appsbj.starter.base.service.BaseService;
import com.appsbj.starter.system.entity.Tag;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 标签Service接口
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public interface TagService extends BaseService<Tag, UUID> {
    
    /**
     * 根据ID查找标签（Optional）
     */
    Optional<Tag> findByIdOptional(String id);
    
    /**
     * 根据名称和类型查找标签
     */
    Tag findByNameAndTagType(String name, String tagType);
    
    /**
     * 根据类型查找所有标签
     */
    List<Tag> findByTagType(String tagType);
    
    /**
     * 根据类型和父标签查找子标签
     */
    List<Tag> findByTagTypeAndParent(String tagType, Tag parent);
    
    /**
     * 根据类型查找根标签
     */
    List<Tag> findRootTagsByTagType(String tagType);
    
    /**
     * 检查名称和类型是否存在（排除指定ID）
     */
    boolean existsByNameAndTagTypeAndIdNot(String name, String tagType, String id);
    
    /**
     * 根据类型统计标签数量
     */
    long countByTagType(String tagType);
}
