package com.appsbj.starter.system.service;

import com.appsbj.starter.system.dto.RegionCascadeSelection;
import com.appsbj.starter.system.entity.Region;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * 行政区划（省 / 市 / 县查询与展示名拼接）。
 */
public interface RegionService {

    List<Region> listProvinces();

    List<Region> listCitiesByProvinceCode(String provinceCode);

    Page<Region> pageDistricts(String cityCode, String keyword, Pageable pageable);

    List<Region> listDistrictsForCity(String cityCode);

    Optional<String> formatRegionLabel(String regionCode);

    RegionCascadeSelection resolveCascade(String districtCode);
}
