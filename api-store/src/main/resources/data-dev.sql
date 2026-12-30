-- Seed de desenvolvimento alinhado às entidades atuais.
-- Compatível com H2 no modo PostgreSQL usado pelo perfil dev.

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
TRUNCATE TABLE catalog_items RESTART IDENTITY;
TRUNCATE TABLE products RESTART IDENTITY;
TRUNCATE TABLE catalogs RESTART IDENTITY;
TRUNCATE TABLE sales_representatives RESTART IDENTITY;
TRUNCATE TABLE manufacturers RESTART IDENTITY;
TRUNCATE TABLE product_categories RESTART IDENTITY;
TRUNCATE TABLE color_options RESTART IDENTITY;
TRUNCATE TABLE size_options RESTART IDENTITY;
TRUNCATE TABLE store_pix_keys;
TRUNCATE TABLE users RESTART IDENTITY;
TRUNCATE TABLE stores RESTART IDENTITY;
SET REFERENTIAL_INTEGRITY TRUE;

-- 1. Loja
INSERT INTO stores (
    id, name, slug, cnpj, email, phone,
    zip_code, state, city, neighborhood, street, number, complement,
    default_pix_key_type, default_pix_key, account_status, trial_ends_at, last_order_number
)
VALUES (
    1, 'Moda Carioca Atacado', 'moda-carioca-atacado', '12345678000195',
    'contato@modacarioca.com', '21999991111',
    '20040002', 'RJ', 'Rio de Janeiro', 'Centro', 'Av. Rio Branco', '156', 'Sala 402',
    'CNPJ', '12345678000195', 'ACTIVE', NULL, 1040
);

INSERT INTO store_pix_keys (store_id, key_type, key_value)
VALUES
    (1, 'CNPJ', '12345678000195'),
    (1, 'EMAIL', 'financeiro@modacarioca.com');

-- 2. Usuários - senha padrão BCrypt: "123456"
INSERT INTO users (id, store_id, name, email, password_hash, role, must_change_password, is_active)
VALUES
    (1, NULL, 'Admin Plataforma', 'admin@sistema.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PLATAFORM_ADMIN', false, true),
    (2, 1, 'Mariana Silva (Dona)', 'mariana@modacarioca.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STORE_OWNER', false, true),
    (3, 1, 'Lucas Vendedor', 'lucas@modacarioca.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STORE_STAFF', false, true),
    (4, 1, 'Camila Vendedora', 'camila@modacarioca.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STORE_STAFF', false, true);

-- 3. Opções de cor
INSERT INTO color_options (id, store_id, label, slug, sort_order, is_active)
VALUES
    (1, 1, 'Preto', 'preto', 1, true),
    (2, 1, 'Branco Off-White', 'branco-off-white', 2, true),
    (3, 1, 'Azul Marinho', 'azul-marinho', 3, true),
    (4, 1, 'Verde Oliva', 'verde-oliva', 4, true),
    (5, 1, 'Terracota', 'terracota', 5, true),
    (6, 1, 'Bege Areia', 'bege-areia', 6, false);

-- 4. Opções de tamanho
INSERT INTO size_options (id, store_id, label, slug, sort_order, is_active)
VALUES
    (1, 1, 'PP', 'pp', 1, true),
    (2, 1, 'P', 'p', 2, true),
    (3, 1, 'M', 'm', 3, true),
    (4, 1, 'G', 'g', 4, true),
    (5, 1, 'GG', 'gg', 5, true);

-- 5. Categorias de produto
INSERT INTO product_categories (id, store_id, name, slug, is_active)
VALUES
    (1, 1, 'Vestidos', 'vestidos', true),
    (2, 1, 'Blusas', 'blusas', true),
    (3, 1, 'Calças', 'calcas', true),
    (4, 1, 'Saias', 'saias', true),
    (5, 1, 'Conjuntos', 'conjuntos', true);

