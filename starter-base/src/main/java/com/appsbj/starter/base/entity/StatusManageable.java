package com.appsbj.starter.base.entity;

/**
 * 状态管理接口
 * 实现此接口的实体支持状态管理（启用、禁用、删除等）
 * 
 * 状态定义：
 * - 0 = 启用（ENABLED）
 * - -10 = 禁用（DISABLED）
 * - -1 = 删除（DELETED，逻辑删除）
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public interface StatusManageable {
    
    /**
     * 设置状态
     * @param status 状态值（0=启用，-10=禁用，-1=删除）
     */
    void setStatus(Integer status);
    
    /**
     * 获取状态
     * @return 状态值
     */
    Integer getStatus();
    
    /**
     * 判断是否启用
     * @return true表示启用（status == 0），false表示禁用或已删除
     */
    default boolean isEnabled() {
        Integer status = getStatus();
        return status != null && status == BaseObj.ENABLED;
    }
    
    /**
     * 判断是否禁用
     * @return true表示禁用（status == -10），false表示启用或已删除
     */
    default boolean isDisabled() {
        Integer status = getStatus();
        return status != null && status == BaseObj.DISABLED;
    }
    
    /**
     * 判断是否已删除
     * @return true表示已删除（status == -1），false表示未删除
     */
    default boolean isDeleted() {
        Integer status = getStatus();
        return status != null && status == BaseObj.DELETED;
    }
    
    /**
     * 启用实体
     * 设置状态为 0（启用）
     */
    default void enable() {
        setStatus(BaseObj.ENABLED);
    }
    
    /**
     * 禁用实体
     * 设置状态为 -10（禁用）
     */
    default void disable() {
        setStatus(BaseObj.DISABLED);
    }
    
    /**
     * 删除实体（逻辑删除）
     * 设置状态为 -1（删除）
     */
    default void delete() {
        setStatus(BaseObj.DELETED);
    }
}
