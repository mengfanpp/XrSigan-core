package com.appsbj.sigan.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 条款与规则表单请求。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public class TermsRuleFormRequest {

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200个字符")
    private String title;

    @NotBlank(message = "访问标识不能为空")
    @Size(max = 64, message = "访问标识长度不能超过64个字符")
    @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$", message = "访问标识仅允许小写字母、数字与连字符")
    private String slug;

    @NotBlank(message = "内容不能为空")
    private String content;

    @NotNull(message = "排序不能为空")
    private Integer sortOrder = 0;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
}