-- 6. Fabricantes
INSERT INTO manufacturers (
    id, store_id, name, slug, legal_name, cnpj, email, website, instagram,
    zip_code, state, city, neighborhood, street, number, complement,
    pix_key_tpe, pix_key, is_active, notes
)
VALUES
    (1, 1, 'Confecções Petrópolis Ltda', 'confeccoes-petropolis', 'CONFECCOES PETROPOLIS LTDA', '11222333000181',
     'contato@confeccoespetropolis.com', 'https://confeccoespetropolis.com', 'confeccoespetropolis',
     '25610000', 'RJ', 'Petrópolis', 'Centro', 'Rua do Imperador', '100', 'Sala 3',
     'EMAIL', 'contato@confeccoespetropolis.com', true, 'Fabricante de vestidos e conjuntos em linho e viscose.'),
    (2, 1, 'Malharia Nova Friburgo', 'malharia-nova-friburgo', 'MALHARIA NOVA FRIBURGO LTDA', '22333444000181',
     'vendas@malharianf.com', 'https://malharianf.com', 'malharianf',
     '28605000', 'RJ', 'Nova Friburgo', 'Olaria', 'Av. Presidente Vargas', '250', 'Galpão 2',
     'EMAIL', 'vendas@malharianf.com', true, 'Malhas caneladas e tricôs com entrega semanal.'),
    (3, 1, 'Ateliê São Cristóvão', 'atelie-sao-cristovao', 'ATELIE SAO CRISTOVAO LTDA', '33444555000181',
     'roberto@ateliesc.com', 'https://ateliesc.com.br', 'ateliesc',
     '20930040', 'RJ', 'Rio de Janeiro', 'São Cristóvão', 'Rua São Luiz Gonzaga', '420', 'Loja',
     'PHONE', '+5521988884444', true, 'Produção própria em pequenos lotes e peças de festa.');

-- 7. Representantes comerciais
INSERT INTO sales_representatives (id, store_id, manufactures_id, name, phone, is_active)
VALUES
    (1, 1, 1, 'Fernanda Rocha', '24977773333', true),
    (2, 1, 2, 'Diego Almeida', '22977774444', true),
    (3, 1, 3, 'Patrícia Gomes', '21977775555', false);

-- 8. Catálogos
INSERT INTO catalogs (
    id, manufacturer_id, store_id, name, status,
    confirmation_deadline_hours, minimum_pieces, payment_deadline_hours, stock_deadline_hours,
    validity_start, validity_end, minimum_order_value, supplier_discount_percent
)
VALUES
    (1, 1, 1, 'Coleção Verão 2027', 'PUBLISHED', 48, 12, 72, 120,
     DATEADD('DAY', -180, CURRENT_DATE), DATEADD('DAY', 60, CURRENT_DATE), 1500.00, 10.00),
    (2, 2, 1, 'Linha Básica & Tricô 2027', 'PUBLISHED', 24, 20, 48, 96,
     DATEADD('DAY', -180, CURRENT_DATE), DATEADD('DAY', 90, CURRENT_DATE), 2000.00, 8.00),
    (3, 3, 1, 'Cápsula Festa & Linho', 'PUBLISHED', 72, 6, 72, 168,
     DATEADD('DAY', -180, CURRENT_DATE), DATEADD('DAY', 75, CURRENT_DATE), 1000.00, 12.00),
    (4, 1, 1, 'Primavera 2026 (Encerrado)', 'CLOSED', 48, 12, 72, 120,
     DATEADD('DAY', -150, CURRENT_DATE), DATEADD('DAY', -30, CURRENT_DATE), 1200.00, 5.00),
    (5, 3, 1, 'Prévia Alto Verão 2027', 'DRAFT', 72, 6, 72, 168,
     DATEADD('DAY', 10, CURRENT_DATE), DATEADD('DAY', 100, CURRENT_DATE), 1800.00, 15.00);

