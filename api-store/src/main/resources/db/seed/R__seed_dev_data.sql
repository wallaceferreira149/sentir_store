-- Limpa dados anteriores (compatível com H2)
SET REFERENTIAL_INTEGRITY FALSE;
TRUNCATE TABLE purchase_orders_orders RESTART IDENTITY;
TRUNCATE TABLE inbound_shipments RESTART IDENTITY;
TRUNCATE TABLE purchase_orders RESTART IDENTITY;
TRUNCATE TABLE customer_order_payments RESTART IDENTITY;
TRUNCATE TABLE customer_orders_items RESTART IDENTITY;
TRUNCATE TABLE customer_orders RESTART IDENTITY;
TRUNCATE TABLE customer_address RESTART IDENTITY;
TRUNCATE TABLE customers RESTART IDENTITY;
TRUNCATE TABLE product_color_options;
TRUNCATE TABLE product_size_options;
TRUNCATE TABLE products RESTART IDENTITY;
TRUNCATE TABLE catalogs RESTART IDENTITY;
TRUNCATE TABLE sales_representatives RESTART IDENTITY;
TRUNCATE TABLE manufactures RESTART IDENTITY;
TRUNCATE TABLE product_categories RESTART IDENTITY;
TRUNCATE TABLE color_options RESTART IDENTITY;
TRUNCATE TABLE size_options RESTART IDENTITY;
TRUNCATE TABLE users RESTART IDENTITY;
TRUNCATE TABLE stores RESTART IDENTITY;
SET REFERENTIAL_INTEGRITY TRUE;

-- 1. Lojas (stores)
INSERT INTO stores (id, name, cnpj, phone, pix_key, zip_code, state, city, neighborhood, street, number, complement, last_order_number)
VALUES
    (1, 'Moda Carioca Atacado', '12345678000199', '21999991111', '12345678000199', '20040002', 'RJ', 'Rio de Janeiro', 'Centro', 'Av. Rio Branco', '156', 'Sala 402', 1035);

-- 2. Usuários (users) - Senha padrão BCrypt: "123456"
INSERT INTO users (id, store_id, name, email, password_hash, role, must_change_password, is_active)
VALUES
    (1, NULL, 'Admin Plataforma', 'admin@sistema.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PLATAFORM_ADMIN', false, true),
    (2, 1, 'Mariana Silva (Dona)', 'mariana@modacarioca.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STORE_OWNER', false, true),
    (3, 1, 'Lucas Vendedor', 'lucas@modacarioca.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STORE_STAFF', false, true),
    (4, 1, 'Camila Vendedora', 'camila@modacarioca.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STORE_STAFF', false, true);

-- 3. Opções de Cor (color_options)
INSERT INTO color_options (id, store_id, label, slug, sort_order, is_active)
VALUES
    (1, 1, 'Preto', 'preto', 1, true),
    (2, 1, 'Branco Off-White', 'branco-off-white', 2, true),
    (3, 1, 'Azul Marinho', 'azul-marinho', 3, true),
    (4, 1, 'Verde Oliva', 'verde-oliva', 4, true),
    (5, 1, 'Terracota', 'terracota', 5, true),
    (6, 1, 'Bege Areia', 'bege-areia', 6, false);

-- 4. Opções de Tamanho (size_options)
INSERT INTO size_options (id, store_id, label, slug, sort_order, is_active)
VALUES
    (1, 1, 'PP', 'pp', 1, true),
    (2, 1, 'P', 'p', 2, true),
    (3, 1, 'M', 'm', 3, true),
    (4, 1, 'G', 'g', 4, true),
    (5, 1, 'GG', 'gg', 5, true);

-- 5. Categorias de Produto (product_categories)
INSERT INTO product_categories (id, store_id, name, slug, is_active)
VALUES
    (1, 1, 'Vestidos', 'vestidos', true),
    (2, 1, 'Blusas', 'blusas', true),
    (3, 1, 'Calças', 'calcas', true),
    (4, 1, 'Saias', 'saias', true),
    (5, 1, 'Conjuntos', 'conjuntos', true);

