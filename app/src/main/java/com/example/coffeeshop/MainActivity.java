package com.example.coffeeshop;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private int quantity = 0;
    private TextView tvQuantity;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        // Initialize Firebase with your specific URL
        mDatabase = FirebaseDatabase.getInstance("https://coffee-shop-9ac8a-default-rtdb.firebaseio.com/").getReference();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvQuantity = findViewById(R.id.tvQuantity);
        Button btnPlus = findViewById(R.id.btnPlus);
        Button btnMinus = findViewById(R.id.btnMinus);
        Button btnOrder = findViewById(R.id.btnOrder);
        Button btnViewOrders = findViewById(R.id.btnViewOrders);

        btnPlus.setOnClickListener(v -> increment());
        btnMinus.setOnClickListener(v -> decrement());
        btnOrder.setOnClickListener(v -> submitOrder());
        btnViewOrders.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ViewOrdersActivity.class);
            startActivity(intent);
        });
    }

    private void submitOrder() {
        EditText etName = findViewById(R.id.etName);
        String name = etName.getText().toString();

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
            return;
        }

        if (quantity == 0) {
            Toast.makeText(this, "Please select at least 1 coffee", Toast.LENGTH_SHORT).show();
            return;
        }

        CheckBox cbChapati = findViewById(R.id.cbChapati);
        CheckBox cbBiscuit = findViewById(R.id.cbBiscuit);
        CheckBox cbMandazi = findViewById(R.id.cbMandazi);
        CheckBox cbSamosa = findViewById(R.id.cbSamosa);
        CheckBox cbCake = findViewById(R.id.cbCake);

        Map<String, Boolean> toppings = new HashMap<>();
        toppings.put("Chapati", cbChapati.isChecked());
        toppings.put("Biscuit", cbBiscuit.isChecked());
        toppings.put("Mandazi", cbMandazi.isChecked());
        toppings.put("Samosa", cbSamosa.isChecked());
        toppings.put("Cake", cbCake.isChecked());

        int price = calculatePrice(cbChapati.isChecked(), cbBiscuit.isChecked(), cbMandazi.isChecked(), cbSamosa.isChecked(), cbCake.isChecked());
        
        Toast.makeText(this, "Processing order...", Toast.LENGTH_SHORT).show();

        // Prepare Invoice Summary
        String message = createOrderSummary(name, price, cbChapati.isChecked(), cbBiscuit.isChecked(), cbMandazi.isChecked(), cbSamosa.isChecked(), cbCake.isChecked());
        
        // Save to Firebase (happens in background)
        Order order = new Order(name, quantity, price, toppings);
        String orderId = mDatabase.child("orders").push().getKey();
        if (orderId != null) {
            mDatabase.child("orders").child(orderId).setValue(order)
                .addOnFailureListener(e -> {
                    android.util.Log.e("FirebaseSave", "Failed to save order: " + e.getMessage());
                });
        }

        // Redirect to PaymentActivity immediately
        Intent intent = new Intent(MainActivity.this, PaymentActivity.class);
        intent.putExtra("invoice_text", message);
        startActivity(intent);
        
        resetOrder();
    }

    private void resetOrder() {
        quantity = 0;
        displayQuantity();
        ((EditText)findViewById(R.id.etName)).setText("");
        ((CheckBox)findViewById(R.id.cbChapati)).setChecked(false);
        ((CheckBox)findViewById(R.id.cbBiscuit)).setChecked(false);
        ((CheckBox)findViewById(R.id.cbMandazi)).setChecked(false);
        ((CheckBox)findViewById(R.id.cbSamosa)).setChecked(false);
        ((CheckBox)findViewById(R.id.cbCake)).setChecked(false);
    }

    private int calculatePrice(boolean hasChapati, boolean hasBiscuit, boolean hasMandazi, boolean hasSamosa, boolean hasCake) {
        int basePrice = 5;
        if (hasChapati) basePrice += 1;
        if (hasBiscuit) basePrice += 2;
        if (hasMandazi) basePrice += 1;
        if (hasSamosa) basePrice += 2;
        if (hasCake) basePrice += 3;

        return quantity * basePrice;
    }

    private String createOrderSummary(String name, int price, boolean hasChapati, boolean hasBiscuit, boolean hasMandazi, boolean hasSamosa, boolean hasCake) {
        StringBuilder summary = new StringBuilder();
        summary.append("--------------------------------\n");
        summary.append("       COFFEE SHOP INVOICE      \n");
        summary.append("--------------------------------\n");
        summary.append("Customer: ").append(name).append("\n");
        summary.append("Quantity: ").append(quantity).append("\n\n");
        summary.append("Items Ordered:\n");
        summary.append("- ").append(quantity).append(" x Coffee\n");
        
        if (hasChapati) summary.append("- Side: Chapati ($1)\n");
        if (hasBiscuit) summary.append("- Side: Biscuit ($2)\n");
        if (hasMandazi) summary.append("- Side: Mandazi ($1)\n");
        if (hasSamosa) summary.append("- Side: Samosa ($2)\n");
        if (hasCake) summary.append("- Side: Cake ($3)\n");
        
        summary.append("\n--------------------------------\n");
        summary.append("TOTAL AMOUNT: $").append(price).append("\n");
        summary.append("--------------------------------\n");
        summary.append("Status: PAYMENT PENDING\n");
        summary.append("Thank you for your order!");
        
        return summary.toString();
    }

    private void increment() {
        if (quantity == 100) {
            Toast.makeText(this, "You cannot order more than 100 coffees", Toast.LENGTH_SHORT).show();
            return;
        }
        quantity++;
        displayQuantity();
    }

    private void decrement() {
        if (quantity == 0) {
            Toast.makeText(this, "You cannot order less than 0 coffees", Toast.LENGTH_SHORT).show();
            return;
        }
        quantity--;
        displayQuantity();
    }

    private void displayQuantity() {
        tvQuantity.setText(String.valueOf(quantity));
    }
}