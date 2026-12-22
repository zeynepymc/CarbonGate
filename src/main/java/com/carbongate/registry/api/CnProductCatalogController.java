package com.carbongate.registry.api;

import com.carbongate.registry.api.dto.ProductResponse;
import com.carbongate.registry.repository.ProductRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Lists the supported 8-digit CN product codes (reference catalog, no tenant header needed). */
@RestController
@RequestMapping("/api/products")
public class CnProductCatalogController {

    private final ProductRepository productRepo;

    public CnProductCatalogController(ProductRepository productRepo) {
        this.productRepo = productRepo;
    }

    @GetMapping
    public List<ProductResponse> listSupportedCnProducts() {
        return productRepo.findAllByOrderByCnCodeAsc().stream()
                .map(ProductResponse::from)
                .toList();
    }
}
