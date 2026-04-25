package com.kisansaathi.app.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.kisansaathi.app.R;
import com.kisansaathi.app.models.MarketPrice;
import java.util.ArrayList;
import java.util.List;

public class MarketPriceAdapter extends RecyclerView.Adapter<MarketPriceAdapter.ViewHolder> {

    private List<MarketPrice> priceList = new ArrayList<>();

    public void setPriceList(List<MarketPrice> newList) {
        this.priceList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_market_price, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MarketPrice item = priceList.get(position);
        holder.tvMandiName.setText(item.getMandi());
        holder.tvPrice.setText("₹ " + item.getPrice());

        // Single TextView for Distance and Time
        String details = item.getDistance() + " km • " + item.getTime();
        holder.tvDetails.setText(details);

        // Color logic based on "Live" status inside the string
        if (item.getTime() != null && item.getTime().equalsIgnoreCase("Live")) {
            holder.tvDetails.setTextColor(Color.parseColor("#4CAF50")); // Green
        } else {
            holder.tvDetails.setTextColor(Color.parseColor("#757575")); // Grey
        }
    }

    @Override
    public int getItemCount() { return priceList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMandiName, tvPrice, tvDetails;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMandiName = itemView.findViewById(R.id.tv_mandi_name);
            tvPrice = itemView.findViewById(R.id.tv_price);
            tvDetails = itemView.findViewById(R.id.tv_distance_time); // Correct ID from XML
        }
    }
}