DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS customers;

CREATE TABLE customers (
  id INT PRIMARY KEY,
  name VARCHAR(50),
  email VARCHAR(100)
);

INSERT INTO customers (id, name, email) VALUES
  (1, 'Alice', 'alice@example.com'),
  (2, 'Bob', 'bob@example.com'),
  (3, 'Carol', 'carol@example.com');

CREATE TABLE products (
  id INT PRIMARY KEY,
  name VARCHAR(100),
  category VARCHAR(50),
  price DECIMAL(10,2)
);

INSERT INTO products (id, name, category, price) VALUES
  (1, 'Laptop', 'Electronics', 1200.00),
  (2, 'Phone', 'Electronics', 800.00),
  (3, 'Headphones', 'Electronics', 150.00),
  (4, 'Monitor', 'Electronics', 300.00),
  (5, 'Keyboard', 'Accessories', 50.00);

CREATE TABLE orders (
  id INT PRIMARY KEY,
  customer_id INT,
  amount DECIMAL(10,2),
  status VARCHAR(20),
  create_time TIMESTAMP,
  CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES customers(id)
);

INSERT INTO orders (id, customer_id, amount, status, create_time) VALUES
  (1, 1, 1250.00, 'PAID', DATEADD('DAY', -40, CURRENT_TIMESTAMP)),
  (2, 2, 950.00,  'PAID', DATEADD('DAY', -20, CURRENT_TIMESTAMP)),
  (3, 3, 2600.00, 'PENDING', DATEADD('DAY', -10, CURRENT_TIMESTAMP));

CREATE TABLE order_items (
  id INT PRIMARY KEY,
  order_id INT,
  product_id INT,
  quantity INT,
  unit_price DECIMAL(10,2),
  CONSTRAINT fk_items_order FOREIGN KEY (order_id) REFERENCES orders(id),
  CONSTRAINT fk_items_product FOREIGN KEY (product_id) REFERENCES products(id)
);

INSERT INTO order_items (id, order_id, product_id, quantity, unit_price) VALUES
  (1, 1, 1, 1, 1200.00),
  (2, 1, 5, 1, 50.00),
  (3, 2, 2, 1, 800.00),
  (4, 2, 3, 1, 150.00),
  (5, 3, 1, 1, 1200.00),
  (6, 3, 2, 1, 800.00),
  (7, 3, 4, 2, 300.00);
