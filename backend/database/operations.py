import logging
import bcrypt
from datetime import datetime
from .db_connection import get_db_connection

# -------------------- CONFIG --------------------
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

# -------------------- AUTH --------------------

def hash_pin(pin: str) -> str:
    pin_bytes = pin.encode('utf-8')[:72]
    salt = bcrypt.gensalt()
    return bcrypt.hashpw(pin_bytes, salt).decode('utf-8')


def verify_pin(plain_pin: str, hashed_pin: str) -> bool:
    try:
        return bcrypt.checkpw(
            plain_pin.encode('utf-8')[:72],
            hashed_pin.encode('utf-8')
        )
    except Exception as e:
        logger.error(f"PIN verify error: {e}")
        return False


def get_user_by_mobile(mobile: str):
    db = get_db_connection()
    cursor = None
    try:
        cursor = db.cursor(dictionary=True)
        cursor.execute("SELECT * FROM users WHERE mobile = %s", (mobile,))
        return cursor.fetchone()
    except Exception as e:
        logger.error(f"Error fetching user {mobile}: {e}")
        return None
    finally:
        if cursor: cursor.close()
        db.close()


def create_user(name, mobile, pin):
    db = get_db_connection()
    cursor = None
    try:
        cursor = db.cursor()
        hashed_pin = hash_pin(pin)
        cursor.execute(
            "INSERT INTO users (name, mobile, pin) VALUES (%s, %s, %s)",
            (name, mobile, hashed_pin)
        )
        db.commit()
        return True
    except Exception as e:
        logger.error(f"Error creating user {mobile}: {e}")
        return False
    finally:
        if cursor: cursor.close()
        db.close()

# -------------------- MARKET --------------------

def fetch_nearby_mandis(u_lat, u_lon, radius_km=200):
    db = get_db_connection()
    cursor = None
    try:
        cursor = db.cursor(dictionary=True)
        query = """
            SELECT name, lat, lon,
            (6371 * acos(
                cos(radians(%s)) * cos(radians(lat)) *
                cos(radians(lon) - radians(%s)) +
                sin(radians(%s)) * sin(radians(lat))
            )) AS distance
            FROM mandis
            HAVING distance < %s
            ORDER BY distance ASC;
        """
        cursor.execute(query, (u_lat, u_lon, u_lat, radius_km))
        return cursor.fetchall()
    except Exception as e:
        logger.error(f"Nearby mandis error: {e}")
        return []
    finally:
        if cursor: cursor.close()
        db.close()


def save_market_prices(mandi_name, crop_name, price):
    db = get_db_connection()
    cursor = None
    try:
        cursor = db.cursor()
        query = """
            INSERT INTO market_prices (mandi_name, crop_name, price, last_updated)
            VALUES (%s, %s, %s, CURRENT_TIMESTAMP)
            ON DUPLICATE KEY UPDATE
            price = VALUES(price),
            last_updated = CURRENT_TIMESTAMP;
        """
        cursor.execute(query, (mandi_name, crop_name, price))
        db.commit()
    except Exception as e:
        logger.error(f"Save price error {mandi_name}: {e}")
    finally:
        if cursor: cursor.close()
        db.close()


def fetch_cached_prices(crop_name, mandi_names):
    if not mandi_names:
        return []

    db = get_db_connection()
    cursor = None

    try:
        cursor = db.cursor(dictionary=True)

        format_strings = ','.join(['%s'] * len(mandi_names))
        query = f"""
            SELECT mandi_name as Mandi,
                   price as `Price (₹/Quintal)`,
                   last_updated
            FROM market_prices
            WHERE crop_name = %s
            AND mandi_name IN ({format_strings})
        """

        cursor.execute(query, (crop_name, *mandi_names))
        results = cursor.fetchall()

        final = []
        for res in results:
            diff = datetime.now() - res['last_updated']
            hours = int(diff.total_seconds() // 3600)

            # ---- CLEAN TIME LOGIC ----
            if hours < 2:
                time_status = "Live"
            elif hours < 24:
                time_status = f"{hours} hrs ago"
            else:
                time_status = "Old Data"

            final.append({
                "Mandi": res["Mandi"],
                "Price (₹/Quintal)": int(res["Price (₹/Quintal)"]),
                "Distance (km)": 0,   # numeric safe
                "Time": time_status
            })

        return final

    except Exception as e:
        logger.error(f"Cache fetch error: {e}")
        return []

    finally:
        if cursor: cursor.close()
        db.close()


def fetch_all_cached_prices(crop_name):
    db = get_db_connection()
    cursor = None

    try:
        cursor = db.cursor(dictionary=True)
        query = """
            SELECT mandi_name as Mandi,
                   price as `Price (₹/Quintal)`,
                   last_updated
            FROM market_prices
            WHERE crop_name = %s
        """
        cursor.execute(query, (crop_name,))
        results = cursor.fetchall()

        final = []
        for res in results:
            diff = datetime.now() - res['last_updated']
            hours = int(diff.total_seconds() // 3600)

            if hours < 2:
                time_status = "Live"
            elif hours < 24:
                time_status = f"{hours} hrs ago"
            else:
                time_status = "Old Data"

            final.append({
                "Mandi": res["Mandi"],
                "Price (₹/Quintal)": int(res["Price (₹/Quintal)"]),
                "Distance (km)": 500,   # fallback indicator
                "Time": time_status
            })

        return final

    except Exception as e:
        logger.error(f"All cache error: {e}")
        return []

    finally:
        if cursor: cursor.close()
        db.close()

# -------------------- WEATHER --------------------

def save_weather_cache(loc, data):
    db = get_db_connection()
    cursor = None
    try:
        cursor = db.cursor()
        query = """
            INSERT INTO weather_cache
            (location, temp, `condition`, humidity, wind_speed, rain)
            VALUES (%s, %s, %s, %s, %s, %s)
            ON DUPLICATE KEY UPDATE
            temp=%s, `condition`=%s, humidity=%s, wind_speed=%s, rain=%s;
        """

        params = (
            loc,
            data.get('temp', 0),
            data.get('cond', ''),
            data.get('hum', 0),
            data.get('wind', 0),
            data.get('rain', 0),

            data.get('temp', 0),
            data.get('cond', ''),
            data.get('hum', 0),
            data.get('wind', 0),
            data.get('rain', 0)
        )

        cursor.execute(query, params)
        db.commit()

    except Exception as e:
        logger.error(f"Weather save error: {e}")

    finally:
        if cursor: cursor.close()
        db.close()


def fetch_weather_cache(loc):
    db = get_db_connection()
    cursor = None
    try:
        cursor = db.cursor(dictionary=True)
        cursor.execute(
            "SELECT * FROM weather_cache WHERE location = %s",
            (loc,)
        )
        return cursor.fetchone()

    except Exception as e:
        logger.error(f"Weather fetch error: {e}")
        return None

    finally:
        if cursor: cursor.close()
        db.close()