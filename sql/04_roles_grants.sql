-- =====================================================================
-- V4. Разграничение прав доступа на уровне СУБД
-- Роли: autosalon_admin, autosalon_manager, autosalon_guest
-- =====================================================================

-- Роли создаются без права входа (NOLOGIN): они используются как
-- групповые роли, а конкретные учётные записи получают их через GRANT.
DO
$$
    BEGIN
        IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'autosalon_admin') THEN
            CREATE ROLE autosalon_admin NOLOGIN;
        END IF;
        IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'autosalon_manager') THEN
            CREATE ROLE autosalon_manager NOLOGIN;
        END IF;
        IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'autosalon_guest') THEN
            CREATE ROLE autosalon_guest NOLOGIN;
        END IF;
    END
$$;

COMMENT ON ROLE autosalon_admin IS 'Администратор БД: полный доступ ко всем объектам';
COMMENT ON ROLE autosalon_manager IS 'Менеджер: работа с операционными данными, без удаления и без аудита';
COMMENT ON ROLE autosalon_guest IS 'Гость: только просмотр справочников и представлений';

-- Отзываем права по умолчанию у всех пользователей
REVOKE ALL ON ALL TABLES IN SCHEMA public FROM PUBLIC;
REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM PUBLIC;

-- ------------------------- Администратор -----------------------------
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO autosalon_admin;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO autosalon_admin;
GRANT EXECUTE ON ALL FUNCTIONS IN SCHEMA public TO autosalon_admin;

-- --------------------------- Менеджер --------------------------------
GRANT SELECT, INSERT, UPDATE ON brand, car_model, supplier, car, client, employee,
    supply, supply_item, sale TO autosalon_manager;
GRANT SELECT ON audit_log TO autosalon_manager;
GRANT SELECT ON v_car_stock, v_sales_full TO autosalon_manager;
GRANT USAGE ON ALL SEQUENCES IN SCHEMA public TO autosalon_manager;
GRANT EXECUTE ON FUNCTION sp_register_sale(BIGINT, BIGINT, BIGINT, NUMERIC, VARCHAR) TO autosalon_manager;
GRANT EXECUTE ON FUNCTION sp_cancel_sale(BIGINT) TO autosalon_manager;

-- Менеджер не может удалять данные и изменять журнал аудита
REVOKE DELETE ON brand, car_model, supplier, car, client, employee,
    supply, supply_item, sale FROM autosalon_manager;
REVOKE UPDATE, DELETE ON audit_log FROM autosalon_manager;

-- ----------------------------- Гость ---------------------------------
GRANT SELECT ON v_car_stock, v_sales_full TO autosalon_guest;
GRANT SELECT ON brand, car_model TO autosalon_guest;

-- Гость не должен видеть персональные данные клиентов и суммы закупки
REVOKE SELECT ON client, employee, app_user, supply, supply_item FROM autosalon_guest;
