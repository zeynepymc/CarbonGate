package com.carbongate.calculation.reference;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CbamDefaultValueRepository extends JpaRepository<CbamDefaultValue, Long> {

    @Query("""
            SELECT d FROM CbamDefaultValue d
            JOIN FETCH d.product p
            WHERE p.cnCode = :cnCode
              AND d.countryCode = :countryCode
              AND d.validFromYear <= :year
              AND (d.validToYear IS NULL OR d.validToYear >= :year)
            ORDER BY d.validFromYear DESC
            """)
    List<CbamDefaultValue> findEffectiveDefaults(
            @Param("cnCode") String cnCode,
            @Param("countryCode") String countryCode,
            @Param("year") int year);
}