-- 9. Produtos (sem custo/comissão: esses dados ficam em catalog_items)
INSERT INTO products (id, manufacturer_id, category_id, created_by_id, code, name, photo_key, notes, is_active)
SELECT
    t.x AS id,
    CASE WHEN t.x <= 20 THEN 1 WHEN t.x <= 36 THEN 2 ELSE 3 END AS manufacturer_id,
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
    'products/prod-' || LPAD(CAST(t.x AS VARCHAR), 3, '0') || '.jpg' AS photo_key,
    CASE WHEN MOD(t.x, 4) = 0 THEN 'Peça com alta procura no atacado' ELSE NULL END AS notes,
    (MOD(t.x, 10) <> 0) AS is_active
FROM SYSTEM_RANGE(1, 50) AS t(x);

-- 10. Grade de cores e tamanhos dos produtos (somente opções ativas)
INSERT INTO product_color_options (product_id, color_option_id)
SELECT p.id, c.id
FROM products p
CROSS JOIN color_options c
WHERE c.id BETWEEN 1 AND 5;

INSERT INTO product_size_options (product_id, size_option_id)
SELECT p.id, s.id
FROM products p
CROSS JOIN size_options s
WHERE s.id BETWEEN 1 AND 5;

-- 11. Ofertas dos produtos nos catálogos
-- Catálogo 1: produtos do fabricante 1
INSERT INTO catalog_items (id, catalog_id, product_id, cost_in_cents, commission_percent)
SELECT p.id, 1, p.id, 3000 + p.id * 200,
       CASE MOD(p.id, 4) WHEN 1 THEN 18.00 WHEN 2 THEN 20.00 WHEN 3 THEN 22.00 ELSE 25.00 END
FROM products p
WHERE p.manufacturer_id = 1;

-- Catálogo 2: produtos do fabricante 2
INSERT INTO catalog_items (id, catalog_id, product_id, cost_in_cents, commission_percent)
SELECT p.id, 2, p.id, 3000 + p.id * 200,
       CASE MOD(p.id, 4) WHEN 1 THEN 18.00 WHEN 2 THEN 20.00 WHEN 3 THEN 22.00 ELSE 25.00 END
FROM products p
WHERE p.manufacturer_id = 2;

-- Catálogo 3: produtos do fabricante 3
INSERT INTO catalog_items (id, catalog_id, product_id, cost_in_cents, commission_percent)
SELECT p.id, 3, p.id, 3000 + p.id * 200,
       CASE MOD(p.id, 4) WHEN 1 THEN 18.00 WHEN 2 THEN 20.00 WHEN 3 THEN 22.00 ELSE 25.00 END
FROM products p
WHERE p.manufacturer_id = 3;

-- Catálogo 4 (encerrado): histórico de parte dos produtos do fabricante 1
INSERT INTO catalog_items (id, catalog_id, product_id, cost_in_cents, commission_percent)
SELECT 100 + p.id, 4, p.id, 3400 + p.id * 200,
       CASE MOD(p.id, 4) WHEN 1 THEN 18.00 WHEN 2 THEN 20.00 WHEN 3 THEN 22.00 ELSE 25.00 END
FROM products p
WHERE p.manufacturer_id = 1 AND p.id <= 12;

-- Catálogo 5 (rascunho): prévia de produtos do fabricante 3
INSERT INTO catalog_items (id, catalog_id, product_id, cost_in_cents, commission_percent)
SELECT 200 + (p.id - 36), 5, p.id, 2700 + p.id * 200,
       CASE MOD(p.id, 4) WHEN 1 THEN 18.00 WHEN 2 THEN 20.00 WHEN 3 THEN 22.00 ELSE 25.00 END
FROM products p
WHERE p.manufacturer_id = 3 AND p.id <= 44;

