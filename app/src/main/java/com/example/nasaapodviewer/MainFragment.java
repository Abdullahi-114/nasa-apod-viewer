package com.example.nasaapodviewer;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

/**
 * Home fragment. Shows welcome text and last viewed date.
 */
public class MainFragment extends Fragment {

    private TextView lastDateTextView;

    public MainFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View rootView = inflater.inflate(R.layout.fragment_main, container, false);

        TextView welcomeTextView = rootView.findViewById(R.id.text_welcome);
        lastDateTextView = rootView.findViewById(R.id.text_last_date);
        Button goSearchButton = rootView.findViewById(R.id.button_go_search);

        updateLastDateText();

        goSearchButton.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), SearchActivity.class);
            startActivity(intent);
        });

        return rootView;
    }

    private void updateLastDateText() {
        SharedPreferences prefs = requireActivity()
                .getSharedPreferences("apod_prefs", Context.MODE_PRIVATE);

        String lastDate = prefs.getString("last_date", null);

        if (lastDate == null) {
            lastDateTextView.setText("Last viewed date: (none yet)");
        } else {
            lastDateTextView.setText("Last viewed date: " + lastDate);
        }
    }
}