-- 6. Fabricantes (manufactures)
INSERT INTO manufactures (id, store_id, name, contact_name, contact_phone, email, default_minimum_pieces, active)
VALUES
    (1, 1, 'Confecções Petrópolis Ltda', 'Carlos Mendes', '24988882222', 'contato@confeccoespetropolis.com', 12, true),
    (2, 1, 'Malharia Nova Friburgo', 'Renata Souza', '22988883333', 'vendas@malharianf.com', 20, true),
    (3, 1, 'Ateliê São Cristóvão', 'Roberto Lima', '21988884444', 'roberto@ateliesc.com', 6, true);

-- 7. Representantes Comerciais (sales_representatives)
INSERT INTO sales_representatives (id, store_id, manufactures_id, name, phone, is_active)
VALUES
    (1, 1, 1, 'Fernanda Rocha', '24977773333', true),
    (2, 1, 2, 'Diego Almeida', '22977774444', true),
    (3, 1, 3, 'Patrícia Gomes', '21977775555', false);

-- 8. Catálogos (catalogs)
INSERT INTO catalogs (id, manufacturer_id, store_id, name, status, confirmation_deadline_hours, minimum_pieces, payment_deadline_hours, stock_deadline_hours, validity_start, validity_end)
VALUES
    (1, 1, 1, 'Coleção Verão 2027', 'PUBLISHED', 48, 12, 72, 120, '2026-12-01', '2027-03-31'),
    (2, 2, 1, 'Linha Básica & Tricô 2027', 'PUBLISHED', 24, 20, 48, 96, '2026-12-10', '2027-04-30'),
    (3, 3, 1, 'Cápsula Festa & Linho', 'DRAFT', 72, 6, 72, 168, '2027-01-15', '2027-05-15'),
    (4, 1, 1, 'Primavera 2026 (Encerrado)', 'CLOSED', 48, 12, 72, 120, '2026-08-01', '2026-11-30');

-- 9. 50 Produtos variados (products)
INSERT INTO products (id, catalog_id, category_id, created_by_id, code, name, cost_in_cents, commission_percent, photo_key, notes, is_active)
SELECT
    t.x AS id,
    MOD(t.x - 1, 4) + 1 AS catalog_id,
    MOD(t.x - 1, 5) + 1 AS category_id,
    CASE WHEN MOD(t.x, 2) = 0 THEN 2 ELSE 3 END AS created_by_id,
    'PROD-' || LPAD(CAST(t.x AS VARCHAR), 3, '0') AS code,
    CASE MOD(t.x - 1, 5)
        WHEN 0 THEN 'Vestido Midi'
        WHEN 1 THEN 'Blusa Cropped'
        WHEN 2 THEN 'Calça Pantalona'
        WHEN 3 THEN 'Saia Envelope'
        ELSE 'Conjunto Alfaiataria'
    END || ' ' ||
    CASE MOD(t.x - 1, 6)
        WHEN 0 THEN 'Linho'
        WHEN 1 THEN 'Viscose'
        WHEN 2 THEN 'Crepe'
        WHEN 3 THEN 'Malha Canelada'
        WHEN 4 THEN 'Algodão Premium'
        ELSE 'Seda Mista'
    END || ' #' || t.x AS name,
    2500 + (t.x * 150) AS cost_in_cents,
    CASE MOD(t.x - 1, 4)
        WHEN 0 THEN 8.00
        WHEN 1 THEN 10.00
        WHEN 2 THEN 12.50
        ELSE 15.00
    END AS commission_percent,
    'products/prod-' || LPAD(CAST(t.x AS VARCHAR), 3, '0') || '.jpg' AS photo_key,
    CASE WHEN MOD(t.x, 4) = 0 THEN 'Peça com alta procura no atacado' ELSE NULL END AS notes,
    (MOD(t.x, 10) <> 0) AS is_active
FROM SYSTEM_RANGE(1, 50) AS t(x);


