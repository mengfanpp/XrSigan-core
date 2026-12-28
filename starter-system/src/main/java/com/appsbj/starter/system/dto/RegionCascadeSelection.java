package com.appsbj.starter.system.dto;

/**
 * 省 / 市 / 县三级下拉回显（县级码为最终落库的区划代码）。
 */
public record RegionCascadeSelection(String provinceCode, String cityCode, String districtCode) {

    public static RegionCascadeSelection empty() {
        return new RegionCascadeSelection(null, null, null);
    }
}
