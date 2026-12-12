-- =====================================================================
-- 06. Комплекс запросов к базе данных автосалона
-- Используется в отчётности, интерфейсе и при тестировании.
-- =====================================================================

-- 1. Автомобили в наличии с расшифровкой марки и модели
SELECT c.id,
       c.vin,
       b.name AS brand,
       m.name AS model,
       c.production_year,
       c.price,
       c.arrival_date,
       CURRENT_DATE - c.arrival_date AS days_in_stock
FROM car c
         JOIN car_model m ON m.id = c.model_id
         JOIN brand b ON b.id = m.brand_id
WHERE c.status = 'IN_STOCK'
ORDER BY c.price DESC;

-- 2. Продажи по дням за период (отчёт «Продажи по дням»)
SELECT sale_date,
       COUNT(*)    AS deals,
       SUM(price)  AS revenue
FROM sale
WHERE status = 'COMPLETED'
  AND sale_date BETWEEN DATE '2026-12-01' AND DATE '2026-12-31'
GROUP BY sale_date
ORDER BY sale_date;

-- 3. Продажи по моделям за период (отчёт «Продажи по моделям»)
SELECT b.name AS brand,
       m.name AS model,
       COUNT(*)   AS deals,
       SUM(s.price) AS revenue
FROM sale s
         JOIN car c ON c.id = s.car_id
         JOIN car_model m ON m.id = c.model_id
         JOIN brand b ON b.id = m.brand_id
WHERE s.status = 'COMPLETED'
  AND s.sale_date BETWEEN DATE '2026-12-01' AND DATE '2026-12-31'
GROUP BY b.name, m.name
ORDER BY deals DESC, revenue DESC;

-- 4. Состояние склада: количество и стоимость по статусам
SELECT status,
       COUNT(*)            AS cars,
       COALESCE(SUM(price), 0) AS total_price
FROM car
GROUP BY status
ORDER BY status;

-- 5. Клиенты и сумма их покупок (LEFT JOIN + агрегация)
SELECT cl.id,
       cl.last_name || ' ' || cl.first_name || ' ' || COALESCE(cl.middle_name, '') AS client_fio,
       cl.phone,
       COUNT(s.id)             AS deals,
       COALESCE(SUM(s.price), 0) AS total_amount
FROM client cl
         LEFT JOIN sale s ON s.client_id = cl.id AND s.status = 'COMPLETED'
GROUP BY cl.id, cl.last_name, cl.first_name, cl.middle_name, cl.phone
ORDER BY total_amount DESC;

-- 6. Автомобили, находящиеся на складе более 60 дней (залежавшийся склад)
SELECT vin,
       brand_name,
       model_name,
       price,
       days_in_stock
FROM v_car_stock
WHERE status = 'IN_STOCK'
  AND days_in_stock > 60
ORDER BY days_in_stock DESC;

-- 7. Сотрудники — лидеры по выручке
SELECT e.last_name || ' ' || e.first_name || ' ' || COALESCE(e.middle_name, '') AS employee_fio,
       e.position,
       COUNT(s.id)   AS deals,
       SUM(s.price)  AS revenue
FROM employee e
         JOIN sale s ON s.employee_id = e.id AND s.status = 'COMPLETED'
GROUP BY e.id, e.last_name, e.first_name, e.middle_name, e.position
ORDER BY revenue DESC;

-- 8. Проверка использования индекса при выборке склада
EXPLAIN ANALYZE
SELECT *
FROM car
WHERE status = 'IN_STOCK'
ORDER BY price;

-- 9. Проверка разграничения прав: роль «гость» не должна видеть клиентов
-- SET ROLE autosalon_guest;
-- SELECT * FROM client;          -- ожидается ошибка доступа
-- SELECT * FROM v_car_stock;     -- доступно
-- RESET ROLE;

-- 10. Проверка разграничения прав: менеджер не может удалять данные
-- SET ROLE autosalon_manager;
-- DELETE FROM car WHERE id = 1;  -- ожидается ошибка доступа
-- RESET ROLE;
