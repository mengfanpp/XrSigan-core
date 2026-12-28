package com.appsbj.sigan.system.service.impl;

import com.appsbj.sigan.system.dto.RegionCascadeSelection;
import com.appsbj.sigan.system.entity.Region;
import com.appsbj.sigan.system.repository.RegionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RegionServiceImplTest {

    private RegionServiceImpl service;
    private RegionRepository repository;

    @BeforeEach
    void setUp() {
        service = new RegionServiceImpl();
        repository = mock(RegionRepository.class);
        ReflectionTestUtils.setField(service, "regionRepository", repository);
    }

    @Test
    void blankCodesReturnEmptyResults() {
        assertTrue(service.listCitiesByProvinceCode(" ").isEmpty());
        assertTrue(service.listDistrictsForCity(null).isEmpty());
        assertTrue(service.pageDistricts("", null, PageRequest.of(0, 10)).isEmpty());
        assertTrue(service.formatRegionLabel(" ").isEmpty());
        assertEquals(RegionCascadeSelection.empty(), service.resolveCascade(null));
    }

    @Test
    void formatAndCascadeUseProvinceCityDistrictNames() {
        Region province = region("110000", "北京市");
        Region city = region("110100", "市辖区");
        Region district = region("110101", "东城区");
        when(repository.findByCode("110101")).thenReturn(Optional.of(district));
        when(repository.findProvincesByDistrictPrefix("110101")).thenReturn(List.of(province));
        when(repository.findParentCityPage(eq("110101"), any())).thenReturn(new PageImpl<>(List.of(city)));

        assertEquals("北京市东城区", service.formatRegionLabel("110101").orElseThrow());
        RegionCascadeSelection cascade = service.resolveCascade("110101");
        assertEquals("110000", cascade.provinceCode());
        assertEquals("110100", cascade.cityCode());
        assertEquals("110101", cascade.districtCode());
    }

    private static Region region(String code, String name) {
        Region region = new Region();
        region.setCode(code);
        region.setName(name);
        return region;
    }
}
