from fastapi import FastAPI, HTTPException, Query, Request
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
import uvicorn
from starlette.middleware.base import BaseHTTPMiddleware
import time
from dotenv import load_dotenv

# Database Operations Import
from .database.operations import get_user_by_mobile, create_user, verify_pin, fetch_weather_cache, save_weather_cache, fetch_all_cached_prices

# Logic Imports
from .weather_logic import get_current_weather
from .market_logic import get_market_prices

load_dotenv()
app = FastAPI(title="KisanSaathi API")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 🟢 TRANSLATION DICTIONARY FOR MANDIS
MANDI_TRANSLATIONS = {
    "hi": {
        "Nagpur": "नागपुर", "Yavatmal": "यवतमाल", "Pune": "पुणे",
        "Mumbai": "मुंबई", "Wardha": "वर्धा", "Arvi": "आर्वी", "Amravati": "अमरावती"
    },
    "mr": {
        "Nagpur": "नागपूर", "Yavatmal": "यवतमाळ", "Pune": "पुणे",
        "Mumbai": "मुंबई", "Wardha": "वर्धा", "Arvi": "आर्वी", "Amravati": "अमरावती"
    }
}

class AuthRequest(BaseModel):
    mobile: str
    pin: str
    name: str = None

class LogMiddleware(BaseHTTPMiddleware):
    async def dispatch(self, request: Request, call_next):
        start_time = time.time()
        response = await call_next(request)
        process_time = time.time() - start_time
        print(f"\033[92m{request.method} {request.url.path}?{request.url.query} - {response.status_code}\033[0m")
        return response

app.add_middleware(LogMiddleware)

@app.get("/")
def read_root(): return {"status": "Online", "v": "3.0"}

@app.post("/api/auth/register")
def register_user(user: AuthRequest):
    if len(user.mobile) != 10: raise HTTPException(400, "Invalid Mobile")
    if get_user_by_mobile(user.mobile): raise HTTPException(400, "Already Registered")
    if create_user(user.name, user.mobile, user.pin): return {"message": "Success"}
    raise HTTPException(500, "Failed")

@app.post("/api/auth/login")
def login_user(user: AuthRequest):
    res = get_user_by_mobile(user.mobile)
    if res and verify_pin(user.pin, res['pin']): return {"message": "Success", "user_name": res['name']}
    raise HTTPException(401, "Invalid Credentials")

@app.get("/api/weather/current")
def api_current_weather(location: str = Query(None), lang: str = Query("en")):
    target = location if location and "Mountain View" not in location else "Nagpur"
    try:
        # Pass lang to OpenWeather API
        live_data = get_current_weather(target, lang)
        save_weather_cache(target, live_data)
        return live_data
    except Exception as e:
        print(f"\033[93mLIVE WEATHER API FAILED for {target}: {e}. Falling back to DB cache...\033[0m")
        cached_data = fetch_weather_cache(target)
        if cached_data:
            print(f"\033[92mSuccessfully served {target} weather from Offline Cache!\033[0m")
            return {
                "temp": float(cached_data["temp"]),
                "hum": int(cached_data["humidity"]),
                "wind": float(cached_data["wind_speed"]),
                "rain": float(cached_data["rain"]),
                "cond": cached_data["condition"]
            }
        else:
            raise HTTPException(503, "Weather API is down and no offline cache is available.")

@app.get("/api/market/prices")
def api_market_prices(crop: str, lat: float = 0.0, lon: float = 0.0, lang: str = Query("en")):
    t_lat = lat if lat != 0.0 else 21.1458
    t_lon = lon if lon != 0.0 else 79.0882
    final_data = []

    try:
        df = get_market_prices(crop, user_lat=t_lat, user_lon=t_lon)
        if df is not None and not df.empty:
            final_data = df.to_dict(orient="records")
    except Exception as e:
        print(f"\033[93mLIVE MARKET API FAILED for {crop}: {e}. Falling back to DB cache...\033[0m")
        cached_data = fetch_all_cached_prices(crop)
        if cached_data:
            print(f"\033[92mSuccessfully served {crop} market from Offline Cache!\033[0m")
            final_data = cached_data

    # 🟢 Translate Mandi names dynamically based on user's phone language
    if lang in MANDI_TRANSLATIONS and final_data:
        for row in final_data:
            original_name = row.get("Mandi", "")
            row["Mandi"] = MANDI_TRANSLATIONS[lang].get(original_name, original_name)

    return final_data

if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=8000)