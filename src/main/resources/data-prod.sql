INSERT INTO category (name)
SELECT 'Bilgisayar' WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Bilgisayar');

INSERT INTO category (name)
SELECT 'Aksesuar' WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Aksesuar');

INSERT INTO product (name, price, stock, category_id, version)
SELECT 'Laptop', 25000, 5, (SELECT id FROM category WHERE name = 'Bilgisayar'), 0
    WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = 'Laptop');

INSERT INTO product (name, price, stock, category_id, version)
SELECT 'Mouse', 500, 50, (SELECT id FROM category WHERE name = 'Aksesuar'), 0
    WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = 'Mouse');

INSERT INTO product (name, price, stock, category_id, version)
SELECT 'Klavye', 1200, 20, (SELECT id FROM category WHERE name = 'Aksesuar'), 0
    WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = 'Klavye');

UPDATE product SET version = 0 WHERE version IS NULL;
