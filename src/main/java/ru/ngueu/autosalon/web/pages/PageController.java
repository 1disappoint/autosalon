package ru.ngueu.autosalon.web.pages;

import jakarta.validation.Valid;
import java.security.Principal;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.ngueu.autosalon.domain.CarStatus;
import ru.ngueu.autosalon.domain.PaymentType;
import ru.ngueu.autosalon.dto.CarRequest;
import ru.ngueu.autosalon.dto.ClientRequest;
import ru.ngueu.autosalon.dto.SaleRequest;
import ru.ngueu.autosalon.repository.AuditLogRepository;
import ru.ngueu.autosalon.repository.CarModelRepository;
import ru.ngueu.autosalon.repository.EmployeeRepository;
import ru.ngueu.autosalon.repository.SupplierRepository;
import ru.ngueu.autosalon.service.BusinessException;
import ru.ngueu.autosalon.service.CarService;
import ru.ngueu.autosalon.service.ClientService;
import ru.ngueu.autosalon.service.ReportService;
import ru.ngueu.autosalon.service.SaleService;

/** Страницы пользовательского интерфейса. */
@Controller
public class PageController {

    private static final java.time.format.DateTimeFormatter MONTH_TITLE =
            java.time.format.DateTimeFormatter.ofPattern("LLLL yyyy", new java.util.Locale("ru", "RU"));

    private final CarService carService;
    private final ClientService clientService;
    private final SaleService saleService;
    private final ReportService reportService;
    private final CarModelRepository carModelRepository;
    private final SupplierRepository supplierRepository;
    private final EmployeeRepository employeeRepository;
    private final AuditLogRepository auditLogRepository;

    public PageController(CarService carService,
                          ClientService clientService,
                          SaleService saleService,
                          ReportService reportService,
                          CarModelRepository carModelRepository,
                          SupplierRepository supplierRepository,
                          EmployeeRepository employeeRepository,
                          AuditLogRepository auditLogRepository) {
        this.carService = carService;
        this.clientService = clientService;
        this.saleService = saleService;
        this.reportService = reportService;
        this.carModelRepository = carModelRepository;
        this.supplierRepository = supplierRepository;
        this.employeeRepository = employeeRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("stats", reportService.dashboard());
        model.addAttribute("auditLog", auditLogRepository.findTop20ByOrderByChangedAtDesc());
        model.addAttribute("activePage", "dashboard");
        return "index";
    }

    // ----------------------------- Автомобили -----------------------------

    @GetMapping("/cars")
    public String cars(@RequestParam(required = false) CarStatus status, Model model) {
        fillCarsModel(model, status);
        return "cars";
    }

