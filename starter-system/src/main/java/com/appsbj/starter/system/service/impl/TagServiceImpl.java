package com.appsbj.starter.system.service.impl;

import com.appsbj.starter.base.service.impl.BaseServiceImpl;
import com.appsbj.starter.system.entity.Tag;
import com.appsbj.starter.system.repository.TagRepository;
import com.appsbj.starter.system.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 标签Service实现类
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class TagServiceImpl extends BaseServiceImpl<Tag, UUID, TagRepository> implements TagService {
    
    @Autowired
    private TagRepository tagRepository;
    
    public TagServiceImpl(TagRepository tagRepository) {
        super(tagRepository);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<Tag> findByIdOptional(String id) {
        try {
            UUID uuid = UUID.fromString(id);
            Tag tag = findById(uuid);
            return tag != null ? Optional.of(tag) : Optional.empty();
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Tag findByNameAndTagType(String name, String tagType) {
        return tagRepository.findByNameAndTagType(name, tagType).orElse(null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Tag> findByTagType(String tagType) {
        return tagRepository.findByTagType(tagType);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Tag> findByTagTypeAndParent(String tagType, Tag parent) {
        return tagRepository.findByTagTypeAndParent(tagType, parent);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Tag> findRootTagsByTagType(String tagType) {
        return tagRepository.findRootTagsByTagType(tagType);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByNameAndTagTypeAndIdNot(String name, String tagType, String id) {
        try {
            UUID uuid = UUID.fromString(id);
            return tagRepository.existsByNameAndTagTypeAndIdNot(name, tagType, uuid);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countByTagType(String tagType) {
        return tagRepository.countByTagType(tagType);
    }
}
