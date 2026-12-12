package ru.ngueu.autosalon.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ngueu.autosalon.domain.CarStatus;
import ru.ngueu.autosalon.dto.DailySalesRow;
import ru.ngueu.autosalon.dto.DashboardStats;
import ru.ngueu.autosalon.dto.ModelSalesRow;
import ru.ngueu.autosalon.dto.StockRow;
import ru.ngueu.autosalon.repository.CarRepository;
import ru.ngueu.autosalon.repository.ClientRepository;

/**
 * Отчёты и сводные показатели.
 * Запросы написаны на SQL и работают как с PostgreSQL, так и с H2
 * (диапазон дат передаётся параметрами, без функций СУБД).
 */
@Service
public class ReportService {

    private final CarRepository carRepository;
    private final ClientRepository clientRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public ReportService(CarRepository carRepository, ClientRepository clientRepository) {
        this.carRepository = carRepository;
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStats dashboard() {
        YearMonth current = YearMonth.now();
        LocalDate from = current.atDay(1);
        LocalDate to = current.atEndOfMonth();

        Object[] month = (Object[]) entityManager
                .createNativeQuery("""
                        select count(*), coalesce(sum(price), 0)
                        from sale
                        where status = 'COMPLETED' and sale_date between :from and :to
                        """)
                .setParameter("from", from)
                .setParameter("to", to)
                .getSingleResult();

        return new DashboardStats(
                carRepository.countByStatus(CarStatus.IN_STOCK),
                carRepository.countByStatus(CarStatus.RESERVED),
                carRepository.countByStatus(CarStatus.SOLD),
                carRepository.sumPriceByStatus(CarStatus.IN_STOCK),
                clientRepository.count(),
                ((Number) month[0]).longValue(),
                toBigDecimal(month[1])
        );
    }

    @Transactional(readOnly = true)
    public List<DailySalesRow> dailySales(YearMonth month) {
        LocalDate from = month.atDay(1);
        LocalDate to = month.atEndOfMonth();

        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery("""
                        select sale_date, count(*), sum(price)
                        from sale
                        where status = 'COMPLETED' and sale_date between :from and :to
                        group by sale_date
                        order by sale_date
                        """)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList();

        List<DailySalesRow> result = new ArrayList<>(rows.size());
        for (Object[] row : rows) {
            result.add(new DailySalesRow(toLocalDate(row[0]),
                    ((Number) row[1]).longValue(),
                    toBigDecimal(row[2])));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<ModelSalesRow> modelSales(YearMonth month) {
        LocalDate from = month.atDay(1);
        LocalDate to = month.atEndOfMonth();

        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery("""
                        select b.name, m.name, count(*), sum(s.price)
                        from sale s
                                 join car c on c.id = s.car_id
                                 join car_model m on m.id = c.model_id
                                 join brand b on b.id = m.brand_id
                        where s.status = 'COMPLETED' and s.sale_date between :from and :to
                        group by b.name, m.name
                        order by count(*) desc, sum(s.price) desc
                        """)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList();

        List<ModelSalesRow> result = new ArrayList<>(rows.size());
        for (Object[] row : rows) {
            result.add(new ModelSalesRow((String) row[0], (String) row[1],
                    ((Number) row[2]).longValue(),
                    toBigDecimal(row[3])));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<StockRow> stock() {
        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery("""
                        select status, count(*), coalesce(sum(price), 0)
                        from car
                        group by status
                        order by status
                        """)
                .getResultList();

        List<StockRow> result = new ArrayList<>(rows.size());
        for (Object[] row : rows) {
            CarStatus status = CarStatus.valueOf((String) row[0]);
            result.add(new StockRow(status.name(), status.getLabel(),
                    ((Number) row[1]).longValue(),
                    toBigDecimal(row[2])));
        }
        return result;
    }

    private static BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        return new BigDecimal(value.toString());
    }

    private static LocalDate toLocalDate(Object value) {
        if (value instanceof LocalDate localDate) {
            return localDate;
        }
        if (value instanceof Date date) {
            return date.toLocalDate();
        }
        return LocalDate.parse(value.toString());
    }
}
