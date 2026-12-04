package com.gojo.nuorderingsystem;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.Locale;

public class OrderSummary extends Activity {

    private final String[] flavors = {
            "Strawberry",
            "Chocolate",
            "Vanilla",
            "Cookies and Cream"
    };

    private final double[] prices = {
            55.00,
            60.00,
            50.00,
            65.00
    };

    private String shareContent = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_summary);

        String customer = getIntent().getStringExtra("customer_name");

        if (customer == null) {
            customer = "Customer";
        }

        TextView customerText = findViewById(R.id.summaryCustomer);
        customerText.setText("Customer: " + customer);

        LinearLayout summaryItems = findViewById(R.id.summaryItems);
        TextView totalText = findViewById(R.id.totalText);

        Button confirmButton = findViewById(R.id.confirmButton);
        Button shareButton = findViewById(R.id.shareButton);
        Button backButton = findViewById(R.id.backButton);

        StringBuilder orderDetails = new StringBuilder();

        orderDetails.append("NU ORDERING SYSTEM\n");
        orderDetails.append("ORDER SUMMARY\n\n");
        orderDetails.append("Customer: ").append(customer).append("\n\n");

        boolean hasOrder = false;

        try {

            JSONObject cart = new JSONObject(
                    getSharedPreferences("icecream_cart", MODE_PRIVATE)
                            .getString("cart", "{}")
            );

            double total = 0;
            int itemCount = 0;

            for (int i = 0; i < flavors.length; i++) {

                int quantity = cart.optInt(flavors[i], 0);

                if (quantity > 0) {

                    hasOrder = true;

                    double subtotal = quantity * prices[i];

                    total += subtotal;
                    itemCount++;

                    TextView item = new TextView(this);

                    item.setText(String.format(Locale.US,
                            "%s  x %d\n₱%.2f each     Subtotal: ₱%.2f", flavors[i], quantity, prices[i], subtotal
                    ));

                    item.setTextSize(15);
                    item.setTextColor(0xFF002D62);
                    item.setPadding(0, dp(12), 0, dp(12));

                    summaryItems.addView(item);

                    View line = new View(this);
                    line.setBackgroundColor(0xFFE0E0E0);

                    summaryItems.addView(line,
                            new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1)
                            ));

                    orderDetails.append(String.format(Locale.US, "%s x %d - ₱%.2f\n", flavors[i], quantity, subtotal
                    ));
                }
            }

            if (itemCount == 0) {

                TextView empty = new TextView(this);

                empty.setText(
                        "Your order is empty. Go back and select your favorite flavors."
                );

                empty.setTextSize(15);
                empty.setTextColor(0xFF777777);

                summaryItems.addView(empty);

                confirmButton.setEnabled(false);
                shareButton.setEnabled(false);

            } else {

                orderDetails.append(String.format(Locale.US, "\nTOTAL: ₱%.2f\n", total
                ));

                orderDetails.append("\nThank you for ordering!");

                shareContent = orderDetails.toString();

                confirmButton.setEnabled(true);
                shareButton.setEnabled(true);
            }

            totalText.setText(String.format(Locale.US, "Total: ₱%.2f", total
            ));

        } catch (Exception e) {

            totalText.setText("Total: ₱0.00");

            confirmButton.setEnabled(false);
            shareButton.setEnabled(false);

            Toast.makeText(this, "Unable to load order summary.", Toast.LENGTH_LONG).show();
        }

        shareButton.setOnClickListener(v -> {

            if (shareContent.isEmpty()) {

                Toast.makeText(this, "There is no order to share.", Toast.LENGTH_SHORT).show();

                return;
            }

            Toast.makeText(this, "Your order is ready to share!", Toast.LENGTH_SHORT).show();

            Intent shareIntent = new Intent(Intent.ACTION_SEND);

            shareIntent.setType("text/plain");

            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "NU Ordering System - Order Summary"
            );

            shareIntent.putExtra(Intent.EXTRA_TEXT, shareContent
            );

            Intent chooser = Intent.createChooser(
                    shareIntent, "Share your order using"
            );

            try {
                startActivity(chooser);

            } catch (Exception e) {

                Toast.makeText(this, "Unable to open sharing applications.", Toast.LENGTH_LONG).show();
            }
        });

        backButton.setOnClickListener(v -> {

            Intent intent = new Intent(OrderSummary.this, MainActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });

        confirmButton.setOnClickListener(v -> {

            getSharedPreferences("icecream_cart", MODE_PRIVATE).edit().remove("cart").apply();

            Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_LONG).show();

            finish();
        });
    }

    private int dp(int value) {

        return (int) (
                value * getResources().getDisplayMetrics().density + 0.5f
        );
    }
}
