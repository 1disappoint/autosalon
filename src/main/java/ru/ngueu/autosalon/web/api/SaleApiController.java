package ru.ngueu.autosalon.web.api;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.ngueu.autosalon.dto.SaleDto;
import ru.ngueu.autosalon.dto.SaleRequest;
import ru.ngueu.autosalon.service.SaleService;

/** REST API сделок. */
@RestController
@RequestMapping("/api/sales")
public class SaleApiController {

    private final SaleService saleService;

    public SaleApiController(SaleService saleService) {
        this.saleService = saleService;
    }

    @GetMapping
    public List<SaleDto> list() {
        return saleService.list();
    }

    /** Оформление сделки через хранимую процедуру sp_register_sale. */
    @PostMapping
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody SaleRequest request,
                                                        java.security.Principal principal) {
        Long saleId = saleService.register(request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("saleId", saleId, "status", "COMPLETED"));
    }

    @PostMapping("/{id}/cancel")
    public Map<String, Object> cancel(@PathVariable Long id, java.security.Principal principal) {
        saleService.cancel(id, principal.getName());
        return Map.of("saleId", id, "status", "CANCELED");
    }
}