-- 10. Grade de Cores e Tamanhos dos Produtos
INSERT INTO product_color_options (product_id, color_option_id)
SELECT p.id, c.id
FROM products p
CROSS JOIN color_options c
WHERE c.id <= 5 AND MOD(p.id + c.id, 2) = 0;

INSERT INTO product_size_options (product_id, size_option_id)
SELECT p.id, s.id
FROM products p
CROSS JOIN size_options s
WHERE NOT (MOD(p.id, 3) = 0 AND s.id IN (1, 5));

-- 11. 15 Clientes (customers)
INSERT INTO customers (id, store_id, name, phone, email, pix_key, access_code, is_active)
SELECT
    t.x AS id,
    1 AS store_id,
    CASE t.x
        WHEN 1 THEN 'Boutique Copacabana'
        WHEN 2 THEN 'Estilo Ipanema Multimarcas'
        WHEN 3 THEN 'Loja Leblon Chic'
        WHEN 4 THEN 'Atacado Madureira'
        WHEN 5 THEN 'Moda Barra Shopping'
        WHEN 6 THEN 'Vitrine Tijuca'
        WHEN 7 THEN 'Espaço Niterói Fashion'
        WHEN 8 THEN 'Closet Botafogo'
        WHEN 9 THEN 'Charme Flamengo'
        WHEN 10 THEN 'Tendência Méier'
        WHEN 11 THEN 'Studio Laranjeiras'
        WHEN 12 THEN 'Bella Gávea'
        WHEN 13 THEN 'Vogue Recreio'
        WHEN 14 THEN 'Império Jacarepaguá'
        ELSE 'Luz Búzios Store'
    END AS name,
    '219' || LPAD(CAST(80000000 + t.x * 1111 AS VARCHAR), 8, '0') AS phone,
    'contato' || t.x || '@lojaatacado.com.br' AS email,
    CASE WHEN MOD(t.x, 3) = 0 THEN '219' || LPAD(CAST(80000000 + t.x * 1111 AS VARCHAR), 8, '0') ELSE NULL END AS pix_key,
    'ACESSO' || LPAD(CAST(t.x AS VARCHAR), 3, '0') AS access_code,
    (t.x <> 15) AS is_active
FROM SYSTEM_RANGE(1, 15) AS t(x);

-- 12. Endereços dos 15 Clientes (customer_address)
INSERT INTO customer_address (id, customer_id, zip_code, state, city, neighborhood, street, number, complement, is_default)
SELECT
    t.x AS id,
    t.x AS customer_id,
    '220' || LPAD(CAST(10000 + t.x * 123 AS VARCHAR), 5, '0') AS zip_code,
    CASE MOD(t.x - 1, 5)
        WHEN 0 THEN 'RJ'
        WHEN 1 THEN 'SP'
        WHEN 2 THEN 'MG'
        WHEN 3 THEN 'ES'
        ELSE 'BA'
    END AS state,
    CASE MOD(t.x - 1, 5)
        WHEN 0 THEN 'Rio de Janeiro'
        WHEN 1 THEN 'São Paulo'
        WHEN 2 THEN 'Belo Horizonte'
        WHEN 3 THEN 'Vitória'
        ELSE 'Salvador'
    END AS city,
    'Centro Comercial' AS neighborhood,
    'Av. Principal ' || t.x AS street,
    CAST(100 + t.x * 10 AS VARCHAR) AS number,
    CASE WHEN MOD(t.x, 2) = 0 THEN 'Loja ' || t.x ELSE NULL END AS complement,
    true AS is_default
FROM SYSTEM_RANGE(1, 15) AS t(x);

