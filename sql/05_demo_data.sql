-- =====================================================================
-- V5. Демонстрационные данные
-- =====================================================================

INSERT INTO brand (name, country)
VALUES ('Toyota', 'Япония'),
       ('Kia', 'Южная Корея'),
       ('Hyundai', 'Южная Корея'),
       ('LADA', 'Россия'),
       ('BMW', 'Германия'),
       ('Haval', 'Китай');

INSERT INTO car_model (brand_id, name, body_type, production_from)
SELECT b.id, m.name, m.body_type, m.production_from
FROM (VALUES ('Toyota', 'Camry', 'седан', 2018),
             ('Toyota', 'RAV4', 'кроссовер', 2019),
             ('Toyota', 'Corolla', 'седан', 2019),
             ('Kia', 'Rio', 'седан', 2017),
             ('Kia', 'Sportage', 'кроссовер', 2018),
             ('Kia', 'K5', 'седан', 2020),
             ('Hyundai', 'Solaris', 'седан', 2017),
             ('Hyundai', 'Creta', 'кроссовер', 2016),
             ('Hyundai', 'Tucson', 'кроссовер', 2021),
             ('LADA', 'Vesta', 'седан', 2015),
             ('LADA', 'Granta', 'седан', 2018),
             ('LADA', 'Niva Legend', 'внедорожник', 2021),
             ('BMW', '3 серии', 'седан', 2019),
             ('BMW', 'X5', 'кроссовер', 2018),
             ('Haval', 'Jolion', 'кроссовер', 2021),
             ('Haval', 'F7', 'кроссовер', 2019)) AS m(brand, name, body_type, production_from)
         JOIN brand b ON b.name = m.brand;

INSERT INTO supplier (name, inn, phone, email)
VALUES ('ООО «АвтоТрейд»', '5407123456', '+73832001122', 'sales@autotrade.ru'),
       ('ООО «СибМоторс»', '5407987654', '+73832003344', 'info@sibmotors.ru'),
       ('ООО «Прайм Импорт»', '770123456789', '+74951234567', 'import@primemotors.ru');

INSERT INTO employee (last_name, first_name, middle_name, position, phone, hire_date, salary)
VALUES ('Иванов', 'Сергей', 'Петрович', 'директор', '+79130001111', CURRENT_DATE - 2200, 180000),
       ('Петрова', 'Анна', 'Игоревна', 'менеджер по продажам', '+79130002222', CURRENT_DATE - 1200, 95000),
       ('Сидоров', 'Алексей', 'Николаевич', 'менеджер по продажам', '+79130003333', CURRENT_DATE - 700, 90000),
       ('Кузнецова', 'Мария', 'Олеговна', 'кредитный специалист', '+79130004444', CURRENT_DATE - 400, 85000),
       ('Смирнов', 'Дмитрий', 'Андреевич', 'механик', '+79130005555', CURRENT_DATE - 900, 70000);

INSERT INTO client (last_name, first_name, middle_name, phone, email, passport_series, passport_number, birth_date)
VALUES ('Соколов', 'Артём', 'Владимирович', '+79131112233', 'sokolov@mail.ru', '5012', '345678', '1988-04-12'),
       ('Морозова', 'Екатерина', 'Сергеевна', '+79132223344', 'morozova@mail.ru', '5013', '456789', '1992-11-03'),
       ('Волков', 'Илья', 'Андреевич', '+79133334455', 'volkov@yandex.ru', '5014', '567890', '1985-07-21'),
       ('Зайцева', 'Ольга', 'Дмитриевна', '+79134445566', 'zaytseva@mail.ru', '5015', '678901', '1995-02-17'),
       ('Лебедев', 'Максим', 'Олегович', '+79135556677', 'lebedev@yandex.ru', '5016', '789012', '1990-09-30'),
       ('Новикова', 'Алина', 'Павловна', '+79136667788', 'novikova@mail.ru', '5017', '890123', '1998-06-05'),
       ('Козлов', 'Денис', 'Викторович', '+79137778899', 'kozlov@yandex.ru', '5018', '901234', '1983-12-14'),
       ('Фёдорова', 'Ксения', 'Алексеевна', '+79138889900', 'fedorova@mail.ru', '5019', '012345', '1993-08-25');

