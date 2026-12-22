package com.carbongate.calculation.reference;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CbamMarkupRateRepository extends JpaRepository<CbamMarkupRate, Integer> {

    Optional<CbamMarkupRate> findFirstByAppliesFromYearLessThanEqualOrderByAppliesFromYearDesc(int year);
}
