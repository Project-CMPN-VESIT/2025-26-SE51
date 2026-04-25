import os
import requests
import pandas as pd

def get_current_weather(location: str, lang: str = "en") -> dict:
    api_key = os.environ.get("WEATHER_API_KEY", "")

    if not api_key:
        print("\033[91mWARNING: WEATHER_API_KEY is missing from your .env file!\033[0m")

    if not location or "Mountain View" in location:
        location = "Nagpur"

    url = "http://api.openweathermap.org/data/2.5/weather"

    # 🟢 FIX: Passing the user's language directly to OpenWeather API
    params = {"q": location, "appid": api_key, "units": "metric", "lang": lang}

    r = requests.get(url, params=params, timeout=5)

    if r.status_code == 200:
        data = r.json()
        return {
            "temp": round(data['main']['temp'], 1),
            "hum": data['main']['humidity'],
            "wind": round(data['wind']['speed'] * 3.6, 1),
            "rain": round(data.get('rain', {}).get('1h', 0), 1),
            "cond": data['weather'][0]['main'] if lang == "en" else data['weather'][0].get('description', data['weather'][0]['main']).title()
        }
    else:
        raise Exception(f"OpenWeatherMap API failed: {r.status_code} - {r.text}")


def get_weather_forecast(location: str) -> pd.DataFrame:
    api_key = os.environ.get("WEATHER_API_KEY", "")

    if not location or "Mountain View" in location:
        location = "Nagpur"

    url = "http://api.openweathermap.org/data/2.5/forecast"
    params = {"q": location, "appid": api_key, "units": "metric"}

    r = requests.get(url, params=params, timeout=8)

    if r.status_code == 200:
        parsed = [
            {
                "Date": item['dt_txt'].split(" ")[0],
                "Temperature (°C)": round(item['main']['temp'], 1),
                "Humidity (%)": item['main']['humidity'],
                "Condition": item['weather'][0]['main']
            }
            for item in r.json()['list'][::8]
        ]
        return pd.DataFrame(parsed)
    else:
        raise Exception(f"OpenWeatherMap Forecast API failed: {r.status_code} - {r.text}")