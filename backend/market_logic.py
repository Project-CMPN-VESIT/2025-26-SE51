import os, requests
import pandas as pd
# Naya function import kiya hai
from .database.operations import fetch_nearby_mandis, save_market_prices, fetch_cached_prices, fetch_all_cached_prices

def get_market_prices(crop: str, user_lat: float = None, user_lon: float = None, state: str = "Maharashtra") -> pd.DataFrame:
    api_key = os.environ.get("MARKET_API_KEY", "")
    target_crop = crop.strip().title()
    resource_id = "9ef84268-d588-465a-a308-a864a43d0070"

    skip_radius = (user_lat is None or user_lon is None or user_lat == 0.0)
    db_mandis = fetch_nearby_mandis(user_lat, user_lon) if not skip_radius else []
    mandi_names_list = [m['name'] for m in db_mandis]

    api_records = []
    if api_key:
        crop_list = ["Cotton", "Cotton (Lint)"] if "Cotton" in target_crop else ["Soyabean", "Soybean"] if "Soyabean" in target_crop else [target_crop]
        for c_name in crop_list:
            params = {"api-key": api_key, "format": "json", "filters[state]": state, "filters[commodity]": c_name, "limit": 200}
            try:
                r = requests.get(f"https://api.data.gov.in/resource/{resource_id}", params=params, timeout=5)
                if r.status_code == 200:
                    api_records.extend(r.json().get("records", []))
            except: continue

    final_results = []
    if api_records:
        for r in api_records:
            api_mandi = r.get("market").strip()
            price = float(r.get("modal_price", 0))
            save_market_prices(api_mandi, target_crop, price)

            for mandi in db_mandis:
                db_name = mandi["name"].lower().strip()
                api_name = api_mandi.lower().strip()
                if db_name in api_name or api_name in db_name:
                    final_results.append({
                        "Mandi": api_mandi, "Price (₹/Quintal)": price,
                        "Distance (km)": round(mandi.get("distance", 0), 1), "Time": "Live"
                    })
                    break

    # Fallback 1: Check nearby cache
    if not final_results and mandi_names_list:
        cached_data = fetch_cached_prices(target_crop, mandi_names_list)
        if cached_data: final_results = cached_data

    # 🟢 ULTIMATE FALLBACK: Agar 200km mein kuch nahi mila, toh state-wide data uthao!
    if not final_results:
        final_results = fetch_all_cached_prices(target_crop)

    df = pd.DataFrame(final_results)
    if not df.empty:
        return df.sort_values(by=["Price (₹/Quintal)"], ascending=False).head(10).reset_index(drop=True)

    return pd.DataFrame()