-- Database initialization script for Docker PostgreSQL container
-- This script runs automatically when the container starts for the first time

-- Create the database if it doesn't exist (this is handled by POSTGRES_DB env var)
-- Create extensions if needed
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create a simple function to generate transaction IDs
CREATE OR REPLACE FUNCTION generate_transaction_id() RETURNS TEXT AS $$
BEGIN
    RETURN 'txn_' || to_char(now(), 'YYYYMMDD') || '_' || lpad(nextval('transaction_seq')::text, 6, '0');
END;
$$ LANGUAGE plpgsql;

-- Create sequence for transaction ID generation
CREATE SEQUENCE IF NOT EXISTS transaction_seq START 1;

-- Grant permissions
GRANT ALL PRIVILEGES ON DATABASE wallet_service TO wallet_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO wallet_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO wallet_user;
GRANT ALL PRIVILEGES ON ALL FUNCTIONS IN SCHEMA public TO wallet_user;

-- Set default privileges for future objects
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO wallet_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO wallet_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON FUNCTIONS TO wallet_user;
