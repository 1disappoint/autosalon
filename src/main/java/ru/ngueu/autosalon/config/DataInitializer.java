package ru.ngueu.autosalon.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.ngueu.autosalon.domain.AppUser;
import ru.ngueu.autosalon.domain.Brand;
import ru.ngueu.autosalon.domain.Car;
import ru.ngueu.autosalon.domain.CarModel;
import ru.ngueu.autosalon.domain.CarStatus;
import ru.ngueu.autosalon.domain.Client;
import ru.ngueu.autosalon.domain.Employee;
import ru.ngueu.autosalon.domain.PaymentType;
import ru.ngueu.autosalon.domain.Sale;
import ru.ngueu.autosalon.domain.SaleStatus;
import ru.ngueu.autosalon.domain.Supplier;
import ru.ngueu.autosalon.domain.UserRole;
import ru.ngueu.autosalon.repository.AppUserRepository;
import ru.ngueu.autosalon.repository.BrandRepository;
import ru.ngueu.autosalon.repository.CarModelRepository;
import ru.ngueu.autosalon.repository.CarRepository;
import ru.ngueu.autosalon.repository.ClientRepository;
import ru.ngueu.autosalon.repository.EmployeeRepository;
import ru.ngueu.autosalon.repository.SaleRepository;
import ru.ngueu.autosalon.repository.SupplierRepository;

