package com.gojo.nuorderingsystem;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

public class Dashboard extends Activity {

    private final String[] flavors = {
            "Chocolate",
            "Vanilla",
            "Strawberry",
            "Cookies and Cream"
    };

    private final boolean[] selected = new boolean[4];

    private Button[] selectButtons;

    private String customerName = "Customer";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        customerName = getIntent().getStringExtra("customer_name");

        if (customerName == null || customerName.trim().isEmpty()) {
            customerName = "Customer";
        }

        TextView welcome = findViewById(R.id.welcomeText);
        welcome.setText("Welcome, " + customerName + "!");

        selectButtons = new Button[] {
                findViewById(R.id.selectChocolateButton),
                findViewById(R.id.selectVanillaButton),
                findViewById(R.id.selectStrawberryButton),
                findViewById(R.id.selectCookiesCreamButton)
        };

        for (int i = 0; i < selectButtons.length; i++) {

            final int index = i;

            selectButtons[i].setOnClickListener(v -> {

                selected[index] = !selected[index];

                if (selected[index]) {
                    selectButtons[index].setText("SELECTED");
                } else {
                    selectButtons[index].setText("SELECT");
                }

            });
        }

        Button addOrder = findViewById(R.id.addOrderButton);
        Button viewOrder = findViewById(R.id.viewOrderButton);

        addOrder.setOnClickListener(v -> addSelectedItems());

        viewOrder.setOnClickListener(v -> {

            Intent intent = new Intent(this, OrderSummary.class);

            intent.putExtra("customer_name", customerName);

            startActivity(intent);
        });
    }

    private void addSelectedItems() {

        try {

            JSONObject cart = new JSONObject(
                    getSharedPreferences("icecream_cart", MODE_PRIVATE)
                            .getString("cart", "{}"));

            int added = 0;

            for (int i = 0; i < flavors.length; i++) {

                if (selected[i]) {

                    int existing = cart.optInt(flavors[i], 0);

                    cart.put(flavors[i], existing + 1);

                    selected[i] = false;

                    selectButtons[i].setText("SELECT");

                    added++;
                }
            }

            if (added == 0) {

                Toast.makeText(this,
                        "Please select at least one flavor.",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            getSharedPreferences("icecream_cart", MODE_PRIVATE)
                    .edit()
                    .putString("cart", cart.toString())
                    .apply();

            Toast.makeText(this,
                    added + " flavor(s) added to your order!",
                    Toast.LENGTH_SHORT).show();

        } catch (Exception e) {

            Toast.makeText(this,
                    "Unable to add items. Please try again.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}