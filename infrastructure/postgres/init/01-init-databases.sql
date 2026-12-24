
-- Create application users
CREATE USER payment_app WITH PASSWORD 'payment_dev_password';
CREATE USER processing_app WITH PASSWORD 'processing_dev_password';

-- Create separate databases owned by each service
CREATE DATABASE payment_db OWNER payment_app;
CREATE DATABASE processing_db OWNER processing_app;
