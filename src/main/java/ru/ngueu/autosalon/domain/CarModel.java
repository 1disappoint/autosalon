package ru.ngueu.autosalon.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Модель автомобиля. */
@Entity
@Table(name = "car_model")
@Getter
@Setter
@NoArgsConstructor
public class CarModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @Column(name = "name", nullable = false, length = 80)
    private String name;

    @Column(name = "body_type", length = 30)
    private String bodyType;

    @Column(name = "production_from")
    private Integer productionFrom;

    public CarModel(Brand brand, String name, String bodyType, Integer productionFrom) {
        this.brand = brand;
        this.name = name;
        this.bodyType = bodyType;
        this.productionFrom = productionFrom;
    }

    /** Полное наименование модели, например «Toyota Camry». */
    public String getTitle() {
        return brand.getName() + " " + name;
    }
}