-- 12. Clientes
INSERT INTO customers (id, store_id, name, phone, email, pix_key, access_code, is_active)
SELECT
    t.x AS id,
    1 AS store_id,
    CASE t.x
        WHEN 1 THEN 'Maria Silva'
        WHEN 2 THEN 'Ana Paula Oliveira'
        WHEN 3 THEN 'Juliana Costa'
        WHEN 4 THEN 'Fernanda Santos'
        WHEN 5 THEN 'Camila Almeida'
        WHEN 6 THEN 'Beatriz Pereira'
        WHEN 7 THEN 'Larissa Rodrigues'
        WHEN 8 THEN 'Patrícia Ferreira'
        WHEN 9 THEN 'Lucas Martins'
        WHEN 10 THEN 'Rafael Souza'
        WHEN 11 THEN 'Bruno Carvalho'
        WHEN 12 THEN 'Gabriel Ribeiro'
        WHEN 13 THEN 'Mariana Mendes'
        WHEN 14 THEN 'Carla Rocha'
        ELSE 'Diego Barbosa'
    END AS name,
    '219' || LPAD(CAST(80000000 + t.x * 1111 AS VARCHAR), 8, '0') AS phone,
    CASE t.x
        WHEN 1 THEN 'maria.silva@email.com.br'
        WHEN 2 THEN 'ana.oliveira@email.com.br'
        WHEN 3 THEN 'juliana.costa@email.com.br'
        WHEN 4 THEN 'fernanda.santos@email.com.br'
        WHEN 5 THEN 'camila.almeida@email.com.br'
        WHEN 6 THEN 'beatriz.pereira@email.com.br'
        WHEN 7 THEN 'larissa.rodrigues@email.com.br'
        WHEN 8 THEN 'patricia.ferreira@email.com.br'
        WHEN 9 THEN 'lucas.martins@email.com.br'
        WHEN 10 THEN 'rafael.souza@email.com.br'
        WHEN 11 THEN 'bruno.carvalho@email.com.br'
        WHEN 12 THEN 'gabriel.ribeiro@email.com.br'
        WHEN 13 THEN 'mariana.mendes@email.com.br'
        WHEN 14 THEN 'carla.rocha@email.com.br'
        ELSE 'diego.barbosa@email.com.br'
    END AS email,
    CASE WHEN MOD(t.x, 3) = 0 THEN '+55219' || LPAD(CAST(80000000 + t.x * 1111 AS VARCHAR), 8, '0') ELSE NULL END AS pix_key,
    '00000000-0000-0000-0000-' || LPAD(CAST(t.x AS VARCHAR), 12, '0') AS access_code,
    (t.x <> 15) AS is_active
FROM SYSTEM_RANGE(1, 15) AS t(x);

-- 13. Endereços dos clientes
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

-- 14. 40 pedidos de clientes
-- Grupos: 1-8 sem valores faturáveis; 9-16 pendentes; 17-24 parciais;
-- 25-32 quitados; 33-36 mistos; 37-40 finalizados.
-- O payment_status é recalculado ao final, depois de itens e pagamentos.
INSERT INTO customer_orders (id, store_id, customer_id, user_id, code, payment_status, channel, notes, order_at, created_at)
SELECT
    t.x AS id,
    1 AS store_id,
    MOD(t.x - 1, 14) + 1 AS customer_id,
    CASE WHEN MOD(t.x, 2) = 0 THEN 3 ELSE 4 END AS user_id,
    'PED-' || LPAD(CAST(1000 + t.x AS VARCHAR), 5, '0') AS code,
    'NOT_DUE' AS payment_status,
    CASE WHEN MOD(t.x, 3) = 0 THEN 'ECOMMERCE' ELSE 'WHATSAPP' END AS channel,
    CASE
        WHEN MOD(t.x, 5) = 0 THEN 'Conferir disponibilidade antes de faturar'
        WHEN t.x IN (33, 34) THEN 'Cliente aguardando confirmação das peças restantes'
        ELSE NULL
    END AS notes,
    CASE
        WHEN t.x IN (39, 40) THEN DATEADD('DAY', -18, CURRENT_TIMESTAMP)
        ELSE DATEADD('DAY', -(96 - t.x * 2), CURRENT_TIMESTAMP)
    END AS order_at,
    CASE
        WHEN t.x IN (39, 40) THEN DATEADD('DAY', -18, CURRENT_TIMESTAMP)
        ELSE DATEADD('DAY', -(96 - t.x * 2), CURRENT_TIMESTAMP)
    END AS created_at
