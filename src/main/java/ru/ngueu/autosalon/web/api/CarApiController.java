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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.ngueu.autosalon.domain.CarStatus;
import ru.ngueu.autosalon.dto.CarDto;
import ru.ngueu.autosalon.dto.CarRequest;
import ru.ngueu.autosalon.service.CarService;

/** REST API склада автомобилей. */
@RestController
@RequestMapping("/api/cars")
public class CarApiController {

    private final CarService carService;

    public CarApiController(CarService carService) {
        this.carService = carService;
    }

    /** Список автомобилей; параметр status фильтрует по статусу. */
    @GetMapping
    public List<CarDto> list(@RequestParam(required = false) CarStatus status) {
        return carService.list(status);
    }

    @GetMapping("/{id}")
    public CarDto get(@PathVariable Long id) {
        return carService.get(id);
    }

    @PostMapping
    public ResponseEntity<CarDto> create(@Valid @RequestBody CarRequest request,
                                         java.security.Principal principal) {
        CarDto created = carService.create(request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** Изменение статуса (резерв, снятие с продажи). */
    @PostMapping("/{id}/status")
    public CarDto changeStatus(@PathVariable Long id,
                               @RequestParam CarStatus status,
                               java.security.Principal principal) {
        return carService.changeStatus(id, status, principal.getName());
    }

    /** Справочник статусов для клиентов API. */
    @GetMapping("/statuses")
    public List<Map<String, String>> statuses() {
        return java.util.Arrays.stream(CarStatus.values())
                .map(value -> Map.of("code", value.name(), "label", value.getLabel()))
                .toList();
    }
}
