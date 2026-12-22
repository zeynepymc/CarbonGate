package com.carbongate.calculation.reference;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Public lookup endpoint for versioned CBAM default values and annual mark-up rates. */
@RestController
@RequestMapping("/api/default-values")
public class CbamDefaultLookupController {

    private final CbamDefaultLookupService lookupService;

    public CbamDefaultLookupController(CbamDefaultLookupService lookupService) {
        this.lookupService = lookupService;
    }

    @GetMapping
    public DefaultValueView getDefaultValue(
            @RequestParam String cnCode,
            @RequestParam String country,
            @RequestParam int year) {
        return lookupService.lookup(cnCode, country, year);
    }
}