INSERT INTO car (model_id, supplier_id, vin, color, production_year, mileage_km, price, status, arrival_date)
SELECT m.id, s.id, c.vin, c.color, c.production_year, c.mileage_km, c.price, c.status, CURRENT_DATE - c.days_ago
FROM (VALUES ('Toyota', 'Camry', 'ООО «АвтоТрейд»', 'XW7BF4FK1P0123456', 'чёрный', 2023, 15000, 2890000.00, 'IN_STOCK', 12),
             ('Toyota', 'RAV4', 'ООО «АвтоТрейд»', 'XW7BF4FK2P0234567', 'белый', 2022, 32000, 3150000.00, 'IN_STOCK', 45),
             ('Toyota', 'Corolla', 'ООО «СибМоторс»', 'XW7BF4FK3P0345678', 'серый', 2021, 58000, 1980000.00, 'IN_STOCK', 70),
             ('Kia', 'Rio', 'ООО «СибМоторс»', 'XW7BF4FK4P0456789', 'синий', 2020, 74000, 1250000.00, 'IN_STOCK', 88),
             ('Kia', 'Sportage', 'ООО «Прайм Импорт»', 'XW7BF4FK5P0567890', 'красный', 2022, 29000, 2790000.00, 'IN_STOCK', 33),
             ('Kia', 'K5', 'ООО «Прайм Импорт»', 'XW7BF4FK6P0678901', 'белый', 2023, 12000, 2650000.00, 'IN_STOCK', 20),
             ('Hyundai', 'Solaris', 'ООО «СибМоторс»', 'XW7BF4FK7P0789012', 'серебристый', 2019, 96000, 1090000.00, 'IN_STOCK', 120),
             ('Hyundai', 'Creta', 'ООО «АвтоТрейд»', 'XW7BF4FK8P0890123', 'оранжевый', 2021, 41000, 1890000.00, 'RESERVED', 58),
             ('Hyundai', 'Tucson', 'ООО «Прайм Импорт»', 'XW7BF4FK9P0901234', 'чёрный', 2023, 9000, 3590000.00, 'IN_STOCK', 8),
             ('LADA', 'Vesta', 'ООО «СибМоторс»', 'XW7BF4FK0P1012345', 'белый', 2022, 25000, 1420000.00, 'IN_STOCK', 64),
             ('LADA', 'Granta', 'ООО «СибМоторс»', 'XW7BF4FK1P1123456', 'серый', 2023, 8000, 890000.00, 'IN_STOCK', 15),
             ('LADA', 'Niva Legend', 'ООО «СибМоторс»', 'XW7BF4FK2P1234567', 'зелёный', 2021, 47000, 1150000.00, 'WRITTEN_OFF', 210),
             ('BMW', '3 серии', 'ООО «Прайм Импорт»', 'XW7BF4FK3P1345678', 'чёрный', 2022, 38000, 4290000.00, 'IN_STOCK', 41),
             ('BMW', 'X5', 'ООО «Прайм Импорт»', 'XW7BF4FK4P1456789', 'белый', 2021, 52000, 6190000.00, 'IN_STOCK', 77),
             ('Haval', 'Jolion', 'ООО «АвтоТрейд»', 'XW7BF4FK5P1567890', 'синий', 2023, 11000, 2090000.00, 'IN_STOCK', 26),
             ('Haval', 'F7', 'ООО «АвтоТрейд»', 'XW7BF4FK6P1678901', 'серый', 2022, 27000, 2590000.00, 'IN_STOCK', 52),
             ('Toyota', 'Camry', 'ООО «АвтоТрейд»', 'XW7BF4FK7P1789012', 'белый', 2020, 84000, 2390000.00, 'IN_STOCK', 95),
             ('Kia', 'Rio', 'ООО «СибМоторс»', 'XW7BF4FK8P1890123', 'белый', 2021, 61000, 1390000.00, 'IN_STOCK', 104)) AS c(brand, model, supplier, vin, color, production_year, mileage_km, price, status, days_ago)
         JOIN brand b ON b.name = c.brand
         JOIN car_model m ON m.brand_id = b.id AND m.name = c.model
         JOIN supplier s ON s.name = c.supplier;

-- Документы поставки (сумма пересчитывается триггером по позициям)
INSERT INTO supply (supplier_id, supply_date, comment)
SELECT s.id, CURRENT_DATE - 40, 'Поставка автомобилей Toyota и Kia'
FROM supplier s
WHERE s.name = 'ООО «АвтоТрейд»';

INSERT INTO supply_item (supply_id, car_id, purchase_price)
SELECT sp.id, c.id, c.price * 0.88
FROM supply sp
         JOIN supplier s ON s.id = sp.supplier_id
         JOIN car c ON c.supplier_id = s.id
WHERE s.name = 'ООО «АвтоТрейд»'
  AND c.vin IN ('XW7BF4FK1P0123456', 'XW7BF4FK2P0234567', 'XW7BF4FK8P0890123', 'XW7BF4FK5P1567890');

-- Сделки (автомобили на момент вставки ещё в статусе IN_STOCK)
INSERT INTO sale (car_id, client_id, employee_id, sale_date, price, payment_type, status)
SELECT c.id, cl.id, e.id, CURRENT_DATE - d.days_ago, d.price, d.payment, 'COMPLETED'
FROM (VALUES ('XW7BF4FK3P0345678', '+79131112233', 'Петрова', 68, 1950000.00, 'CASH'),
             ('XW7BF4FK4P0456789', '+79132223344', 'Сидоров', 54, 1230000.00, 'CREDIT'),
             ('XW7BF4FK7P0789012', '+79133334455', 'Петрова', 38, 1070000.00, 'INSTALLMENT'),
             ('XW7BF4FK0P1012345', '+79134445566', 'Сидоров', 20, 1390000.00, 'CASH'),
             ('XW7BF4FK6P0678901', '+79135556677', 'Петрова', 9, 2600000.00, 'CREDIT'),
             ('XW7BF4FK9P0901234', '+79136667788', 'Сидоров', 2, 3550000.00, 'CASH')) AS d(vin, phone, employee, days_ago, price, payment)
         JOIN car c ON c.vin = d.vin
         JOIN client cl ON cl.phone = d.phone
         JOIN employee e ON e.last_name = d.employee;

-- Проданные автомобили переводим в статус SOLD (срабатывает триггер аудита)
UPDATE car SET status = 'SOLD'
WHERE vin IN ('XW7BF4FK3P0345678', 'XW7BF4FK4P0456789', 'XW7BF4FK7P0789012',
              'XW7BF4FK0P1012345', 'XW7BF4FK6P0678901', 'XW7BF4FK9P0901234');
