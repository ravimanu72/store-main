-- Products Data
INSERT INTO product (id, description) VALUES (1, 'Chair');
INSERT INTO product (id, description) VALUES (2, 'Fish');
INSERT INTO product (id, description) VALUES (3, 'Salad');
INSERT INTO product (id, description) VALUES (4, 'Car');
INSERT INTO product (id, description) VALUES (5, 'Towels');
INSERT INTO product (id, description) VALUES (6, 'Mouse');
INSERT INTO product (id, description) VALUES (7, 'Chips');
INSERT INTO product (id, description) VALUES (8, 'Computer');
INSERT INTO product (id, description) VALUES (9, 'Keyboard');
INSERT INTO product (id, description) VALUES (10, 'Shirt');
INSERT INTO product (id, description) VALUES (11, 'Shoes');
INSERT INTO product (id, description) VALUES (12, 'Hat');
INSERT INTO product (id, description) VALUES (13, 'Bike');
INSERT INTO product (id, description) VALUES (14, 'Ball');
INSERT INTO product (id, description) VALUES (15, 'Table');
INSERT INTO product (id, description) VALUES (16, 'Pants');
INSERT INTO product (id, description) VALUES (17, 'Gloves');
INSERT INTO product (id, description) VALUES (18, 'Soap');
INSERT INTO product (id, description) VALUES (19, 'Tuna');
INSERT INTO product (id, description) VALUES (20, 'Cheese');

-- Every order gets one product
INSERT INTO order_product (order_id, product_id)
SELECT o.id, ((o.id - 1) % 20) + 1
FROM "order" o;

-- Every third order also gets a second, different product
INSERT INTO order_product (order_id, product_id)
SELECT o.id, ((o.id * 7) % 20) + 1
FROM "order" o
WHERE o.id % 3 = 0
  AND ((o.id * 7) % 20) + 1 <> ((o.id - 1) % 20) + 1;

-- Set ID sequences past the seeded IDs
SELECT setval(pg_get_serial_sequence('customer', 'id'), (SELECT MAX(id) FROM customer));
SELECT setval(pg_get_serial_sequence('"order"', 'id'), (SELECT MAX(id) FROM "order"));
SELECT setval(pg_get_serial_sequence('product', 'id'), (SELECT MAX(id) FROM product));