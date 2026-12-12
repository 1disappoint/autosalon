package ru.ngueu.autosalon.web.api;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.ngueu.autosalon.dto.DailySalesRow;
import ru.ngueu.autosalon.dto.DashboardStats;
import ru.ngueu.autosalon.dto.ModelSalesRow;
import ru.ngueu.autosalon.dto.StockRow;
import ru.ngueu.autosalon.service.ReportService;

/** REST API отчётов. */
@RestController
@RequestMapping("/api/reports")
public class ReportApiController {

    private final ReportService reportService;

    public ReportApiController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/dashboard")
    public DashboardStats dashboard() {
        return reportService.dashboard();
    }

    /** Продажи по дням за месяц: /api/reports/daily?month=2026-12 */
    @GetMapping("/daily")
    public List<DailySalesRow> daily(@RequestParam(required = false) String month) {
        return reportService.dailySales(parseMonth(month));
    }

    /** Продажи по моделям за месяц. */
    @GetMapping("/models")
    public List<ModelSalesRow> models(@RequestParam(required = false) String month) {
        return reportService.modelSales(parseMonth(month));
    }

    /** Состояние склада. */
    @GetMapping("/stock")
    public List<StockRow> stock() {
        return reportService.stock();
    }

    @GetMapping("/months")
    public Map<String, String> currentMonth() {
        return Map.of("month", YearMonth.now().toString());
    }

    private YearMonth parseMonth(String month) {
        return month == null || month.isBlank() ? YearMonth.now() : YearMonth.parse(month);
    }
}
