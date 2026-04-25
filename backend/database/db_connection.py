import mysql.connector
from mysql.connector import pooling
import os
from dotenv import load_dotenv

# .env file se database credentials load karo
load_dotenv()

# Database Configuration
db_config = {
    "host": os.getenv("DB_HOST", "localhost"),
    "user": os.getenv("DB_USER", "root"),
    "password": os.getenv("DB_PASSWORD", ""), # Apna password .env mein daalna
    "database": os.getenv("DB_NAME", "kisansaathi_db")
}

# Connection Pool Create karo (Industry Standard)
try:
    connection_pool = mysql.connector.pooling.MySQLConnectionPool(
        pool_name="kisan_pool",
        pool_size=5, # Ek saath 5 connections open rakh sakta hai
        **db_config
    )
    print("MySQL Connection Pool created successfully")
except mysql.connector.Error as err:
    print(f"Error creating connection pool: {err}")

def get_db_connection():
    """Pool se ek connection nikaal kar deta hai"""
    return connection_pool.get_connection()