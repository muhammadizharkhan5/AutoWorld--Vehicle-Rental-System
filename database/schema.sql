CREATE TABLE IF NOT EXISTS users (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'STAFF')),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS customers (
    customer_id SERIAL PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    phone_number VARCHAR(25) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL UNIQUE,
    address TEXT NOT NULL,
    registration_date DATE NOT NULL DEFAULT CURRENT_DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_customers_name ON customers (full_name);
CREATE INDEX IF NOT EXISTS idx_customers_phone ON customers (phone_number);

CREATE TABLE IF NOT EXISTS vehicles (
    vehicle_id SERIAL PRIMARY KEY,
    registration_number VARCHAR(30) NOT NULL UNIQUE,
    brand VARCHAR(60) NOT NULL,
    model VARCHAR(80) NOT NULL,
    manufacturing_year INT NOT NULL CHECK (manufacturing_year BETWEEN 1990 AND 2027),
    variant VARCHAR(80) NOT NULL,
    category VARCHAR(30) NOT NULL CHECK (category IN ('Luxury', 'Family SUV', 'Economy', 'Truck', 'Bus', 'Bike')),
    showroom_category VARCHAR(50) NOT NULL,
    engine VARCHAR(60) NOT NULL,
    transmission VARCHAR(30) NOT NULL,
    fuel_type VARCHAR(30) NOT NULL,
    mileage_km INT NOT NULL CHECK (mileage_km >= 0),
    seating_capacity INT NOT NULL CHECK (seating_capacity >= 1),
    horsepower INT NOT NULL CHECK (horsepower > 0),
    vehicle_condition VARCHAR(30) NOT NULL DEFAULT 'Excellent',
    daily_rental_rate NUMERIC(12, 2) NOT NULL CHECK (daily_rental_rate > 0),
    sale_price NUMERIC(14, 2) NOT NULL CHECK (sale_price > 0),
    description TEXT NOT NULL,
    image_path VARCHAR(255),
    image_attribution TEXT,
    availability_status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE'
        CHECK (availability_status IN ('AVAILABLE', 'RENTED', 'SOLD', 'MAINTENANCE')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_vehicles_category ON vehicles (category);
CREATE INDEX IF NOT EXISTS idx_vehicles_status ON vehicles (availability_status);
CREATE INDEX IF NOT EXISTS idx_vehicles_brand_model ON vehicles (brand, model);

CREATE TABLE IF NOT EXISTS rentals (
    rental_id SERIAL PRIMARY KEY,
    vehicle_id INT NOT NULL REFERENCES vehicles (vehicle_id) ON DELETE RESTRICT,
    customer_id INT NOT NULL REFERENCES customers (customer_id) ON DELETE RESTRICT,
    handled_by INT NOT NULL REFERENCES users (user_id) ON DELETE RESTRICT,
    rental_date DATE NOT NULL,
    due_date DATE NOT NULL CHECK (due_date >= rental_date),
    return_date DATE,
    daily_rate NUMERIC(12, 2) NOT NULL CHECK (daily_rate > 0),
    base_amount NUMERIC(12, 2) NOT NULL CHECK (base_amount >= 0),
    late_fee NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (late_fee >= 0),
    total_amount NUMERIC(12, 2) NOT NULL CHECK (total_amount >= 0),
    rental_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
        CHECK (rental_status IN ('ACTIVE', 'COMPLETED', 'OVERDUE')),
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_unique_active_rental_per_vehicle
    ON rentals (vehicle_id)
    WHERE rental_status IN ('ACTIVE', 'OVERDUE');

CREATE INDEX IF NOT EXISTS idx_rentals_status ON rentals (rental_status);
CREATE INDEX IF NOT EXISTS idx_rentals_customer ON rentals (customer_id);

CREATE TABLE IF NOT EXISTS sales (
    sale_id SERIAL PRIMARY KEY,
    receipt_number VARCHAR(40) NOT NULL UNIQUE,
    vehicle_id INT NOT NULL UNIQUE REFERENCES vehicles (vehicle_id) ON DELETE RESTRICT,
    customer_id INT NOT NULL REFERENCES customers (customer_id) ON DELETE RESTRICT,
    handled_by INT NOT NULL REFERENCES users (user_id) ON DELETE RESTRICT,
    sale_date DATE NOT NULL DEFAULT CURRENT_DATE,
    sale_price NUMERIC(14, 2) NOT NULL CHECK (sale_price > 0),
    tax_amount NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (tax_amount >= 0),
    total_amount NUMERIC(14, 2) NOT NULL CHECK (total_amount > 0),
    payment_method VARCHAR(30) NOT NULL
        CHECK (payment_method IN ('CASH', 'BANK_TRANSFER', 'CARD', 'FINANCING')),
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_sales_date ON sales (sale_date);
CREATE INDEX IF NOT EXISTS idx_sales_customer ON sales (customer_id);

CREATE TABLE IF NOT EXISTS payments (
    payment_id SERIAL PRIMARY KEY,
    payment_reference VARCHAR(40) NOT NULL UNIQUE,
    customer_id INT NOT NULL REFERENCES customers (customer_id) ON DELETE RESTRICT,
    rental_id INT REFERENCES rentals (rental_id) ON DELETE RESTRICT,
    sale_id INT REFERENCES sales (sale_id) ON DELETE RESTRICT,
    payment_type VARCHAR(30) NOT NULL
        CHECK (payment_type IN ('RENTAL_ADVANCE', 'RENTAL_FINAL', 'LATE_FEE', 'VEHICLE_SALE')),
    amount NUMERIC(14, 2) NOT NULL CHECK (amount > 0),
    payment_method VARCHAR(30) NOT NULL
        CHECK (payment_method IN ('CASH', 'BANK_TRANSFER', 'CARD', 'FINANCING')),
    payment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    notes TEXT,
    CONSTRAINT chk_payment_source CHECK (rental_id IS NOT NULL OR sale_id IS NOT NULL)
);

CREATE INDEX IF NOT EXISTS idx_payments_customer ON payments (customer_id);
CREATE INDEX IF NOT EXISTS idx_payments_date ON payments (payment_date);

CREATE TABLE IF NOT EXISTS vehicle_orders (
    order_id SERIAL PRIMARY KEY,
    order_number VARCHAR(40) NOT NULL UNIQUE,
    customer_id INT NOT NULL REFERENCES customers (customer_id) ON DELETE RESTRICT,
    vehicle_id INT NOT NULL REFERENCES vehicles (vehicle_id) ON DELETE RESTRICT,
    order_type VARCHAR(25) NOT NULL DEFAULT 'PURCHASE_RESERVATION'
        CHECK (order_type IN ('PURCHASE_RESERVATION', 'RENTAL_BOOKING')),
    order_date DATE NOT NULL DEFAULT CURRENT_DATE,
    order_status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (order_status IN ('PENDING', 'APPROVED', 'REJECTED', 'COMPLETED')),
    notes TEXT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_orders_status ON vehicle_orders (order_status);

CREATE TABLE IF NOT EXISTS maintenance (
    maintenance_id SERIAL PRIMARY KEY,
    vehicle_id INT NOT NULL REFERENCES vehicles (vehicle_id) ON DELETE RESTRICT,
    maintenance_date DATE NOT NULL DEFAULT CURRENT_DATE,
    completion_date DATE,
    description TEXT NOT NULL,
    maintenance_cost NUMERIC(12, 2) NOT NULL CHECK (maintenance_cost >= 0),
    service_provider VARCHAR(120) NOT NULL,
    maintenance_status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS'
        CHECK (maintenance_status IN ('IN_PROGRESS', 'COMPLETED')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_maintenance_vehicle ON maintenance (vehicle_id);
CREATE INDEX IF NOT EXISTS idx_maintenance_status ON maintenance (maintenance_status);

CREATE TABLE IF NOT EXISTS feedback (
    feedback_id SERIAL PRIMARY KEY,
    customer_id INT NOT NULL REFERENCES customers (customer_id) ON DELETE RESTRICT,
    vehicle_id INT NOT NULL REFERENCES vehicles (vehicle_id) ON DELETE RESTRICT,
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comments TEXT NOT NULL,
    feedback_date DATE NOT NULL DEFAULT CURRENT_DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_feedback_vehicle ON feedback (vehicle_id);