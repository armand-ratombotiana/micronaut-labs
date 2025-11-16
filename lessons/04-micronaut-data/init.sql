-- Database initialization script for PostgreSQL
-- This script is automatically executed when the container starts

-- Create contacts table
CREATE TABLE IF NOT EXISTS contacts (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone_number VARCHAR(20),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create index on email for faster lookups
CREATE INDEX IF NOT EXISTS idx_contacts_email ON contacts(email);

-- Create index on last_name for faster searches
CREATE INDEX IF NOT EXISTS idx_contacts_last_name ON contacts(last_name);

-- Insert sample data
INSERT INTO contacts (first_name, last_name, email, phone_number) VALUES
    ('John', 'Doe', 'john.doe@example.com', '555-1234'),
    ('Jane', 'Smith', 'jane.smith@example.com', '555-5678'),
    ('Alice', 'Johnson', 'alice.johnson@example.com', '555-9012'),
    ('Bob', 'Williams', 'bob.williams@example.com', '555-3456'),
    ('Charlie', 'Brown', 'charlie.brown@example.com', '555-7890')
ON CONFLICT (email) DO NOTHING;
