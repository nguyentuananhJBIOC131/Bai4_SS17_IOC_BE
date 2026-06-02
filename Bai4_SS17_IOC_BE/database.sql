CREATE TABLE products (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(10,2) NOT NULL
);

CREATE TABLE customers (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE
);

CREATE TABLE orders (
    id SERIAL PRIMARY KEY,
    customer_id INT REFERENCES customers(id),
    order_date DATE NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL
);


CREATE OR REPLACE FUNCTION add_product_func(p_name VARCHAR, p_price DECIMAL)
RETURNS BOOLEAN LANGUAGE plpgsql AS $$
BEGIN
    IF EXISTS (SELECT 1 FROM products WHERE name = p_name) THEN
        RETURN FALSE; -- Đã tồn tại
    ELSE
        INSERT INTO products (name, price) VALUES (p_name, p_price);
        RETURN TRUE; -- Thành công
    END IF;
END;
$$;

CREATE OR REPLACE FUNCTION add_customer_func(p_name VARCHAR, p_email VARCHAR)
RETURNS BOOLEAN LANGUAGE plpgsql AS $$
BEGIN
    IF EXISTS (SELECT 1 FROM customers WHERE email = p_email) THEN
        RETURN FALSE;
    ELSE
        INSERT INTO customers (name, email) VALUES (p_name, p_email);
        RETURN TRUE;
    END IF;
END;
$$;

CREATE OR REPLACE FUNCTION update_customer_func(p_id INT, p_name VARCHAR, p_email VARCHAR)
RETURNS BOOLEAN LANGUAGE plpgsql AS $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM customers WHERE id = p_id) THEN
        RETURN FALSE;
    ELSE
        UPDATE customers SET name = p_name, email = p_email WHERE id = p_id;
        RETURN TRUE;
    END IF;
END;
$$;

CREATE OR REPLACE FUNCTION get_product_price(p_id INT)
RETURNS DECIMAL LANGUAGE plpgsql AS $$
DECLARE v_price DECIMAL;
BEGIN
    SELECT price INTO v_price FROM products WHERE id = p_id;
    RETURN v_price; -- Trả về NULL nếu không tìm thấy sản phẩm
END;
$$;

CREATE OR REPLACE FUNCTION create_order_func(p_cus_id INT, p_date DATE, p_total DECIMAL)
RETURNS BOOLEAN LANGUAGE plpgsql AS $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM customers WHERE id = p_cus_id) THEN
        RETURN FALSE; 
    ELSE
        INSERT INTO orders (customer_id, order_date, total_amount) VALUES (p_cus_id, p_date, p_total);
        RETURN TRUE;
    END IF;
END;
$$;

CREATE OR REPLACE FUNCTION list_all_orders()
RETURNS TABLE(order_id INT, customer_name VARCHAR, order_date DATE, total_amount DECIMAL) LANGUAGE plpgsql AS $$
BEGIN
    RETURN QUERY 
    SELECT o.id, c.name, o.order_date, o.total_amount 
    FROM orders o JOIN customers c ON o.customer_id = c.id ORDER BY o.id;
END;
$$;

CREATE OR REPLACE FUNCTION get_orders_by_customer(p_cus_id INT)
RETURNS TABLE(order_id INT, customer_name VARCHAR, order_date DATE, total_amount DECIMAL) LANGUAGE plpgsql AS $$
BEGIN
    RETURN QUERY 
    SELECT o.id, c.name, o.order_date, o.total_amount 
    FROM orders o JOIN customers c ON o.customer_id = c.id 
    WHERE o.customer_id = p_cus_id ORDER BY o.id;
END;
$$;