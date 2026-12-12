-- =====================================================================
-- V1. Базовая схема базы данных информационной системы автосалона
-- СУБД: PostgreSQL 16
-- =====================================================================

-- Справочник марок автомобилей
CREATE TABLE brand (
    id      BIGSERIAL PRIMARY KEY,
    name    VARCHAR(60) NOT NULL,
    country VARCHAR(60),
    CONSTRAINT uq_brand_name UNIQUE (name)
);

COMMENT ON TABLE brand IS 'Марки автомобилей';
COMMENT ON COLUMN brand.country IS 'Страна-производитель';

-- Справочник моделей автомобилей
CREATE TABLE car_model (
    id              BIGSERIAL PRIMARY KEY,
    brand_id        BIGINT      NOT NULL,
    name            VARCHAR(80) NOT NULL,
    body_type       VARCHAR(30),
    production_from INT,
    CONSTRAINT fk_model_brand FOREIGN KEY (brand_id) REFERENCES brand (id) ON DELETE RESTRICT,
    CONSTRAINT uq_model_brand_name UNIQUE (brand_id, name),
    CONSTRAINT ck_model_year CHECK (production_from IS NULL OR production_from BETWEEN 1950 AND 2100)
);

COMMENT ON TABLE car_model IS 'Модели автомобилей';
COMMENT ON COLUMN car_model.body_type IS 'Тип кузова: седан, кроссовер, внедорожник и т.д.';

-- Поставщики автомобилей
CREATE TABLE supplier (
    id    BIGSERIAL PRIMARY KEY,
    name  VARCHAR(120) NOT NULL,
    inn   VARCHAR(12),
    phone VARCHAR(20),
    email VARCHAR(60),
    CONSTRAINT ck_supplier_inn CHECK (inn IS NULL OR length(inn) IN (10, 12))
);

COMMENT ON TABLE supplier IS 'Поставщики (дилеры, импортёры)';

-- Автомобили на складе автосалона
CREATE TABLE car (
    id              BIGSERIAL PRIMARY KEY,
    model_id        BIGINT        NOT NULL,
    supplier_id     BIGINT,
    vin             VARCHAR(17)   NOT NULL,
    color           VARCHAR(30),
    production_year INT           NOT NULL,
    mileage_km      INT           NOT NULL DEFAULT 0,
    price           NUMERIC(12, 2) NOT NULL,
    status          VARCHAR(20)   NOT NULL DEFAULT 'IN_STOCK',
    arrival_date    DATE,
    CONSTRAINT fk_car_model FOREIGN KEY (model_id) REFERENCES car_model (id) ON DELETE RESTRICT,
    CONSTRAINT fk_car_supplier FOREIGN KEY (supplier_id) REFERENCES supplier (id) ON DELETE SET NULL,
    CONSTRAINT uq_car_vin UNIQUE (vin),
    CONSTRAINT ck_car_status CHECK (status IN ('IN_STOCK', 'RESERVED', 'SOLD', 'WRITTEN_OFF')),
    CONSTRAINT ck_car_year CHECK (production_year BETWEEN 1950 AND 2100),
    CONSTRAINT ck_car_mileage CHECK (mileage_km >= 0),
    CONSTRAINT ck_car_price CHECK (price >= 0)
);

COMMENT ON TABLE car IS 'Автомобили (склад автосалона)';
COMMENT ON COLUMN car.status IS 'Статус: IN_STOCK — в наличии, RESERVED — забронирован, SOLD — продан, WRITTEN_OFF — списан';

-- Клиенты автосалона
CREATE TABLE client (
    id              BIGSERIAL PRIMARY KEY,
    last_name       VARCHAR(60) NOT NULL,
    first_name      VARCHAR(60) NOT NULL,
    middle_name     VARCHAR(60),
    phone           VARCHAR(20) NOT NULL,
    email           VARCHAR(60),
    passport_series VARCHAR(4),
    passport_number VARCHAR(6),
    birth_date      DATE,
    created_at      TIMESTAMP   NOT NULL DEFAULT now(),
    CONSTRAINT ck_client_phone CHECK (phone ~ '^\+?[0-9]{10,15}$'),
    CONSTRAINT ck_client_passport CHECK (passport_series IS NULL OR passport_series ~ '^[0-9]{4}$'),
    CONSTRAINT ck_client_passport_number CHECK (passport_number IS NULL OR passport_number ~ '^[0-9]{6}$')
);

COMMENT ON TABLE client IS 'Клиенты (покупатели)';

