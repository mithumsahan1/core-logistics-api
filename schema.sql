-- Core Logistics API Database Schema

CREATE DATABASE core_logistics_db;

-- Connect to core_logistics_db before running the table creation below

CREATE TABLE shipments (
    id SERIAL PRIMARY KEY,
    tracking_number VARCHAR(50) UNIQUE NOT NULL,
    status VARCHAR(20) NOT NULL,
    weight NUMERIC(10, 2),
    destination VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS packages (
    id SERIAL PRIMARY KEY,
    package_id VARCHAR(50) NOT NULL,
    weight INT NOT NULL
);