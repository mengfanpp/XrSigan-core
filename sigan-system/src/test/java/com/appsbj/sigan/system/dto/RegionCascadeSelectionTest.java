package com.appsbj.sigan.system.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;

class RegionCascadeSelectionTest {

    @Test
    void emptySelectionHasNoCodes() {
        RegionCascadeSelection empty = RegionCascadeSelection.empty();
        assertNull(empty.provinceCode());
        assertNull(empty.cityCode());
        assertNull(empty.districtCode());
    }
}
