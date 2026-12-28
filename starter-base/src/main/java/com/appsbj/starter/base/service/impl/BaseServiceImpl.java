package com.appsbj.starter.base.service.impl;

import com.appsbj.starter.base.entity.BaseObj;
import com.appsbj.starter.base.entity.StatusManageable;
import com.appsbj.starter.base.service.BaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 基础服务实现类
 * 提供通用的CRUD操作和日志记录
 * 
 * 使用泛型约束确保实体支持状态管理（启用、禁用、删除）：
 * - T extends BaseObj: 实体必须继承BaseObj
 * - T implements StatusManageable: 实体必须实现StatusManageable接口
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public abstract class BaseServiceImpl<T extends BaseObj & StatusManageable, ID, R extends JpaRepository<T, ID>> implements BaseService<T, ID> {
    
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected final R repository;
    
    public BaseServiceImpl(R repository) {
        this.repository = repository;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<T> findAll() {
        logger.debug("查找所有{}", getEntityName());
        return repository.findAll();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<T> findAll(Pageable pageable) {
        logger.debug("分页查找{}，页码：{}，大小：{}", getEntityName(), pageable.getPageNumber(), pageable.getPageSize());
        return repository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public T findById(ID id) {
        logger.debug("根据ID查找{}，ID：{}", getEntityName(), id);
        return repository.findById(id).orElse(null);
    }
    
    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public T save(T entity) {
        logger.debug("保存{}：{}", getEntityName(), entity);
        return repository.save(entity);
    }
    
    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public void deleteById(ID id) {
        logger.debug("根据ID删除{}，ID：{}", getEntityName(), id);
        // 逻辑删除：通过泛型约束确保实体实现StatusManageable接口，直接调用setStatus方法
        Optional<T> optional = repository.findById(id);
        if (optional.isPresent()) {
            T entity = optional.get();
            entity.setStatus(BaseObj.DELETED);
            repository.save(entity);
            logger.debug("逻辑删除{}成功，ID：{}", getEntityName(), id);
        } else {
            logger.warn("要删除的{}不存在，ID：{}", getEntityName(), id);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsById(ID id) {
        logger.debug("检查{}是否存在，ID：{}", getEntityName(), id);
        return repository.existsById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long count() {
        logger.debug("统计{}数量", getEntityName());
        return repository.count();
    }
    
    /**
     * 获取实体名称，用于日志记录
     * 子类可以重写此方法来自定义实体名称
     */
    protected String getEntityName() {
        return getClass().getSimpleName().replace("ServiceImpl", "");
    }
}