FROM SYSTEM_RANGE(1, 40) AS t(x);

-- 15. Itens dos pedidos
INSERT INTO customer_orders_items (
    id, order_id, catalog_item_id, color_option_id, size_option_id, created_by_id,
    product_code, size, color, quantity, unit_cost_cents, unit_price_cents,
    discount_cents, freight_share_cents, total_price_cents, commission_percent,
    order_status, notes, order_at, confirmed_at, promised_at, delivered_at, created_at
)
SELECT
    ROW_NUMBER() OVER (ORDER BY b.order_id, b.idx) AS id,
    b.order_id,
    b.catalog_item_id,
    b.color_option_id,
    b.size_option_id,
    b.user_id,
    b.product_code,
    b.size_label,
    b.color_label,
    b.quantity,
    b.unit_cost_cents,
    b.unit_price_cents,
    b.discount_cents,
    CASE WHEN b.order_status IN ('DRAFT', 'CONFIRMED', 'CANCELLED') THEN 0 ELSE 900 + b.idx * 250 END AS freight_share_cents,
    b.unit_price_cents * b.quantity - b.discount_cents AS total_price_cents,
    b.commission_percent,
    b.order_status,
    CASE WHEN b.idx = 1 AND MOD(b.order_id, 6) = 0 THEN 'Cliente pediu troca de cor se faltar' ELSE NULL END AS notes,
    CASE WHEN b.order_status IN ('ORDERED', 'SHIPPED', 'RECEIVED', 'READY_TO_DELIVERY', 'DELIVERED', 'RETURNED')
         THEN DATEADD('DAY', 1, b.order_at) ELSE NULL END AS item_order_at,
    CASE WHEN b.order_status IN ('CONFIRMED', 'ORDERED', 'SHIPPED', 'RECEIVED', 'READY_TO_DELIVERY', 'DELIVERED', 'RETURNED')
         THEN DATEADD('HOUR', 3, b.order_at) ELSE NULL END AS confirmed_at,
    CASE WHEN b.order_status IN ('DRAFT', 'CONFIRMED', 'ORDERED', 'SHIPPED', 'RECEIVED', 'READY_TO_DELIVERY')
         THEN CASE
                  WHEN MOD(b.order_id + b.idx, 5) = 0 THEN NULL
                  WHEN MOD(b.order_id, 3) = 0 THEN DATEADD('DAY', -2 + MOD(b.order_id, 4), CURRENT_TIMESTAMP)
                  WHEN MOD(b.order_id, 3) = 1 THEN DATEADD('DAY', 3 + MOD(b.order_id, 5), CURRENT_TIMESTAMP)
                  ELSE DATEADD('DAY', 6 + MOD(b.order_id, 5), CURRENT_TIMESTAMP)
              END
         ELSE NULL END AS promised_at,
    CASE WHEN b.order_status IN ('DELIVERED', 'RETURNED')
         THEN DATEADD('DAY', 5, b.order_at) ELSE NULL END AS delivered_at,
    b.order_at AS created_at
