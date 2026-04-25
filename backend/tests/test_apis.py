import os
from dotenv import load_dotenv
from backend.weather_logic import get_current_weather
from backend.market_logic import get_market_prices

load_dotenv()

print("--- TESTING WEATHER API ---")
try:
    print(get_current_weather("Mumbai"))
    print("✅ Weather API is WORKING")
except Exception as e:
    print(f"❌ WEATHER FAILED: {e}")

print("\n--- TESTING MARKET API ---")
try:
    print(get_market_prices("Wheat"))
    print("✅ Market API is WORKING")
except Exception as e:
    print(f"❌ MARKET FAILED: {e}")