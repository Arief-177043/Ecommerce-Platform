-- ============================================================
-- E-Commerce Database Schema
-- ============================================================

CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'ROLE_USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price NUMERIC(10, 2) NOT NULL,
    stock_quantity INTEGER NOT NULL DEFAULT 0,
    image_url VARCHAR(500),
    category VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS carts (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS cart_items (
    id BIGSERIAL PRIMARY KEY,
    cart_id BIGINT NOT NULL REFERENCES carts(id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES products(id),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(10, 2) NOT NULL,
    UNIQUE (cart_id, product_id)
);

CREATE TABLE IF NOT EXISTS orders (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    total_amount NUMERIC(10, 2) NOT NULL,
    shipping_address TEXT NOT NULL,
    payment_status VARCHAR(20) DEFAULT 'PENDING',
    payment_reference VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES products(id),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(10, 2) NOT NULL,
    subtotal NUMERIC(10, 2) NOT NULL
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_products_category ON products(category) WHERE active = TRUE;
CREATE INDEX IF NOT EXISTS idx_products_active ON products(active);
CREATE INDEX IF NOT EXISTS idx_orders_user_id ON orders(user_id);
CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status);
CREATE INDEX IF NOT EXISTS idx_cart_items_cart_id ON cart_items(cart_id);

-- ============================================================
-- Sample Data
-- ============================================================

-- Admin user: admin@shop.com / Admin@123
INSERT INTO users (email, password, first_name, last_name, role) VALUES
('admin@shop.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Admin', 'User', 'ROLE_ADMIN'),
('john.doe@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'John', 'Doe', 'ROLE_USER'),
('jane.smith@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Jane', 'Smith', 'ROLE_USER')
ON CONFLICT (email) DO NOTHING;

-- Note: All sample passwords are "password" (BCrypt hashed)

INSERT INTO products (name, description, price, stock_quantity, image_url, category) VALUES
('Wireless Noise-Cancelling Headphones', 'Premium over-ear headphones with 30hr battery life and adaptive noise cancellation.', 299.99, 150, 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400', 'Electronics'),
('Mechanical Gaming Keyboard', 'TKL form factor, Cherry MX Red switches, RGB backlit, USB-C.', 129.99, 80, 'https://images.unsplash.com/photo-1541140532154-b024d705b90a?w=400', 'Electronics'),
('4K Webcam', '4K 30fps, built-in mic with noise reduction, plug-and-play USB-C.', 149.99, 60, 'https://images.unsplash.com/photo-1611532736597-de2d4265fba3?w=400', 'Electronics'),
('Ergonomic Office Chair', 'Lumbar support, adjustable armrests, breathable mesh back, 5-year warranty.', 449.00, 30, 'https://images.unsplash.com/photo-1580480055273-228ff5388ef8?w=400', 'Furniture'),
('Standing Desk', 'Electric height-adjustable desk, 60" x 24", memory presets, anti-collision.', 699.00, 20, 'https://images.unsplash.com/photo-1593642632559-0c6d3fc62b89?w=400', 'Furniture'),
('Minimalist Desk Lamp', 'LED, touch-sensitive, 3 colour modes, USB charging port, foldable arm.', 59.99, 200, 'https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=400', 'Furniture'),
('Premium Cotton T-Shirt', '100% organic cotton, pre-shrunk, available in 8 colours, S–3XL.', 34.99, 500, 'https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400', 'Clothing'),
('Slim-Fit Chinos', 'Stretch cotton blend, machine washable, modern slim cut.', 79.99, 300, 'https://images.unsplash.com/photo-1473966968600-fa801b869a1a?w=400', 'Clothing'),
('Running Shoes', 'Lightweight mesh upper, responsive foam midsole, reflective details.', 119.99, 180, 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400', 'Clothing'),
('Stainless Steel Water Bottle', '32oz, vacuum insulated, keeps cold 24h / hot 12h, leak-proof lid.', 39.99, 400, 'https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=400', 'Accessories'),
('Leather Wallet', 'Slim bifold, RFID blocking, full-grain leather, 6 card slots.', 49.99, 250, 'https://images.unsplash.com/photo-1627123424574-724758594e93?w=400', 'Accessories'),
('Portable Power Bank', '20,000 mAh, 65W PD, charges 3 devices simultaneously, LED indicator.', 79.99, 120, 'https://images.unsplash.com/photo-1609091839311-d5365f9ff1c5?w=400', 'Electronics')
ON CONFLICT DO NOTHING;

-- Create carts for sample users
INSERT INTO carts (user_id)
SELECT id FROM users WHERE email IN ('john.doe@example.com', 'jane.smith@example.com', 'admin@shop.com')
ON CONFLICT (user_id) DO NOTHING;
