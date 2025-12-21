SELECT 'CREATE DATABASE product_db'
    WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'product_db')\gexec

SELECT 'CREATE DATABASE order_db'
    WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'order_db')\gexec
