package com.appsbj.sigan.security.session;

/**
 * 单设备登录渠道：Web 管理端与移动端（API/JWT）各自独立槽位，互不影响。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public enum SingleSessionChannel {

    /** Web 管理端（HttpSession） */
    WEB,

    /** 移动端（JWT / API） */
    API;

    public String redisKeySegment() {
        return name().toLowerCase();
    }
}
