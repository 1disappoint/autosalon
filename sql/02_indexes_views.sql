-- =====================================================================
-- V2. Индексы и представления
-- Индексы создаются под конкретные запросы приложения:
--   * фильтрация склада по статусу и модели;
--   * поиск клиента по телефону и фамилии;
--   * отчёты по продажам за период;
--   * журнал аудита по дате.
-- =====================================================================

-- Склад: фильтр «в наличии» + сортировка по цене
CREATE INDEX idx_car_status_price ON car (status, price);

-- Склад: выборка автомобилей конкретной модели
CREATE INDEX idx_car_model ON car (model_id);

-- Поиск клиента по телефону (используется при оформлении сделки)
CREATE INDEX idx_client_phone ON client (phone);

-- Поиск клиента по фамилии (отчёт и поиск в интерфейсе)
CREATE INDEX idx_client_fio ON client (last_name, first_name, middle_name);

-- Отчёты по продажам за период
CREATE INDEX idx_sale_date ON sale (sale_date);

-- Сделки конкретного клиента / сотрудника
CREATE INDEX idx_sale_client ON sale (client_id);
CREATE INDEX idx_sale_employee ON sale (employee_id);

-- Один автомобиль не может быть продан дважды:
-- частичный уникальный индекс (только по завершённым сделкам)
CREATE UNIQUE INDEX uq_sale_completed_car ON sale (car_id) WHERE status = 'COMPLETED';

-- Позиции поставки по документу
CREATE INDEX idx_supply_item_supply ON supply_item (supply_id);

-- Журнал аудита: выборка последних событий
CREATE INDEX idx_audit_changed_at ON audit_log (changed_at DESC);

-- =====================================================================
-- Представления
-- =====================================================================

-- Склад автомобилей с расшифровкой марки и модели
CREATE OR REPLACE VIEW v_car_stock AS
SELECT c.id,
       c.vin,
       b.name AS brand_name,
       m.name AS model_name,
       m.body_type,
       c.color,
       c.production_year,
       c.mileage_km,
       c.price,
       c.status,
       c.arrival_date,
       (CURRENT_DATE - c.arrival_date) AS days_in_stock
FROM car c
         JOIN car_model m ON m.id = c.model_id
         JOIN brand b ON b.id = m.brand_id;

COMMENT ON VIEW v_car_stock IS 'Склад автомобилей с маркой, моделью и сроком нахождения на складе';

-- Сделки с расшифровкой участников
CREATE OR REPLACE VIEW v_sales_full AS
SELECT s.id,
       s.sale_date,
       c.vin,
       b.name || ' ' || m.name                          AS car_title,
       cl.last_name || ' ' || cl.first_name || ' ' ||
       COALESCE(cl.middle_name, '')                     AS client_fio,
       cl.phone                                         AS client_phone,
       e.last_name || ' ' || e.first_name || ' ' ||
       COALESCE(e.middle_name, '')                      AS employee_fio,
       s.price,
       s.payment_type,
       s.status
FROM sale s
         JOIN car c ON c.id = s.car_id
         JOIN car_model m ON m.id = c.model_id
         JOIN brand b ON b.id = m.brand_id
         JOIN client cl ON cl.id = s.client_id
         JOIN employee e ON e.id = s.employee_id;

COMMENT ON VIEW v_sales_full IS 'Сделки с ФИО клиента, сотрудника и наименованием автомобиля';
