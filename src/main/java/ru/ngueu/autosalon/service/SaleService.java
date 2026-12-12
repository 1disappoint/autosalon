package ru.ngueu.autosalon.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ngueu.autosalon.domain.Car;
import ru.ngueu.autosalon.domain.CarStatus;
import ru.ngueu.autosalon.domain.Client;
import ru.ngueu.autosalon.domain.Employee;
import ru.ngueu.autosalon.domain.Sale;
import ru.ngueu.autosalon.domain.SaleStatus;
import ru.ngueu.autosalon.dto.SaleDto;
import ru.ngueu.autosalon.dto.SaleRequest;
import ru.ngueu.autosalon.repository.CarRepository;
import ru.ngueu.autosalon.repository.ClientRepository;
import ru.ngueu.autosalon.repository.EmployeeRepository;
import ru.ngueu.autosalon.repository.SaleRepository;

/**
 * Оформление и отмена сделок.
 *
 * <p>При работе с PostgreSQL бизнес-операция выполняется хранимой
 * процедурой (sp_register_sale / sp_cancel_sale), что позволяет
 * выполнить проверки и изменения атомарно на стороне СУБД.
 * В профиле h2 (без процедур) используется эквивалентная логика на JPA.
 */
@Service
public class SaleService {

    private final SaleRepository saleRepository;
    private final CarRepository carRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final DbAuditContext auditContext;
    private final boolean useProcedures;

    @PersistenceContext
    private EntityManager entityManager;

    public SaleService(SaleRepository saleRepository,
                       CarRepository carRepository,
                       ClientRepository clientRepository,
                       EmployeeRepository employeeRepository,
                       DbAuditContext auditContext,
                       @Value("${autosalon.db.use-stored-procedures:true}") boolean useProcedures) {
        this.saleRepository = saleRepository;
        this.carRepository = carRepository;
        this.clientRepository = clientRepository;
        this.employeeRepository = employeeRepository;
        this.auditContext = auditContext;
        this.useProcedures = useProcedures;
    }

    @Transactional(readOnly = true)
    public List<SaleDto> list() {
        return saleRepository.findAllDetailed().stream().map(SaleDto::of).toList();
    }

    @Transactional(readOnly = true)
    public List<SaleDto> listBetween(LocalDate from, LocalDate to) {
        return saleRepository.findBetween(from, to).stream().map(SaleDto::of).toList();
    }

    @Transactional
    public Long register(SaleRequest request, String username) {
        if (request.price() == null || request.price().signum() <= 0) {
            throw new BusinessException("Цена сделки должна быть положительной");
        }
        auditContext.markCurrentUser(username);

        if (useProcedures) {
            try {
                Number saleId = (Number) entityManager
                        .createNativeQuery("select sp_register_sale(:carId, :clientId, :employeeId, :price, :payment)")
                        .setParameter("carId", request.carId())
                        .setParameter("clientId", request.clientId())
                        .setParameter("employeeId", request.employeeId())
                        .setParameter("price", request.price())
                        .setParameter("payment", request.paymentType().name())
                        .getSingleResult();
                return saleId.longValue();
            } catch (RuntimeException exception) {
                throw translateDatabaseError(exception);
            }
        }

        return registerWithoutProcedure(request);
    }

    @Transactional
    public void cancel(Long saleId, String username) {
        auditContext.markCurrentUser(username);

        if (useProcedures) {
            try {
                entityManager.createNativeQuery("select sp_cancel_sale(:saleId)")
                        .setParameter("saleId", saleId)
                        .getSingleResult();
                return;
            } catch (RuntimeException exception) {
                throw translateDatabaseError(exception);
            }
        }

        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new BusinessException("Сделка с идентификатором " + saleId + " не найдена"));
        if (sale.getStatus() == SaleStatus.CANCELED) {
            throw new BusinessException("Сделка уже отменена");
        }
        sale.setStatus(SaleStatus.CANCELED);
        Car car = sale.getCar();
        car.setStatus(CarStatus.IN_STOCK);
    }

    /**
     * Преобразует сообщение об ошибке СУБД (RAISE EXCEPTION в хранимой
     * процедуре) в сообщение для пользователя.
     */
    private BusinessException translateDatabaseError(RuntimeException exception) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof java.sql.SQLException sqlException && sqlException.getMessage() != null) {
                String message = sqlException.getMessage();
                int lineBreak = message.indexOf('\n');
                if (lineBreak > 0) {
                    message = message.substring(0, lineBreak);
                }
                message = message.replaceFirst("^ERROR:\\s*", "").trim();
                return new BusinessException(message);
            }
            cause = cause.getCause();
        }
        return new BusinessException("Не удалось выполнить операцию: " + exception.getMessage());
    }

    /** Резервная реализация для СУБД без хранимых процедур (профиль h2). */
    private Long registerWithoutProcedure(SaleRequest request) {
        Car car = carRepository.findWithDetailsById(request.carId())
                .orElseThrow(() -> new BusinessException("Автомобиль не найден"));
        if (car.getStatus() != CarStatus.IN_STOCK && car.getStatus() != CarStatus.RESERVED) {
            throw new BusinessException("Автомобиль недоступен для продажи, текущий статус: "
                    + car.getStatus().getLabel());
        }
        Client client = clientRepository.findById(request.clientId())
                .orElseThrow(() -> new BusinessException("Клиент не найден"));
        Employee employee = employeeRepository.findById(request.employeeId())
                .orElseThrow(() -> new BusinessException("Сотрудник не найден"));

        Sale sale = new Sale();
        sale.setCar(car);
        sale.setClient(client);
        sale.setEmployee(employee);
        sale.setSaleDate(LocalDate.now());
        sale.setPrice(request.price());
        sale.setPaymentType(request.paymentType());
        sale.setStatus(SaleStatus.COMPLETED);
        saleRepository.save(sale);

        car.setStatus(CarStatus.SOLD);
        return sale.getId();
    }
}
