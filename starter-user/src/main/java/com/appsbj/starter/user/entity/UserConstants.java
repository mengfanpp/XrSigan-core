package com.appsbj.starter.user.entity;

/**
 * 用户常量类
 * 定义用户相关的常量
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public class UserConstants {
    
    /**
     * 超级管理员标志
     * 值为1表示是超级管理员，值为0表示普通用户
     */
    public static final int SUPER_ADMIN_FLAG = 1;
    
    /**
     * 普通用户标志
     */
    public static final int NORMAL_USER_FLAG = 0;
    
    /**
     * 私有构造函数，防止实例化
     */
    private UserConstants() {
        throw new UnsupportedOperationException("常量类不允许实例化");
    }
}
