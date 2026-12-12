-- =====================================================================
-- V3. Хранимые процедуры (функции) и триггеры
-- =====================================================================

-- ---------------------------------------------------------------------
-- Процедура оформления сделки.
-- Проверяет доступность автомобиля, создаёт сделку и переводит
-- автомобиль в статус SOLD. Возвращает идентификатор сделки.
-- ---------------------------------------------------------------------
CREATE OR REPLACE FUNCTION sp_register_sale(
    p_car_id    BIGINT,
    p_client_id BIGINT,
    p_employee_id BIGINT,
    p_price     NUMERIC,
    p_payment   VARCHAR
) RETURNS BIGINT AS
$$
DECLARE
    v_status  VARCHAR(20);
    v_sale_id BIGINT;
BEGIN
    -- Блокируем строку автомобиля, чтобы исключить одновременную продажу
    SELECT status INTO v_status FROM car WHERE id = p_car_id FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Автомобиль с идентификатором % не найден', p_car_id
            USING ERRCODE = 'P0002';
    END IF;

    IF v_status NOT IN ('IN_STOCK', 'RESERVED') THEN
        RAISE EXCEPTION 'Автомобиль % недоступен для продажи (текущий статус: %)', p_car_id, v_status
            USING ERRCODE = 'P0001';
    END IF;

    IF p_price IS NULL OR p_price <= 0 THEN
        RAISE EXCEPTION 'Цена сделки должна быть положительной'
            USING ERRCODE = 'P0001';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM client WHERE id = p_client_id) THEN
        RAISE EXCEPTION 'Клиент с идентификатором % не найден', p_client_id
            USING ERRCODE = 'P0002';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM employee WHERE id = p_employee_id) THEN
        RAISE EXCEPTION 'Сотрудник с идентификатором % не найден', p_employee_id
            USING ERRCODE = 'P0002';
    END IF;

    INSERT INTO sale (car_id, client_id, employee_id, sale_date, price, payment_type, status)
    VALUES (p_car_id, p_client_id, p_employee_id, CURRENT_DATE, p_price, p_payment, 'COMPLETED')
    RETURNING id INTO v_sale_id;

    UPDATE car SET status = 'SOLD' WHERE id = p_car_id;

    RETURN v_sale_id;
END;
$$ LANGUAGE plpgsql;

COMMENT ON FUNCTION sp_register_sale(BIGINT, BIGINT, BIGINT, NUMERIC, VARCHAR)
    IS 'Оформление сделки купли-продажи автомобиля';

-- ---------------------------------------------------------------------
-- Процедура отмены сделки: сделка помечается отменённой,
-- автомобиль возвращается в наличие.
-- ---------------------------------------------------------------------
CREATE OR REPLACE FUNCTION sp_cancel_sale(p_sale_id BIGINT) RETURNS VOID AS
$$
DECLARE
    v_car_id BIGINT;
    v_status VARCHAR(20);
BEGIN
    SELECT car_id, status INTO v_car_id, v_status FROM sale WHERE id = p_sale_id FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Сделка с идентификатором % не найдена', p_sale_id
            USING ERRCODE = 'P0002';
    END IF;

    IF v_status <> 'COMPLETED' THEN
        RAISE EXCEPTION 'Сделка % уже отменена', p_sale_id
            USING ERRCODE = 'P0001';
    END IF;

    UPDATE sale SET status = 'CANCELED' WHERE id = p_sale_id;
    UPDATE car SET status = 'IN_STOCK' WHERE id = v_car_id;
END;
$$ LANGUAGE plpgsql;

COMMENT ON FUNCTION sp_cancel_sale(BIGINT) IS 'Отмена сделки и возврат автомобиля в наличие';

-- ---------------------------------------------------------------------
-- Триггер аудита изменения статуса автомобиля.
-- Пишет в audit_log старое и новое значение статуса.
-- ---------------------------------------------------------------------
CREATE OR REPLACE FUNCTION trg_fn_car_status_audit() RETURNS TRIGGER AS
$$
BEGIN
    IF NEW.status IS DISTINCT FROM OLD.status THEN
        INSERT INTO audit_log (table_name, operation, record_id, old_value, new_value, changed_by)
        VALUES ('car',
                TG_OP,
                NEW.id,
                OLD.status,
                NEW.status,
                COALESCE(current_setting('autosalon.current_user', true), current_user));
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_car_status_audit
    AFTER UPDATE OF status
    ON car
    FOR EACH ROW
EXECUTE FUNCTION trg_fn_car_status_audit();

-- ---------------------------------------------------------------------
-- Триггер проверки сделки перед вставкой.
-- Дублирует бизнес-правило на уровне БД: проданный или списанный
-- автомобиль нельзя продать повторно.
-- ---------------------------------------------------------------------
CREATE OR REPLACE FUNCTION trg_fn_sale_validate() RETURNS TRIGGER AS
$$
DECLARE
    v_status VARCHAR(20);
BEGIN
    SELECT status INTO v_status FROM car WHERE id = NEW.car_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Автомобиль с идентификатором % не найден', NEW.car_id
            USING ERRCODE = 'P0002';
    END IF;

    IF v_status NOT IN ('IN_STOCK', 'RESERVED') THEN
        RAISE EXCEPTION 'Нельзя оформить сделку: автомобиль % имеет статус %', NEW.car_id, v_status
            USING ERRCODE = 'P0001';
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_sale_validate
    BEFORE INSERT
    ON sale
    FOR EACH ROW
EXECUTE FUNCTION trg_fn_sale_validate();

-- ---------------------------------------------------------------------
-- Триггер пересчёта суммы документа поставки
-- при изменении позиций поставки.
-- ---------------------------------------------------------------------
CREATE OR REPLACE FUNCTION trg_fn_supply_item_recalc() RETURNS TRIGGER AS
$$
DECLARE
    v_supply_id BIGINT;
BEGIN
    IF TG_OP = 'DELETE' THEN
        v_supply_id := OLD.supply_id;
    ELSE
        v_supply_id := NEW.supply_id;
    END IF;

    UPDATE supply
    SET total_amount = COALESCE((SELECT SUM(purchase_price) FROM supply_item WHERE supply_id = v_supply_id), 0)
    WHERE id = v_supply_id;

    RETURN COALESCE(NEW, OLD);
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_supply_item_recalc
    AFTER INSERT OR UPDATE OR DELETE
    ON supply_item
    FOR EACH ROW
EXECUTE FUNCTION trg_fn_supply_item_recalc();

-- ---------------------------------------------------------------------
-- Триггер аудита создания сделки.
-- ---------------------------------------------------------------------
CREATE OR REPLACE FUNCTION trg_fn_sale_audit() RETURNS TRIGGER AS
$$
BEGIN
    INSERT INTO audit_log (table_name, operation, record_id, old_value, new_value, changed_by)
    VALUES ('sale',
            TG_OP,
            NEW.id,
            NULL,
            'price=' || NEW.price || ', status=' || NEW.status,
            COALESCE(current_setting('autosalon.current_user', true), current_user));
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_sale_audit
    AFTER INSERT
    ON sale
    FOR EACH ROW
EXECUTE FUNCTION trg_fn_sale_audit();