    @PostMapping("/cars")
    public String addCar(@Valid @ModelAttribute CarRequest carRequest,
                         BindingResult bindingResult,
                         Model model,
                         Principal principal,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("errors", bindingResult.getFieldErrors().stream()
                    .map(error -> error.getDefaultMessage()).toList());
            fillCarsModel(model, null);
            return "cars";
        }
        try {
            carService.create(carRequest, principal.getName());
            redirectAttributes.addFlashAttribute("message",
                    "Автомобиль " + carRequest.vin() + " добавлен на склад");
        } catch (BusinessException exception) {
            model.addAttribute("errors", List.of(exception.getMessage()));
            fillCarsModel(model, null);
            return "cars";
        }
        return "redirect:/cars";
    }

    @PostMapping("/cars/{id}/status")
    public String changeCarStatus(@PathVariable Long id,
                                  @RequestParam CarStatus status,
                                  Principal principal,
                                  RedirectAttributes redirectAttributes) {
        try {
            carService.changeStatus(id, status, principal.getName());
            redirectAttributes.addFlashAttribute("message", "Статус автомобиля изменён на «" + status.getLabel() + "»");
        } catch (BusinessException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/cars";
    }

    private void fillCarsModel(Model model, CarStatus status) {
        model.addAttribute("cars", carService.list(status));
        model.addAttribute("statuses", CarStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("models", carModelRepository.findAllOrdered());
        model.addAttribute("suppliers", supplierRepository.findAllByOrderByNameAsc());
        model.addAttribute("activePage", "cars");
    }

    // ------------------------------- Клиенты ------------------------------

    @GetMapping("/clients")
    public String clients(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("clients", clientService.list(q));
        model.addAttribute("query", q);
        model.addAttribute("activePage", "clients");
        return "clients";
    }

    @PostMapping("/clients")
    public String addClient(@Valid @ModelAttribute ClientRequest clientRequest,
                            BindingResult bindingResult,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("errors", bindingResult.getFieldErrors().stream()
                    .map(error -> error.getDefaultMessage()).toList());
            model.addAttribute("clients", clientService.list(null));
            model.addAttribute("activePage", "clients");
            return "clients";
        }
        try {
            clientService.create(clientRequest);
            redirectAttributes.addFlashAttribute("message", "Клиент зарегистрирован");
        } catch (BusinessException exception) {
            model.addAttribute("errors", List.of(exception.getMessage()));
            model.addAttribute("clients", clientService.list(null));
            model.addAttribute("activePage", "clients");
            return "clients";
        }
        return "redirect:/clients";
    }

    // -------------------------------- Сделки ------------------------------

    @GetMapping("/sales")
    public String sales(Model model) {
        fillSalesModel(model);
        return "sales";
    }

    @PostMapping("/sales")
    public String registerSale(@Valid @ModelAttribute SaleRequest saleRequest,
                               BindingResult bindingResult,
                               Model model,
                               Principal principal,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("errors", bindingResult.getFieldErrors().stream()
                    .map(error -> error.getDefaultMessage()).toList());
            fillSalesModel(model);
            return "sales";
        }
        try {
            Long saleId = saleService.register(saleRequest, principal.getName());
            redirectAttributes.addFlashAttribute("message", "Сделка №" + saleId + " оформлена");
        } catch (BusinessException exception) {
            model.addAttribute("errors", List.of(exception.getMessage()));
            fillSalesModel(model);
            return "sales";
        }
        return "redirect:/sales";
    }

    @PostMapping("/sales/{id}/cancel")
    public String cancelSale(@PathVariable Long id,
                             Principal principal,
                             RedirectAttributes redirectAttributes) {
        try {
            saleService.cancel(id, principal.getName());
            redirectAttributes.addFlashAttribute("message", "Сделка №" + id + " отменена");
        } catch (BusinessException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/sales";
    }

    private void fillSalesModel(Model model) {
        model.addAttribute("sales", saleService.list());
        model.addAttribute("availableCars", carService.available());
        model.addAttribute("clients", clientService.list(null));
        model.addAttribute("employees", employeeRepository.findAllByOrderByLastNameAsc());
        model.addAttribute("paymentTypes", PaymentType.values());
        model.addAttribute("activePage", "sales");
    }

    // -------------------------------- Отчёты ------------------------------

    @GetMapping("/reports")
    public String reports(@RequestParam(required = false) String month, Model model) {
        YearMonth yearMonth;
        try {
            yearMonth = month == null || month.isBlank() ? YearMonth.now() : YearMonth.parse(month);
        } catch (RuntimeException exception) {
            yearMonth = YearMonth.now();
        }
        model.addAttribute("month", yearMonth);
        model.addAttribute("prevMonth", yearMonth.minusMonths(1));
        model.addAttribute("nextMonth", yearMonth.plusMonths(1));
        model.addAttribute("monthTitle", MONTH_TITLE.format(yearMonth.atDay(1)));

        var daily = reportService.dailySales(yearMonth);
        var models = reportService.modelSales(yearMonth);
        long deals = daily.stream().mapToLong(ru.ngueu.autosalon.dto.DailySalesRow::deals).sum();
        java.math.BigDecimal revenue = daily.stream()
                .map(ru.ngueu.autosalon.dto.DailySalesRow::revenue)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        java.math.BigDecimal average = deals == 0
                ? java.math.BigDecimal.ZERO
                : revenue.divide(java.math.BigDecimal.valueOf(deals), 2, java.math.RoundingMode.HALF_UP);

        model.addAttribute("daily", daily);
        model.addAttribute("models", models);
        model.addAttribute("monthDeals", deals);
        model.addAttribute("monthRevenue", revenue);
        model.addAttribute("monthAverage", average);
        model.addAttribute("stock", reportService.stock());
        model.addAttribute("activePage", "reports");
        return "reports";
    }
}
