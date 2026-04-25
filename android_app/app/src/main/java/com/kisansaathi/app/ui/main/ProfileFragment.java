package com.kisansaathi.app.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.kisansaathi.app.R;
import com.kisansaathi.app.data.prefs.SessionManager;
import com.kisansaathi.app.ui.auth.LoginActivity;
import com.kisansaathi.app.ui.onboarding.LanguageActivity;
import com.kisansaathi.app.ui.onboarding.LocationActivity;

public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        SessionManager session = new SessionManager(requireContext());

        view.findViewById(R.id.card_change_language).setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), LanguageActivity.class));
        });

        view.findViewById(R.id.card_change_location).setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), LocationActivity.class));
        });

        view.findViewById(R.id.card_personal_details).setOnClickListener(v -> {
            Toast.makeText(getContext(), "Personal details coming soon!", Toast.LENGTH_SHORT).show();
        });

        // 🟢 FIXED: Guest Mode Dynamic Text & Logic
        View logoutCard = view.findViewById(R.id.card_logout);
        boolean isGuest = session.isGuest();

        // Recursively find the TextView inside card_logout and change its text
        if (logoutCard instanceof ViewGroup) {
            updateTextDynamically((ViewGroup) logoutCard, isGuest ? "Login / Register" : "Logout");
        }

        logoutCard.setOnClickListener(v -> {
            boolean wasGuest = session.isGuest();
            session.logout(); // Clears all SharedPreferences

            Intent intent;
            if (wasGuest) {
                // Guest wants to login/register -> Send to LoginActivity
                intent = new Intent(getActivity(), LoginActivity.class);
            } else {
                // Normal user wants to logout -> Send to LanguageActivity
                intent = new Intent(getActivity(), LanguageActivity.class);
                Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
            }

            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });

        return view;
    }

    // Helper method to safely change text without needing XML ID changes
    private void updateTextDynamically(ViewGroup vg, String newText) {
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            if (child instanceof TextView) {
                ((TextView) child).setText(newText);
                return; // Stop after first textview is found
            } else if (child instanceof ViewGroup) {
                updateTextDynamically((ViewGroup) child, newText);
            }
        }
    }
}