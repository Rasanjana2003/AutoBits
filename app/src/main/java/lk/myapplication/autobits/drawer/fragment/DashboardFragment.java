package lk.myapplication.autobits.drawer.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import lk.myapplication.autobits.R;

public class DashboardFragment extends Fragment {
    private TextView txtTotalUsers, txtTotalProducts, txtTotalEarnings;
    private BarChart barChart;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        txtTotalUsers = view.findViewById(R.id.db_text1);
        txtTotalProducts = view.findViewById(R.id.db_text2);
        txtTotalEarnings = view.findViewById(R.id.db_text3);
        barChart = view.findViewById(R.id.db_bar_chart);

        db = FirebaseFirestore.getInstance();

        loadDashboardData();
        loadProductQuantities();

        return view;
    }

    private void loadDashboardData() {
        db.collection("users").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                txtTotalUsers.setText("Total Users: " + task.getResult().size());
            } else {
                Toast.makeText(getContext(), "Failed to load users", Toast.LENGTH_SHORT).show();
            }
        });

        db.collection("product").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                txtTotalProducts.setText("Total Products: " + task.getResult().size());
            } else {
                Toast.makeText(getContext(), "Failed to load products", Toast.LENGTH_SHORT).show();
            }
        });

        db.collection("orders").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                double totalEarnings = 0.0;
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Double price = document.getDouble("totalPrice");
                    if (price != null) {
                        totalEarnings += price;
                    }
                }
                txtTotalEarnings.setText("Total Earnings: Rs" + String.format("%.2f", totalEarnings));
            } else {
                Toast.makeText(getContext(), "Failed to load earnings", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadProductQuantities() {
        db.collection("product").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                List<ProductQuantity> productQuantityList = new ArrayList<>();

                for (QueryDocumentSnapshot document : task.getResult()) {
                    String name = document.getString("name");
                    Long availableQuantity = document.getLong("quantity");

                    if (name != null && availableQuantity != null) {
                        productQuantityList.add(new ProductQuantity(name, availableQuantity));
                    }
                }

                Collections.sort(productQuantityList, Comparator.comparing(ProductQuantity::getAvailableQuantity).reversed());

                List<ProductQuantity> top5Products = productQuantityList.subList(0, Math.min(5, productQuantityList.size()));

                setupBarChart(top5Products);
            }
        });
    }

    private void setupBarChart(List<ProductQuantity> topProducts) {
        Log.i("autobitslog", "load chart");
        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        for (int i = 0; i < topProducts.size(); i++) {
            entries.add(new BarEntry(i, topProducts.get(i).getAvailableQuantity()));
            labels.add(topProducts.get(i).getName());
        }

        BarDataSet dataSet = new BarDataSet(entries, "Product Available Quantities");
        dataSet.setColor(getResources().getColor(android.R.color.holo_blue_dark));

//        XAxis xAxis = barChart.getXAxis();
//        xAxis.setGranularity(1f);
//        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
//        xAxis.setLabelRotationAngle(-35);
//        xAxis.setDrawGridLines(false);
//        xAxis.setLabelCount(topProducts.size());
//        xAxis.setAvoidFirstLastClipping(true);

//        Legend legend = barChart.getLegend();
//        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
//        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.LEFT);
//        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
//        legend.setWordWrapEnabled(true);
//        legend.setTextSize(12f);
//        legend.setXEntrySpace(5f);
//        legend.setYEntrySpace(5f);
//        legend.setDrawInside(true);


        BarData barData = new BarData(dataSet);
        barChart.setData(barData);
        barChart.getDescription().setEnabled(false);
        barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        barChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        barChart.getXAxis().setGranularity(1f);
        barChart.getXAxis().setGranularityEnabled(true);
        barChart.invalidate();
    }

    private static class ProductQuantity {
        private String name;
        private long availableQuantity;

        public ProductQuantity(String name, long availableQuantity) {
            this.name = name;
            this.availableQuantity = availableQuantity;
        }

        public String getName() {
            return name;
        }

        public long getAvailableQuantity() {
            return availableQuantity;
        }
    }
}
