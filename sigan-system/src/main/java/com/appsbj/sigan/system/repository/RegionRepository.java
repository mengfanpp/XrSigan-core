package com.appsbj.sigan.system.repository;

import com.appsbj.sigan.system.entity.Region;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * 行政区划查询：省级（末四位 0000）、地级（末两位 00 且非省级）、县级（末两位非 00）。
 * 查询使用 JPQL，便于 MySQL / PostgreSQL 共用。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public interface RegionRepository extends JpaRepository<Region, Long> {

    Optional<Region> findByCode(String code);

    @Query("select r from Region r where r.code like '%0000' order by r.code")
    List<Region> findAllProvinces();

    @Query("""
            select r from Region r
            where r.code like '%0000'
              and substring(r.code, 1, 2) = substring(:anyCode, 1, 2)
            order by r.code
            """)
    List<Region> findProvincesByDistrictPrefix(@Param("anyCode") String anyCode);

    @Query("""
            select r from Region r
            where substring(r.code, 1, 2) = substring(:provinceCode, 1, 2)
              and r.code like '%00'
              and r.code not like '%0000'
            order by r.code
            """)
    List<Region> findCitiesByProvinceCode(@Param("provinceCode") String provinceCode);

    @Query("""
            select r from Region r
            where substring(r.code, 1, 4) = substring(:cityCode, 1, 4)
              and r.code <> :cityCode
              and r.code not like '%00'
              and (:keyword is null or :keyword = '' or lower(r.name) like lower(concat('%', :keyword, '%')))
            """)
    Page<Region> findDistrictsUnderCity(
            @Param("cityCode") String cityCode,
            @Param("keyword") String keyword,
            Pageable pageable);

    @Query("""
            select r from Region r
            where substring(r.code, 1, 4) = substring(:cityCode, 1, 4)
              and r.code <> :cityCode
              and r.code not like '%00'
            order by r.code
            """)
    List<Region> findDistrictsForSelect(@Param("cityCode") String cityCode);

    @Query("""
            select r from Region r
            where substring(r.code, 1, 4) = substring(:districtCode, 1, 4)
              and r.code like '%00'
              and r.code not like '%0000'
            """)
    Page<Region> findParentCityPage(@Param("districtCode") String districtCode, Pageable pageable);
}
