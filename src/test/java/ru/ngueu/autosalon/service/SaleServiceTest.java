package ru.ngueu.autosalon.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.ngueu.autosalon.domain.Car;
import ru.ngueu.autosalon.domain.CarStatus;
import ru.ngueu.autosalon.domain.Client;
import ru.ngueu.autosalon.domain.Employee;
import ru.ngueu.autosalon.domain.PaymentType;
import ru.ngueu.autosalon.domain.Sale;
import ru.ngueu.autosalon.domain.SaleStatus;
import ru.ngueu.autosalon.dto.SaleRequest;
import ru.ngueu.autosalon.repository.CarRepository;
import ru.ngueu.autosalon.repository.ClientRepository;
import ru.ngueu.autosalon.repository.EmployeeRepository;
import ru.ngueu.autosalon.repository.SaleRepository;

/** Тесты бизнес-логики оформления и отмены сделки. */
@SpringBootTest
@ActiveProfiles("h2")
@Transactional
class SaleServiceTest {

    @Autowired
    private SaleService saleService;

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private SaleRepository saleRepository;

    @Test
    void registersSaleAndMarksCarAsSold() {
        Car car = firstAvailableCar();
        Client client = clientRepository.findAll().get(0);
        Employee employee = employeeRepository.findAll().get(0);

        Long saleId = saleService.register(new SaleRequest(car.getId(), client.getId(), employee.getId(),
                car.getPrice(), PaymentType.CASH), "tester");

        Sale sale = saleRepository.findById(saleId).orElseThrow();
        assertThat(sale.getStatus()).isEqualTo(SaleStatus.COMPLETED);
        assertThat(sale.getPrice()).isEqualByComparingTo(car.getPrice());
        assertThat(carRepository.findById(car.getId()).orElseThrow().getStatus()).isEqualTo(CarStatus.SOLD);
    }

    @Test
    void cancelsSaleAndReturnsCarToStock() {
        Car car = firstAvailableCar();
        Client client = clientRepository.findAll().get(0);
        Employee employee = employeeRepository.findAll().get(0);

        Long saleId = saleService.register(new SaleRequest(car.getId(), client.getId(), employee.getId(),
                car.getPrice(), PaymentType.CREDIT), "tester");
        saleService.cancel(saleId, "tester");

        assertThat(saleRepository.findById(saleId).orElseThrow().getStatus()).isEqualTo(SaleStatus.CANCELED);
        assertThat(carRepository.findById(car.getId()).orElseThrow().getStatus()).isEqualTo(CarStatus.IN_STOCK);
    }

    @Test
    void rejectsSecondSaleOfTheSameCar() {
        Car car = firstAvailableCar();
        Client client = clientRepository.findAll().get(0);
        Employee employee = employeeRepository.findAll().get(0);
        SaleRequest request = new SaleRequest(car.getId(), client.getId(), employee.getId(),
                car.getPrice(), PaymentType.CASH);

        saleService.register(request, "tester");

        assertThatThrownBy(() -> saleService.register(request, "tester"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("недоступен");
    }

    @Test
    void rejectsSaleWithZeroPrice() {
        Car car = firstAvailableCar();
        Client client = clientRepository.findAll().get(0);
        Employee employee = employeeRepository.findAll().get(0);

        assertThatThrownBy(() -> saleService.register(new SaleRequest(car.getId(), client.getId(),
                employee.getId(), BigDecimal.ZERO, PaymentType.CASH), "tester"))
                .isInstanceOf(BusinessException.class);
    }

    private Car firstAvailableCar() {
        List<Car> cars = carRepository.findByStatuses(List.of(CarStatus.IN_STOCK, CarStatus.RESERVED));
        assertThat(cars).isNotEmpty();
        return cars.get(0);
    }
}
