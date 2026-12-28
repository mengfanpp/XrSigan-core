package com.appsbj.starter.base.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 基础服务接口
 * 提供通用的CRUD操作和日志记录
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public interface BaseService<T, ID> {
    
    /**
     * 获取所有实体
     */
    List<T> findAll();
    
    /**
     * 分页获取实体
     */
    Page<T> findAll(Pageable pageable);
    
    /**
     * 根据ID查找实体
     */
    T findById(ID id);
    
    /**
     * 保存实体（新建或更新）
     */
    T save(T entity);
    
    /**
     * 删除实体
     */
    void deleteById(ID id);
    
    /**
     * 检查实体是否存在
     */
    boolean existsById(ID id);
    
    /**
     * 统计实体数量
     */
    long count();
}
