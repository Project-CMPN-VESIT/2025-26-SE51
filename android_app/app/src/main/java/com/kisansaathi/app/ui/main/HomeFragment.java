package com.kisansaathi.app.ui.main;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.kisansaathi.app.MainActivity;
import com.kisansaathi.app.R;

// YAHAN Galti thi! Sahi imports ye hain:
import com.kisansaathi.app.ui.main.market.MarketFragment;
import com.kisansaathi.app.ui.main.weather.WeatherFragment;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        View cardWeather = view.findViewById(R.id.card_weather);
        View cardMarket = view.findViewById(R.id.card_market);

        if (cardWeather != null) {
            cardWeather.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navigateToFragment(new WeatherFragment());
                }
            });
        }

        if (cardMarket != null) {
            cardMarket.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navigateToFragment(new MarketFragment());
                }
            });
        }

        return view;
    }

    private void navigateToFragment(androidx.fragment.app.Fragment fragment) {
        if (getActivity() != null) {
            getActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment) // Make sure ID matches your MainActivity's container
                    .addToBackStack(null) // Taki back dabane par wapas Home aaye, app band na ho
                    .commit();
        }
    }

}