package ru.ngueu.autosalon.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Поставщик автомобилей. */
@Entity
@Table(name = "supplier")
@Getter
@Setter
@NoArgsConstructor
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "inn", length = 12)
    private String inn;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "email", length = 60)
    private String email;

    public Supplier(String name, String inn, String phone, String email) {
        this.name = name;
        this.inn = inn;
        this.phone = phone;
        this.email = email;
    }
}
