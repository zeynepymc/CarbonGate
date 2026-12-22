package com.carbongate.reporting.declaration;

import com.carbongate.common.error.BusinessRuleException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/reports")
public class CbamDeclarationController {

    private final CbamDeclarationService declarationService;
    private final CbamDeclarationXmlRenderer xmlRenderer;

    public CbamDeclarationController(CbamDeclarationService declarationService,
                                     CbamDeclarationXmlRenderer xmlRenderer) {
        this.declarationService = declarationService;
        this.xmlRenderer = xmlRenderer;
    }

    @GetMapping("/cbam-declaration")
    public ResponseEntity<?> exportAnnualDeclaration(
            @RequestParam int year,
            @RequestParam(required = false) BigDecimal certificatePriceEur,
            @RequestParam(required = false) String format,
            @RequestHeader(value = "Accept", required = false) String accept) {

        CbamDeclarationReport report = declarationService.generate(year, certificatePriceEur);

        boolean wantsXml = "xml".equalsIgnoreCase(format)
                || (format == null && accept != null
                        && accept.contains(MediaType.APPLICATION_XML_VALUE)
                        && !accept.contains(MediaType.APPLICATION_JSON_VALUE));

        if (wantsXml) {
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_XML)
                    .body(xmlRenderer.render(report));
        }
        if (format == null || "json".equalsIgnoreCase(format)) {
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(report);
        }
        throw new BusinessRuleException("Unsupported format: " + format + " (use json or xml)");
    }
}