FROM (
    SELECT
        o.id AS order_id,
        o.user_id AS user_id,
        o.order_at AS order_at,
        idx.x AS idx,
        ci.id AS catalog_item_id,
        c.id AS color_option_id,
        s.id AS size_option_id,
        p.code AS product_code,
        s.label AS size_label,
        c.label AS color_label,
        2 + MOD(o.id * 3 + idx.x, 5) AS quantity,
        (ci.cost_in_cents - CAST(ci.cost_in_cents * cat.supplier_discount_percent / 100 AS BIGINT)) AS unit_cost_cents,
        (ci.cost_in_cents - CAST(ci.cost_in_cents * cat.supplier_discount_percent / 100 AS BIGINT))
            + CAST(ci.cost_in_cents * ci.commission_percent / 100 AS BIGINT) AS unit_price_cents,
        CASE WHEN MOD(o.id + idx.x, 4) = 0
             THEN CAST((ci.cost_in_cents - CAST(ci.cost_in_cents * cat.supplier_discount_percent / 100 AS BIGINT)
                  + CAST(ci.cost_in_cents * ci.commission_percent / 100 AS BIGINT)) * (2 + MOD(o.id * 3 + idx.x, 5)) * 2 / 100 AS BIGINT)
             ELSE 0 END AS discount_cents,
        ci.commission_percent AS commission_percent,
        CASE
            WHEN o.id <= 8 THEN CASE MOD(o.id + idx.x, 3)
                WHEN 0 THEN 'DRAFT'
                WHEN 1 THEN 'CONFIRMED'
                ELSE 'CANCELLED'
            END
            WHEN o.id <= 16 THEN CASE MOD(o.id + idx.x, 3)
                WHEN 0 THEN 'ORDERED'
                WHEN 1 THEN 'SHIPPED'
                ELSE 'RECEIVED'
            END
            WHEN o.id <= 24 THEN CASE MOD(o.id + idx.x, 4)
                WHEN 0 THEN 'ORDERED'
                WHEN 1 THEN 'SHIPPED'
                WHEN 2 THEN 'RECEIVED'
                ELSE 'READY_TO_DELIVERY'
            END
            WHEN o.id <= 32 THEN CASE MOD(o.id + idx.x, 5)
                WHEN 0 THEN 'DELIVERED'
                WHEN 1 THEN 'RETURNED'
                WHEN 2 THEN 'READY_TO_DELIVERY'
                WHEN 3 THEN 'RECEIVED'
                ELSE 'SHIPPED'
            END
            WHEN o.id <= 36 THEN CASE idx.x
                WHEN 1 THEN 'DRAFT'
                WHEN 2 THEN 'CONFIRMED'
                ELSE 'ORDERED'
            END
            WHEN o.id = 37 THEN 'CANCELLED'
            WHEN o.id = 38 THEN 'RETURNED'
            ELSE 'DELIVERED'
        END AS order_status
    FROM customer_orders o
    CROSS JOIN SYSTEM_RANGE(1, 3) AS idx(x)
    JOIN products p ON p.id = CASE
        WHEN o.id <= 4 THEN MOD(o.id * 3 + idx.x * 5, 12) + 1
        ELSE MOD(o.id * 7 + idx.x * 11, 45) + 1 + CAST(FLOOR(MOD(o.id * 7 + idx.x * 11, 45) / 9) AS INT)
    END
    JOIN catalog_items ci ON ci.product_id = p.id
        AND ci.catalog_id = CASE
            WHEN o.id <= 4 AND p.id <= 12 THEN 4
            WHEN p.manufacturer_id = 1 THEN 1
            WHEN p.manufacturer_id = 2 THEN 2
            ELSE 3
        END
    JOIN catalogs cat ON cat.id = ci.catalog_id
    JOIN color_options c ON c.id = MOD(o.id * 2 + idx.x, 5) + 1
    JOIN size_options s ON s.id = MOD(o.id + idx.x * 2, 5) + 1
    WHERE NOT (o.id <= 32 AND MOD(o.id, 4) = 0 AND idx.x = 3)
) b;

