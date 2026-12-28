package com.appsbj.sigan.system.service.impl;

import com.appsbj.sigan.system.dto.RegionCascadeSelection;
import com.appsbj.sigan.system.entity.Region;
import com.appsbj.sigan.system.repository.RegionRepository;
import com.appsbj.sigan.system.service.RegionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 行政区划服务实现。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Service
public class RegionServiceImpl implements RegionService {

    @Autowired
    private RegionRepository regionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Region> listProvinces() {
        return regionRepository.findAllProvinces();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Region> listCitiesByProvinceCode(String provinceCode) {
        if (provinceCode == null || provinceCode.isBlank()) {
            return List.of();
        }
        return regionRepository.findCitiesByProvinceCode(provinceCode.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Region> pageDistricts(String cityCode, String keyword, Pageable pageable) {
        if (cityCode == null || cityCode.isBlank()) {
            return Page.empty(pageable);
        }
        String kw = keyword != null ? keyword.trim() : null;
        if (kw != null && kw.isEmpty()) {
            kw = null;
        }
        return regionRepository.findDistrictsUnderCity(cityCode.trim(), kw, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Region> listDistrictsForCity(String cityCode) {
        if (cityCode == null || cityCode.isBlank()) {
            return List.of();
        }
        return regionRepository.findDistrictsForSelect(cityCode.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<String> formatRegionLabel(String regionCode) {
        if (!StringUtils.hasText(regionCode)) {
            return Optional.empty();
        }
        String code = regionCode.trim();
        Optional<Region> distOpt = regionRepository.findByCode(code);
        if (distOpt.isEmpty()) {
            return Optional.of(code);
        }
        Region district = distOpt.get();
        List<String> parts = new ArrayList<>();

        List<Region> provs = regionRepository.findProvincesByDistrictPrefix(code);
        if (!provs.isEmpty() && StringUtils.hasText(provs.get(0).getName())) {
            parts.add(provs.get(0).getName().trim());
        }

        findParentCityForDistrict(code).ifPresent(city -> {
            String n = city.getName();
            if (StringUtils.hasText(n)) {
                n = n.trim();
                if (!"市辖区".equals(n) && !"县".equals(n)) {
                    parts.add(n);
                }
            }
        });

        String districtName = district.getName();
        if (StringUtils.hasText(districtName)) {
            districtName = districtName.trim();
            if (!"市辖区".equals(districtName)) {
                parts.add(districtName);
            }
        }

        if (parts.isEmpty()) {
            String fallback = StringUtils.hasText(district.getName()) ? district.getName().trim() : code;
            return Optional.of(fallback);
        }
        return Optional.of(String.join("", parts));
    }

    @Override
    @Transactional(readOnly = true)
    public RegionCascadeSelection resolveCascade(String districtCode) {
        if (!StringUtils.hasText(districtCode)) {
            return RegionCascadeSelection.empty();
        }
        String dc = districtCode.trim();
        Optional<Region> dist = regionRepository.findByCode(dc);
        if (dist.isEmpty()) {
            return new RegionCascadeSelection(null, null, dc);
        }
        Optional<Region> city = findParentCityForDistrict(dc);
        if (city.isEmpty()) {
            return new RegionCascadeSelection(null, null, dc);
        }
        List<Region> provs = regionRepository.findProvincesByDistrictPrefix(dc);
        String pc = provs.isEmpty() ? null : provs.get(0).getCode();
        return new RegionCascadeSelection(pc, city.get().getCode(), dist.get().getCode());
    }

    private Optional<Region> findParentCityForDistrict(String districtCode) {
        Page<Region> page = regionRepository.findParentCityPage(
                districtCode.trim(), PageRequest.of(0, 1, Sort.by("code").ascending()));
        if (page.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(page.getContent().get(0));
    }
}
