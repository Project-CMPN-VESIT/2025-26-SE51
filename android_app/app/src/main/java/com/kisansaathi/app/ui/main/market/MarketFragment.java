package com.kisansaathi.app.ui.main.market;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.kisansaathi.app.R;
import com.kisansaathi.app.data.prefs.SessionManager;
import com.kisansaathi.app.models.MarketPrice;
import com.kisansaathi.app.network.RetrofitClient;
import com.kisansaathi.app.utils.LocalizationUtil;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MarketFragment extends Fragment {
    private AutoCompleteTextView spinnerCrop;
    private LinearLayout llResults, layoutEmptyState;
    private View scrollResults;
    private ProgressBar progressBar;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_market, container, false);
        sessionManager = new SessionManager(requireContext());

        spinnerCrop = v.findViewById(R.id.spinner_crop_detailed);
        llResults = v.findViewById(R.id.ll_market_results_detailed);
        layoutEmptyState = v.findViewById(R.id.layout_empty_state);
        scrollResults = v.findViewById(R.id.scroll_results);
        progressBar = v.findViewById(R.id.progress_bar_market);

        String[] crops = {getString(R.string.cotton), getString(R.string.soyabean), getString(R.string.tur), getString(R.string.chana), getString(R.string.wheat)};
        spinnerCrop.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, crops));

        v.findViewById(R.id.btn_get_market_prices).setOnClickListener(view -> fetchPrices(spinnerCrop.getText().toString()));
        v.findViewById(R.id.btn_retry_market).setOnClickListener(view -> fetchPrices(spinnerCrop.getText().toString()));

        fetchPrices(getString(R.string.cotton));
        return v;
    }

    private void fetchPrices(String selectedCropText) {
        Context context = getContext();
        if (context == null) return;

        // 🟢 NO MORE IF-ELSE JUNGLE! Clean Architecture FTW!
        String apiCropName = LocalizationUtil.getApiCrop(selectedCropText);
        String currentLang = LocalizationUtil.getLang();

        layoutEmptyState.setVisibility(View.GONE);
        llResults.removeAllViews();
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        RetrofitClient.getApiService(context)
                .getMarketPricesWithLocation(apiCropName, sessionManager.getLat(), sessionManager.getLon(), currentLang)
                .enqueue(new Callback<List<MarketPrice>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<MarketPrice>> call, @NonNull Response<List<MarketPrice>> response) {
                        if (!isAdded() || getContext() == null) return;
                        if (progressBar != null) progressBar.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                            renderUI(response.body());
                        } else {
                            showEmptyState();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<MarketPrice>> call, @NonNull Throwable t) {
                        if (!isAdded() || getContext() == null) return;
                        if (progressBar != null) progressBar.setVisibility(View.GONE);
                        showEmptyState();
                    }
                });
    }

    private void renderUI(List<MarketPrice> prices) {
        if (!isAdded() || getContext() == null) return;

        llResults.removeAllViews();
        if (prices == null || prices.isEmpty()) {
            showEmptyState();
            return;
        }
        LayoutInflater inflater = LayoutInflater.from(getContext());
        for (MarketPrice mp : prices) {
            View cardView = inflater.inflate(R.layout.item_market_price, llResults, false);
            TextView tvMandi = cardView.findViewById(R.id.tv_mandi_name);
            TextView tvPrice = cardView.findViewById(R.id.tv_price);
            TextView tvDetails = cardView.findViewById(R.id.tv_distance_time);

            // 🟢 Render Localized Mandi Name in UI
            tvMandi.setText(LocalizationUtil.localizeCity(mp.getMandi()));
            tvPrice.setText(getString(R.string.price_currency_format, mp.getPrice()));
            tvDetails.setText(getString(R.string.mandi_distance_time_format, mp.getDistance(), mp.getTime()));

            if (getString(R.string.live_tag).equalsIgnoreCase(mp.getTime())) {
                tvDetails.setTextColor(Color.parseColor("#4CAF50"));
            }
            llResults.addView(cardView);
        }
    }

    private void showEmptyState() {
        scrollResults.setVisibility(View.GONE);
        layoutEmptyState.setVisibility(View.VISIBLE);
    }
}