-- 13. 35 Pedidos de Clientes (customer_orders)
INSERT INTO customer_orders (id, store_id, customer_id, user_id, code, payment_status, channel, notes, order_at, created_at)
SELECT
    t.x AS id,
    1 AS store_id,
    MOD(t.x - 1, 14) + 1 AS customer_id,
    CASE WHEN MOD(t.x, 2) = 0 THEN 3 ELSE 4 END AS user_id,
    'PED-' || (1000 + t.x) AS code,
    CASE MOD(t.x - 1, 4)
        WHEN 0 THEN 'NOT_DUE'
        WHEN 1 THEN 'PENDING'
        WHEN 2 THEN 'PARTIAL'
        ELSE 'SETTLED'
    END AS payment_status,
    CASE WHEN MOD(t.x, 3) = 0 THEN 'ECOMMERCE' ELSE 'WHATSAPP' END AS channel,
    CASE WHEN MOD(t.x, 5) = 0 THEN 'Conferir disponibilidade antes de faturar' ELSE NULL END AS notes,
    DATEADD('DAY', -(36 - t.x), CURRENT_TIMESTAMP) AS order_at,
    DATEADD('DAY', -(36 - t.x), CURRENT_TIMESTAMP) AS created_at
FROM SYSTEM_RANGE(1, 35) AS t(x);

-- 14. Itens dos Pedidos (customer_orders_items)
INSERT INTO customer_orders_items (
    id, order_id, product_id, color_option_id, size_option_id, created_by_id,
    product_code, size, color, quantity, unit_cost_cents, unit_price_cents,
    discount_cents, freight_share_cents, total_price_cents, commission_percent,
    order_status, notes, order_at, confirmed_at, created_at
)
SELECT
    ROW_NUMBER() OVER () AS id,
    o.id AS order_id,
    p.id AS product_id,
    c.id AS color_option_id,
    s.id AS size_option_id,
    o.user_id AS created_by_id,
    p.code AS product_code,
    s.label AS size,
    c.label AS color,
    (2 + MOD(o.id + idx.x, 6)) AS quantity,
    p.cost_in_cents AS unit_cost_cents,
    CAST(p.cost_in_cents * 1.8 AS BIGINT) AS unit_price_cents,
    CASE WHEN MOD(o.id + idx.x, 4) = 0 THEN 500 ELSE 0 END AS discount_cents,
    1000 AS freight_share_cents,
    ((2 + MOD(o.id + idx.x, 6)) * CAST(p.cost_in_cents * 1.8 AS BIGINT))
        - (CASE WHEN MOD(o.id + idx.x, 4) = 0 THEN 500 ELSE 0 END)
        + 1000 AS total_price_cents,
    p.commission_percent AS commission_percent,
    CASE MOD(o.id + idx.x - 1, 9)
        WHEN 0 THEN 'DRAFT'
        WHEN 1 THEN 'CONFIRMED'
        WHEN 2 THEN 'ORDERED'
        WHEN 3 THEN 'SHIPPED'
        WHEN 4 THEN 'RECEIVED'
        WHEN 5 THEN 'READY_TO_DELIVERY'
        WHEN 6 THEN 'DELIVERED'
        WHEN 7 THEN 'CANCELLED'
        ELSE 'RETURNED'
    END AS order_status,
    CASE WHEN idx.x = 1 AND MOD(o.id, 6) = 0 THEN 'Cliente pediu troca de cor se faltar' ELSE NULL END AS notes,
    o.order_at AS order_at,
    CASE WHEN MOD(o.id + idx.x, 9) <> 1 THEN DATEADD('HOUR', 4, o.order_at) ELSE NULL END AS confirmed_at,
    o.created_at AS created_at
FROM customer_orders o
CROSS JOIN SYSTEM_RANGE(1, 3) AS idx(x)
JOIN products p ON p.id = (MOD(o.id * 3 + idx.x - 1, 45) + 1)
JOIN color_options c ON c.id = (MOD(o.id + idx.x - 1, 5) + 1)
JOIN size_options s ON s.id = (MOD(o.id + idx.x - 1, 5) + 1)
WHERE NOT (MOD(o.id, 2) = 0 AND idx.x = 3);

