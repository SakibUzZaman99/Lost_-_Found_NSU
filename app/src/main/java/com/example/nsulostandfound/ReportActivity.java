package com.example.nsulostandfound;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.example.nsulostandfound.databinding.ActivityReportBinding;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashSet;
import java.util.Set;

public class ReportActivity extends AppCompatActivity {

    ActivityReportBinding binding;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityReportBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);

        db = FirebaseFirestore.getInstance();
        binding.reportProgressBar.setVisibility(View.GONE);

        loadReport();
    }

    private void loadReport() {
        binding.reportProgressBar.setVisibility(View.VISIBLE);
        db.collection("items")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        int totalItems = 0;
                        int totalLost = 0;
                        int totalFound = 0;
                        Set<String> distinctItemNames = new HashSet<>();
                        Set<String> distinctLocations = new HashSet<>();

                        for (QueryDocumentSnapshot document : task.getResult()) {
                            totalItems++;
                            String radio = document.getString("radio");
                            String name = document.getString("name");
                            String location = document.getString("location");

                            if ("lost".equalsIgnoreCase(radio)) {
                                totalLost++;
                            } else if ("found".equalsIgnoreCase(radio)) {
                                totalFound++;
                            }

                            if (name != null && !name.trim().isEmpty()) {
                                distinctItemNames.add(name.trim());
                            }
                            if (location != null && !location.trim().isEmpty()) {
                                distinctLocations.add(location.trim());
                            }
                        }

                        binding.totalItemsValue.setText(String.valueOf(totalItems));
                        binding.totalLostValue.setText(String.valueOf(totalLost));
                        binding.totalFoundValue.setText(String.valueOf(totalFound));
                        binding.distinctItemsValue.setText(String.valueOf(distinctItemNames.size()));
                        binding.distinctLocationsValue.setText(String.valueOf(distinctLocations.size()));

                        binding.reportProgressBar.setVisibility(View.GONE);
                    } else {
                        binding.reportProgressBar.setVisibility(View.GONE);
                        Toast.makeText(getApplicationContext(), "Error loading report", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}