-- 16. Pagamentos
-- Primeiro pagamento: sinal/parcela nos pedidos parciais e primeira parcela ou
-- quitação integral nos pedidos quitados.
INSERT INTO customer_order_payments (
    order_id, registered_by_id, amount_cents, method, note, paid_at, created_at
)
SELECT
    o.id AS order_id,
    CASE WHEN MOD(o.id, 2) = 0 THEN 3 ELSE 4 END AS registered_by_id,
    CASE
        WHEN (o.id BETWEEN 17 AND 24 OR o.id IN (33, 34))
            THEN CASE WHEN o.id IN (17, 19, 21, 23, 33) THEN d.due_cents * 40 / 100 ELSE d.due_cents * 50 / 100 END
        ELSE CASE WHEN o.id IN (29, 31, 35, 39) THEN d.due_cents * 50 / 100 ELSE d.due_cents END
    END AS amount_cents,
    CASE MOD(o.id - 1, 4)
        WHEN 0 THEN 'PIX'
        WHEN 1 THEN 'CREDIT_CARD'
        WHEN 2 THEN 'CASH'
        ELSE 'OTHER'
    END AS method,
    CASE
        WHEN (o.id BETWEEN 17 AND 24 OR o.id IN (33, 34)) THEN 'Sinal/parcela registrada'
        WHEN o.id IN (29, 31, 35, 39) THEN 'Primeira parcela registrada'
        ELSE 'Pagamento integral confirmado'
    END AS note,
    DATEADD('HOUR', 6, o.order_at) AS paid_at,
    DATEADD('HOUR', 6, o.order_at) AS created_at
FROM customer_orders o
JOIN (
    SELECT order_id, SUM(total_price_cents + freight_share_cents) AS due_cents
    FROM customer_orders_items
    WHERE order_status IN ('ORDERED', 'SHIPPED', 'RECEIVED', 'READY_TO_DELIVERY', 'DELIVERED')
    GROUP BY order_id
) d ON d.order_id = o.id
WHERE (o.id BETWEEN 17 AND 24 OR o.id IN (33, 34))
   OR (o.id BETWEEN 25 AND 32 OR o.id IN (35, 36, 39, 40));

-- Segundo pagamento: complemento dos pedidos parciais selecionados e quitação
-- em duas parcelas dos pedidos quitados selecionados.
INSERT INTO customer_order_payments (
    order_id, registered_by_id, amount_cents, method, note, paid_at, created_at
)
SELECT
    o.id AS order_id,
    CASE WHEN MOD(o.id, 2) = 0 THEN 3 ELSE 4 END AS registered_by_id,
    CASE
        WHEN o.id IN (17, 19, 21, 23, 33) THEN d.due_cents * 20 / 100
        ELSE d.due_cents - (d.due_cents * 50 / 100)
    END AS amount_cents,
    CASE MOD(o.id, 4)
        WHEN 0 THEN 'CREDIT_CARD'
        WHEN 1 THEN 'PIX'
        WHEN 2 THEN 'OTHER'
        ELSE 'CASH'
    END AS method,
    CASE
        WHEN o.id IN (17, 19, 21, 23, 33) THEN 'Segunda parcela registrada'
        ELSE 'Segunda parcela - quitação'
    END AS note,
    DATEADD('HOUR', 24, o.order_at) AS paid_at,
    DATEADD('HOUR', 24, o.order_at) AS created_at
FROM customer_orders o
JOIN (
    SELECT order_id, SUM(total_price_cents + freight_share_cents) AS due_cents
    FROM customer_orders_items
    WHERE order_status IN ('ORDERED', 'SHIPPED', 'RECEIVED', 'READY_TO_DELIVERY', 'DELIVERED')
    GROUP BY order_id
) d ON d.order_id = o.id
WHERE o.id IN (17, 19, 21, 23, 33, 29, 31, 35, 39);