/**
 * Начальное заполнение базы: учётные записи пользователей и,
 * если таблицы пусты (профиль h2), демонстрационные данные.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final AppUserRepository appUserRepository;
    private final BrandRepository brandRepository;
    private final CarModelRepository carModelRepository;
    private final SupplierRepository supplierRepository;
    private final CarRepository carRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final SaleRepository saleRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AppUserRepository appUserRepository,
                           BrandRepository brandRepository,
                           CarModelRepository carModelRepository,
                           SupplierRepository supplierRepository,
                           CarRepository carRepository,
                           ClientRepository clientRepository,
                           EmployeeRepository employeeRepository,
                           SaleRepository saleRepository,
                           PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.brandRepository = brandRepository;
        this.carModelRepository = carModelRepository;
        this.supplierRepository = supplierRepository;
        this.carRepository = carRepository;
        this.clientRepository = clientRepository;
        this.employeeRepository = employeeRepository;
        this.saleRepository = saleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedDemoData();
        seedUsers();
    }

    private void seedUsers() {
        if (appUserRepository.count() > 0) {
            return;
        }
        List<Employee> employees = employeeRepository.findAll();
        Employee firstEmployee = employees.isEmpty() ? null : employees.get(0);

        appUserRepository.save(new AppUser("admin",
                passwordEncoder.encode("admin123"), UserRole.ADMIN, firstEmployee));
        appUserRepository.save(new AppUser("manager",
                passwordEncoder.encode("manager123"), UserRole.MANAGER, firstEmployee));
        appUserRepository.save(new AppUser("viewer",
                passwordEncoder.encode("viewer123"), UserRole.VIEWER, firstEmployee));

        log.info("Созданы учётные записи: admin/admin123, manager/manager123, viewer/viewer123");
    }

    /** Демонстрационные данные для профиля h2 (в PostgreSQL их создаёт Flyway). */
    private void seedDemoData() {
        if (brandRepository.count() > 0) {
            return;
        }
        log.info("База пуста — заполняем демонстрационными данными");

        Brand toyota = brandRepository.save(new Brand("Toyota", "Япония"));
        Brand kia = brandRepository.save(new Brand("Kia", "Южная Корея"));
        Brand lada = brandRepository.save(new Brand("LADA", "Россия"));

        CarModel camry = carModelRepository.save(new CarModel(toyota, "Camry", "седан", 2018));
        CarModel rav4 = carModelRepository.save(new CarModel(toyota, "RAV4", "кроссовер", 2019));
        CarModel rio = carModelRepository.save(new CarModel(kia, "Rio", "седан", 2017));
        CarModel sportage = carModelRepository.save(new CarModel(kia, "Sportage", "кроссовер", 2018));
        CarModel vesta = carModelRepository.save(new CarModel(lada, "Vesta", "седан", 2015));
        CarModel granta = carModelRepository.save(new CarModel(lada, "Granta", "седан", 2018));

        Supplier supplier = supplierRepository.save(
                new Supplier("ООО «АвтоТрейд»", "5407123456", "+73832001122", "sales@autotrade.ru"));

        Employee petrova = employeeRepository.save(new Employee("Петрова", "Анна", "Игоревна",
                "менеджер по продажам", "+79130002222", LocalDate.now().minusYears(3), new BigDecimal("95000.00")));
        employeeRepository.save(new Employee("Сидоров", "Алексей", "Николаевич",
                "менеджер по продажам", "+79130003333", LocalDate.now().minusYears(2), new BigDecimal("90000.00")));

        Car camryCar = createCar(camry, supplier, "XW7BF4FK1P0123456", "чёрный", 2023, 15000,
                new BigDecimal("2890000.00"), CarStatus.IN_STOCK, 12);
        Car rav4Car = createCar(rav4, supplier, "XW7BF4FK2P0234567", "белый", 2022, 32000,
                new BigDecimal("3150000.00"), CarStatus.IN_STOCK, 45);
        createCar(rio, supplier, "XW7BF4FK4P0456789", "синий", 2020, 74000,
                new BigDecimal("1250000.00"), CarStatus.IN_STOCK, 88);
        createCar(sportage, supplier, "XW7BF4FK5P0567890", "красный", 2022, 29000,
                new BigDecimal("2790000.00"), CarStatus.RESERVED, 33);
        Car vestaCar = createCar(vesta, supplier, "XW7BF4FK0P1012345", "белый", 2022, 25000,
                new BigDecimal("1420000.00"), CarStatus.IN_STOCK, 64);
        createCar(granta, supplier, "XW7BF4FK1P1123456", "серый", 2023, 8000,
                new BigDecimal("890000.00"), CarStatus.IN_STOCK, 15);

        Client sokolov = clientRepository.save(createClient("Соколов", "Артём", "Владимирович",
                "+79131112233", "sokolov@mail.ru", "5012", "345678"));
        Client morozova = clientRepository.save(createClient("Морозова", "Екатерина", "Сергеевна",
                "+79132223344", "morozova@mail.ru", "5013", "456789"));
        clientRepository.save(createClient("Волков", "Илья", "Андреевич",
                "+79133334455", "volkov@yandex.ru", "5014", "567890"));

        createSale(rav4Car, sokolov, petrova, LocalDate.now().minusDays(9),
                new BigDecimal("3100000.00"), PaymentType.CREDIT);
        createSale(vestaCar, morozova, petrova, LocalDate.now().minusDays(2),
                new BigDecimal("1390000.00"), PaymentType.CASH);

        // Один автомобиль оставляем в наличии для демонстрации оформления сделки
        camryCar.setStatus(CarStatus.IN_STOCK);
        carRepository.save(camryCar);
    }

    private Car createCar(CarModel model, Supplier supplier, String vin, String color, int year,
                          int mileage, BigDecimal price, CarStatus status, int daysAgo) {
        Car car = new Car();
        car.setModel(model);
        car.setSupplier(supplier);
        car.setVin(vin);
        car.setColor(color);
        car.setProductionYear(year);
        car.setMileageKm(mileage);
        car.setPrice(price);
        car.setStatus(status);
        car.setArrivalDate(LocalDate.now().minusDays(daysAgo));
        return carRepository.save(car);
    }

    private Client createClient(String lastName, String firstName, String middleName,
                                String phone, String email, String series, String number) {
        Client client = new Client();
        client.setLastName(lastName);
        client.setFirstName(firstName);
        client.setMiddleName(middleName);
        client.setPhone(phone);
        client.setEmail(email);
        client.setPassportSeries(series);
        client.setPassportNumber(number);
        client.setBirthDate(LocalDate.now().minusYears(30));
        return client;
    }

    private void createSale(Car car, Client client, Employee employee, LocalDate date,
                            BigDecimal price, PaymentType paymentType) {
        Sale sale = new Sale();
        sale.setCar(car);
        sale.setClient(client);
        sale.setEmployee(employee);
        sale.setSaleDate(date);
        sale.setPrice(price);
        sale.setPaymentType(paymentType);
        sale.setStatus(SaleStatus.COMPLETED);
        saleRepository.save(sale);

        car.setStatus(CarStatus.SOLD);
        carRepository.save(car);
    }
}
