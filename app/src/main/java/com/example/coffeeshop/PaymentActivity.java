package com.example.coffeeshop;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PaymentActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_payment);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.paymentMain), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        RadioGroup rgPaymentOptions = findViewById(R.id.rgPaymentOptions);
        Button btnPayNow = findViewById(R.id.btnPayNow);

        String invoiceText = getIntent().getStringExtra("invoice_text");

        btnPayNow.setOnClickListener(v -> {
            int selectedId = rgPaymentOptions.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show();
                return;
            }

            String paymentMethod = "";
            if (selectedId == R.id.rbMpesa) paymentMethod = "M-Pesa";
            else if (selectedId == R.id.rbCash) paymentMethod = "Cash on Delivery";
            else if (selectedId == R.id.rbCard) paymentMethod = "Credit/Debit Card";

            // Simulate payment processing
            Toast.makeText(this, "Processing payment via " + paymentMethod + "...", Toast.LENGTH_SHORT).show();

            // After "payment", redirect to invoice
            String updatedInvoice = invoiceText.replace("Status: PAYMENT PENDING", "Status: PAID via " + paymentMethod);
            
            Intent intent = new Intent(PaymentActivity.this, InvoiceActivity.class);
            intent.putExtra("invoice_text", updatedInvoice);
            startActivity(intent);
            finish();
        });
    }
}
