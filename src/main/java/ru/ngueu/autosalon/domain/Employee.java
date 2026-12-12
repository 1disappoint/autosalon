package ru.ngueu.autosalon.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Сотрудник автосалона. */
@Entity
@Table(name = "employee")
@Getter
@Setter
@NoArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "last_name", nullable = false, length = 60)
    private String lastName;

    @Column(name = "first_name", nullable = false, length = 60)
    private String firstName;

    @Column(name = "middle_name", length = 60)
    private String middleName;

    @Column(name = "position", nullable = false, length = 60)
    private String position;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "hire_date")
    private LocalDate hireDate;

    @Column(name = "salary", precision = 10, scale = 2)
    private BigDecimal salary;

    public Employee(String lastName, String firstName, String middleName,
                    String position, String phone, LocalDate hireDate, BigDecimal salary) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.middleName = middleName;
        this.position = position;
        this.phone = phone;
        this.hireDate = hireDate;
        this.salary = salary;
    }

    /** ФИО одной строкой. */
    public String getFullName() {
        String middle = middleName == null || middleName.isBlank() ? "" : " " + middleName;
        return lastName + " " + firstName + middle;
    }
}