-- 17. Recalcula o status de pagamento com as mesmas regras de CustomerOrder
UPDATE customer_orders o
SET payment_status = CASE
    WHEN COALESCE((
        SELECT SUM(i.total_price_cents + i.freight_share_cents)
        FROM customer_orders_items i
        WHERE i.order_id = o.id
          AND i.order_status IN ('ORDERED', 'SHIPPED', 'RECEIVED', 'READY_TO_DELIVERY', 'DELIVERED')
    ), 0) = 0
    AND COALESCE((
        SELECT SUM(p.amount_cents)
        FROM customer_order_payments p
        WHERE p.order_id = o.id
    ), 0) = 0
    THEN 'NOT_DUE'
    WHEN COALESCE((
        SELECT SUM(i.total_price_cents + i.freight_share_cents)
        FROM customer_orders_items i
        WHERE i.order_id = o.id
          AND i.order_status IN ('ORDERED', 'SHIPPED', 'RECEIVED', 'READY_TO_DELIVERY', 'DELIVERED')
    ), 0) <= COALESCE((
        SELECT SUM(p.amount_cents)
        FROM customer_order_payments p
        WHERE p.order_id = o.id
    ), 0)
    THEN 'SETTLED'
    WHEN COALESCE((
        SELECT SUM(p.amount_cents)
        FROM customer_order_payments p
        WHERE p.order_id = o.id
    ), 0) = 0
    THEN 'PENDING'
    ELSE 'PARTIAL'
END;

-- 18. Pedidos de compra ao fabricante
INSERT INTO purchase_orders (id, catalog_id, manufacturer_id, total_cost_cents, fiscal_invoice, paid_at)
VALUES
    (1, 1, 1, 520000, 'NFE-00098765', DATEADD('DAY', -12, CURRENT_TIMESTAMP)),
    (2, 2, 2, 410000, 'NFE-00098766', DATEADD('DAY', -8, CURRENT_TIMESTAMP)),
    (3, 3, 3, 330000, 'NFE-00098767', NULL);

-- 19. Vínculo pedido de compra <-> pedido do cliente
INSERT INTO purchase_orders_orders (purchase_order_id, orders_id)
SELECT
    MOD(t.x - 1, 3) + 1 AS purchase_order_id,
    t.x AS orders_id
FROM SYSTEM_RANGE(1, 15) AS t(x);

-- 20. Remessas de entrada
INSERT INTO inbound_shipments (id, purchase_order_id, carrier, tracking_code, cents, notes, shipped_at, recieved_at)
VALUES
    (1, 1, 'Jadlog', 'JD123456789BR', 4500, 'Entregue na recepção', DATEADD('DAY', -10, CURRENT_TIMESTAMP), DATEADD('DAY', -7, CURRENT_TIMESTAMP)),
    (2, 2, 'Correios SEDEX', 'SX987654321BR', 3200, 'Em trânsito', DATEADD('DAY', -4, CURRENT_TIMESTAMP), NULL),
    (3, 3, 'Retirada no fabricante', 'RETIRA-0003', 0, 'Aguardando coleta', NULL, NULL);

-- 21. Reinicia o auto-incremento do H2 acima dos IDs usados no seed
ALTER TABLE stores ALTER COLUMN id RESTART WITH 100;
ALTER TABLE users ALTER COLUMN id RESTART WITH 100;
ALTER TABLE color_options ALTER COLUMN id RESTART WITH 100;
ALTER TABLE size_options ALTER COLUMN id RESTART WITH 100;
ALTER TABLE product_categories ALTER COLUMN id RESTART WITH 100;
ALTER TABLE manufacturers ALTER COLUMN id RESTART WITH 100;
ALTER TABLE sales_representatives ALTER COLUMN id RESTART WITH 100;
ALTER TABLE catalogs ALTER COLUMN id RESTART WITH 100;
ALTER TABLE products ALTER COLUMN id RESTART WITH 1000;
ALTER TABLE catalog_items ALTER COLUMN id RESTART WITH 1000;
ALTER TABLE customers ALTER COLUMN id RESTART WITH 100;
ALTER TABLE customer_address ALTER COLUMN id RESTART WITH 100;
ALTER TABLE customer_orders ALTER COLUMN id RESTART WITH 1000;
ALTER TABLE customer_orders_items ALTER COLUMN id RESTART WITH 5000;
ALTER TABLE customer_order_payments ALTER COLUMN id RESTART WITH 5000;
ALTER TABLE purchase_orders ALTER COLUMN id RESTART WITH 100;
ALTER TABLE inbound_shipments ALTER COLUMN id RESTART WITH 100;