-- Сотрудники автосалона
CREATE TABLE employee (
    id         BIGSERIAL PRIMARY KEY,
    last_name  VARCHAR(60) NOT NULL,
    first_name VARCHAR(60) NOT NULL,
    middle_name VARCHAR(60),
    position   VARCHAR(60) NOT NULL,
    phone      VARCHAR(20),
    hire_date  DATE,
    salary     NUMERIC(10, 2),
    CONSTRAINT ck_employee_salary CHECK (salary IS NULL OR salary >= 0)
);

COMMENT ON TABLE employee IS 'Сотрудники автосалона';

-- Учётные записи пользователей системы
CREATE TABLE app_user (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    employee_id   BIGINT,
    CONSTRAINT uq_app_user_username UNIQUE (username),
    CONSTRAINT fk_app_user_employee FOREIGN KEY (employee_id) REFERENCES employee (id) ON DELETE SET NULL,
    CONSTRAINT ck_app_user_role CHECK (role IN ('ADMIN', 'MANAGER', 'VIEWER'))
);

COMMENT ON TABLE app_user IS 'Пользователи системы и их роли';
COMMENT ON COLUMN app_user.password_hash IS 'Хэш пароля (BCrypt)';

-- Поставки автомобилей
CREATE TABLE supply (
    id           BIGSERIAL PRIMARY KEY,
    supplier_id  BIGINT NOT NULL,
    supply_date  DATE   NOT NULL DEFAULT CURRENT_DATE,
    total_amount NUMERIC(14, 2) NOT NULL DEFAULT 0,
    comment      VARCHAR(255),
    CONSTRAINT fk_supply_supplier FOREIGN KEY (supplier_id) REFERENCES supplier (id) ON DELETE RESTRICT,
    CONSTRAINT ck_supply_amount CHECK (total_amount >= 0)
);

COMMENT ON TABLE supply IS 'Документы поставки автомобилей';
COMMENT ON COLUMN supply.total_amount IS 'Сумма поставки, пересчитывается триггером по позициям';

-- Позиции поставки
CREATE TABLE supply_item (
    id             BIGSERIAL PRIMARY KEY,
    supply_id      BIGINT NOT NULL,
    car_id         BIGINT NOT NULL,
    purchase_price NUMERIC(12, 2) NOT NULL,
    CONSTRAINT fk_item_supply FOREIGN KEY (supply_id) REFERENCES supply (id) ON DELETE CASCADE,
    CONSTRAINT fk_item_car FOREIGN KEY (car_id) REFERENCES car (id) ON DELETE RESTRICT,
    CONSTRAINT uq_item_car UNIQUE (car_id),
    CONSTRAINT ck_item_price CHECK (purchase_price >= 0)
);

COMMENT ON TABLE supply_item IS 'Позиции поставки (какой автомобиль по какой закупочной цене)';

-- Сделки купли-продажи
CREATE TABLE sale (
    id           BIGSERIAL PRIMARY KEY,
    car_id       BIGINT NOT NULL,
    client_id    BIGINT NOT NULL,
    employee_id  BIGINT NOT NULL,
    sale_date    DATE   NOT NULL DEFAULT CURRENT_DATE,
    price        NUMERIC(12, 2) NOT NULL,
    payment_type VARCHAR(20) NOT NULL DEFAULT 'CASH',
    status       VARCHAR(20) NOT NULL DEFAULT 'COMPLETED',
    created_at   TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT fk_sale_car FOREIGN KEY (car_id) REFERENCES car (id) ON DELETE RESTRICT,
    CONSTRAINT fk_sale_client FOREIGN KEY (client_id) REFERENCES client (id) ON DELETE RESTRICT,
    CONSTRAINT fk_sale_employee FOREIGN KEY (employee_id) REFERENCES employee (id) ON DELETE RESTRICT,
    CONSTRAINT ck_sale_price CHECK (price > 0),
    CONSTRAINT ck_sale_payment CHECK (payment_type IN ('CASH', 'CREDIT', 'INSTALLMENT')),
    CONSTRAINT ck_sale_status CHECK (status IN ('COMPLETED', 'CANCELED'))
);

COMMENT ON TABLE sale IS 'Сделки купли-продажи автомобилей';
COMMENT ON COLUMN sale.payment_type IS 'Форма оплаты: CASH — наличные, CREDIT — кредит, INSTALLMENT — рассрочка';

-- Журнал аудита изменений
CREATE TABLE audit_log (
    id         BIGSERIAL PRIMARY KEY,
    table_name VARCHAR(40) NOT NULL,
    operation  VARCHAR(10) NOT NULL,
    record_id  BIGINT,
    old_value  VARCHAR(255),
    new_value  VARCHAR(255),
    changed_by VARCHAR(60),
    changed_at TIMESTAMP   NOT NULL DEFAULT now()
);

COMMENT ON TABLE audit_log IS 'Журнал аудита: заполняется триггерами';
