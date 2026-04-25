package com.kisansaathi.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kisansaathi.app.R;
import com.kisansaathi.app.models.DailyWeather;

import java.util.ArrayList;
import java.util.List;

public class WeatherAdapter extends RecyclerView.Adapter<WeatherAdapter.ViewHolder> {

    private List<DailyWeather> weatherList = new ArrayList<>();

    public void setWeatherList(List<DailyWeather> newWeatherList) {
        this.weatherList = newWeatherList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_weather_day, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DailyWeather item = weatherList.get(position);
        holder.tvDate.setText(item.getDate());
        holder.tvCondition.setText(item.getCondition());
        holder.tvTemp.setText(item.getTemperature() + "°C");
    }

    @Override
    public int getItemCount() {
        return weatherList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvCondition, tvTemp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvCondition = itemView.findViewById(R.id.tv_condition);
            tvTemp = itemView.findViewById(R.id.tv_temp);
        }
    }
}