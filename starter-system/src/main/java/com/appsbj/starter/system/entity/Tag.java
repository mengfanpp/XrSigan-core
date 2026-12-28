package com.appsbj.starter.system.entity;

import com.appsbj.starter.base.entity.BaseObj;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.SQLRestriction;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 通用标签/分类实体类
 * 可用于各种业务场景的分类管理，通过 tag_type 区分不同模块
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Entity
@Table(name = "tags")
@SQLRestriction("status != -1") // status != BaseObj.DELETED (-1)
public class Tag extends BaseObj {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "uuid")
    private UUID id;
    
    @NotBlank(message = "标签名称不能为空")
    @Size(max = 100, message = "标签名称长度不能超过100个字符")
    @Column(nullable = false, length = 100)
    private String name;
    
    @Size(max = 500, message = "标签描述长度不能超过500个字符")
    @Column(length = 500)
    private String description;
    
    /**
     * 标签类型，用于区分不同模块，如：news（新闻）、notice（通知）、article（文章）等
     */
    @NotBlank(message = "标签类型不能为空")
    @Size(max = 50, message = "标签类型长度不能超过50个字符")
    @Column(name = "tag_type", nullable = false, length = 50)
    private String tagType;
    
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "parent_id")
    private Tag parent;
    
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Tag> children = new ArrayList<>();
    
    /**
     * 排序索引，用于调整显示顺序
     */
    @Column(name = "idx", nullable = false)
    private Integer idx = 0;
    
    // 时间与状态字段由 BaseObj 提供
    
    // 构造函数
    public Tag() {}
    
    public Tag(String name, String tagType) {
        this.name = name;
        this.tagType = tagType;
    }
    
    public Tag(String name, String tagType, String description) {
        this.name = name;
        this.tagType = tagType;
        this.description = description;
    }
    
    // Getter和Setter方法
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getTagType() {
        return tagType;
    }
    
    public void setTagType(String tagType) {
        this.tagType = tagType;
    }
    
    public Tag getParent() {
        return parent;
    }
    
    public void setParent(Tag parent) {
        this.parent = parent;
    }
    
    public List<Tag> getChildren() {
        return children;
    }
    
    public void setChildren(List<Tag> children) {
        this.children = children;
    }
    
    public Integer getIdx() {
        return idx;
    }
    
    public void setIdx(Integer idx) {
        this.idx = idx;
    }
    
    // 业务方法
    public boolean isRoot() {
        return parent == null;
    }
    
    public boolean hasChildren() {
        return children != null && !children.isEmpty();
    }
    
    public void addChild(Tag child) {
        if (children == null) {
            children = new ArrayList<>();
        }
        children.add(child);
        child.setParent(this);
    }
    
    public void removeChild(Tag child) {
        if (children != null) {
            children.remove(child);
            child.setParent(null);
        }
    }
    
    @Override
    public String toString() {
        return "Tag{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", tagType='" + tagType + '\'' +
                ", parent=" + (parent != null ? parent.getName() : "null") +
                ", idx=" + idx +
                '}';
    }
}