-- 15. Pagamentos dos Pedidos (customer_order_payments)
INSERT INTO customer_order_payments (id, order_id, registered_by_id, amount_cents, method, note, paid_at, created_at)
SELECT
ROW_NUMBER() OVER () AS id,
o.id AS order_id,
2 AS registered_by_id,
CASE
WHEN o.payment_status = 'SETTLED' THEN totals.order_total
ELSE (totals.order_total / 2)
END AS amount_cents,
CASE MOD(o.id - 1, 4)
WHEN 0 THEN 'PIX'
WHEN 1 THEN 'CREDIT_CARD'
WHEN 2 THEN 'CASH'
ELSE 'OTHER'
END AS method,
CASE
WHEN o.payment_status = 'SETTLED' THEN 'Pagamento integral confirmado'
ELSE 'Sinal de 50% registrado'
END AS note,
DATEADD('HOUR', 6, o.order_at) AS paid_at,
DATEADD('HOUR', 6, o.order_at) AS created_at
FROM customer_orders o
JOIN (
SELECT order_id, SUM(total_price_cents) AS order_total
FROM customer_orders_items
GROUP BY order_id
) totals ON totals.order_id = o.id
WHERE o.payment_status IN ('PARTIAL', 'SETTLED');
-- 16. Pedidos de Compra ao Fabricante (purchase_orders)
INSERT INTO purchase_orders (id, catalog_id, manufacturer_id, fiscal_invoice, fiscal_invoice_max, total_cost_cents, paid_at)
VALUES
(1, 1, 1, 'NFE-00098765', 100, 145000, DATEADD('DAY', -10, CURRENT_TIMESTAMP)),
(2, 2, 2, 'NFE-00098766', 100, 98000, DATEADD('DAY', -5, CURRENT_TIMESTAMP)),
(3, 1, 1, NULL, 100, 62000, NULL);
-- 17. Vínculo Pedido de Compra <-> Pedido do Cliente (purchase_orders_orders)
INSERT INTO purchase_orders_orders (purchase_order_id, orders_id)
SELECT
    MOD(t.x - 1, 3) + 1 AS purchase_order_id,
    t.x AS orders_id
FROM SYSTEM_RANGE(1, 15) AS t(x);
-- 18. Remessas de Entrada (inbound_shipments)
INSERT INTO inbound_shipments (id, purchase_order_id, carrier, carrier_max, tracking_code, tracking_code_max, cents, notes, note_max, shipped_at, recieved_at)
VALUES
(1, 1, 'Jadlog', 80, 'JD123456789BR', 60, 4500, 'Entregue na recepção', 60, DATEADD('DAY', -8, CURRENT_TIMESTAMP), DATEADD('DAY', -6, CURRENT_TIMESTAMP)),
(2, 2, 'Correios SEDEX', 80, 'SX987654321BR', 60, 3200, 'Em trânsito', 60, DATEADD('DAY', -3, CURRENT_TIMESTAMP), NULL);
-- 19. Reinicia o auto-incremento do H2 para evitar conflito de IDs nos próximos INSERTs
ALTER TABLE stores ALTER COLUMN id RESTART WITH 10;
ALTER TABLE users ALTER COLUMN id RESTART WITH 10;
ALTER TABLE color_options ALTER COLUMN id RESTART WITH 10;
ALTER TABLE size_options ALTER COLUMN id RESTART WITH 10;
ALTER TABLE product_categories ALTER COLUMN id RESTART WITH 10;
ALTER TABLE manufactures ALTER COLUMN id RESTART WITH 10;
ALTER TABLE sales_representatives ALTER COLUMN id RESTART WITH 10;
ALTER TABLE catalogs ALTER COLUMN id RESTART WITH 10;
ALTER TABLE products ALTER COLUMN id RESTART WITH 100;
ALTER TABLE customers ALTER COLUMN id RESTART WITH 50;
ALTER TABLE customer_address ALTER COLUMN id RESTART WITH 50;
ALTER TABLE customer_orders ALTER COLUMN id RESTART WITH 100;
ALTER TABLE customer_orders_items ALTER COLUMN id RESTART WITH 200;
ALTER TABLE customer_order_payments ALTER COLUMN id RESTART WITH 100;
ALTER TABLE purchase_orders ALTER COLUMN id RESTART WITH 10;
ALTER TABLE inbound_shipments ALTER COLUMN id RESTART WITH 10;
