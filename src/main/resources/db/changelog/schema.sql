-- Create customer table
CREATE TABLE customer (
                          id BIGSERIAL PRIMARY KEY,
                          name VARCHAR(255) NOT NULL
);

-- Create order table
CREATE TABLE "order" (
                         id BIGSERIAL PRIMARY KEY,
                         description VARCHAR(255) NOT NULL,
                         customer_id BIGINT NOT NULL,
                         CONSTRAINT fk_customer FOREIGN KEY (customer_id) REFERENCES customer (id)
);

-- Create order table
CREATE TABLE "product" (
                         id BIGSERIAL PRIMARY KEY,
                         description VARCHAR(255) NOT NULL
);

-- Create order_product table
CREATE TABLE "order_product" (
                               order_id BIGINT NOT NULL REFERENCES "order"(id),
                               product_id BIGINT NOT NULL REFERENCES product(id),
                               PRIMARY KEY (order_id, product_id)
);

-- Create index
CREATE INDEX idx_order_product ON order_product(product_id);
