package ru.ngueu.autosalon.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ngueu.autosalon.domain.Car;
import ru.ngueu.autosalon.domain.CarModel;
import ru.ngueu.autosalon.domain.CarStatus;
import ru.ngueu.autosalon.domain.Supplier;
import ru.ngueu.autosalon.dto.CarDto;
import ru.ngueu.autosalon.dto.CarRequest;
import ru.ngueu.autosalon.repository.CarModelRepository;
import ru.ngueu.autosalon.repository.CarRepository;
import ru.ngueu.autosalon.repository.SupplierRepository;

/** Операции со складом автомобилей. */
@Service
public class CarService {

    private final CarRepository carRepository;
    private final CarModelRepository carModelRepository;
    private final SupplierRepository supplierRepository;
    private final DbAuditContext auditContext;

    public CarService(CarRepository carRepository,
                      CarModelRepository carModelRepository,
                      SupplierRepository supplierRepository,
                      DbAuditContext auditContext) {
        this.carRepository = carRepository;
        this.carModelRepository = carModelRepository;
        this.supplierRepository = supplierRepository;
        this.auditContext = auditContext;
    }

    @Transactional(readOnly = true)
    public List<CarDto> list(CarStatus status) {
        List<Car> cars = status == null
                ? carRepository.findAllByOrderByIdDesc()
                : carRepository.findByStatusOrderByIdDesc(status);
        return cars.stream().map(CarDto::of).toList();
    }

    @Transactional(readOnly = true)
    public List<CarDto> available() {
        return carRepository.findByStatuses(List.of(CarStatus.IN_STOCK, CarStatus.RESERVED))
                .stream().map(CarDto::of).toList();
    }

    @Transactional(readOnly = true)
    public CarDto get(Long id) {
        return CarDto.of(findCar(id));
    }

    @Transactional
    public CarDto create(CarRequest request, String username) {
        if (carRepository.existsByVin(request.vin())) {
            throw new BusinessException("Автомобиль с VIN " + request.vin() + " уже есть в базе");
        }
        CarModel model = carModelRepository.findById(request.modelId())
                .orElseThrow(() -> new BusinessException("Модель не найдена"));

        Car car = new Car();
        car.setVin(request.vin());
        car.setModel(model);
        if (request.supplierId() != null) {
            Supplier supplier = supplierRepository.findById(request.supplierId())
                    .orElseThrow(() -> new BusinessException("Поставщик не найден"));
            car.setSupplier(supplier);
        }
        car.setColor(request.color());
        car.setProductionYear(request.productionYear());
        car.setMileageKm(request.mileageKm());
        car.setPrice(request.price());
        car.setStatus(CarStatus.IN_STOCK);
        car.setArrivalDate(LocalDate.now());

        auditContext.markCurrentUser(username);
        carRepository.save(car);
        return CarDto.of(car);
    }

    /**
     * Изменение статуса автомобиля. В PostgreSQL изменение статуса
     * фиксируется триггером trg_car_status_audit.
     */
    @Transactional
    public CarDto changeStatus(Long id, CarStatus status, String username) {
        Car car = findCar(id);
        if (car.getStatus() == status) {
            return CarDto.of(car);
        }
        if (status == CarStatus.SOLD) {
            throw new BusinessException("Статус «продан» устанавливается только при оформлении сделки");
        }
        auditContext.markCurrentUser(username);
        car.setStatus(status);
        return CarDto.of(car);
    }

    private Car findCar(Long id) {
        return carRepository.findWithDetailsById(id)
                .orElseThrow(() -> new BusinessException("Автомобиль с идентификатором " + id + " не найден"));
    }
}
