package com.example.coffeeshop;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class InvoiceActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_invoice);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.invoiceMain), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView tvInvoiceContent = findViewById(R.id.tvInvoiceContent);
        Button btnDone = findViewById(R.id.btnDone);

        String invoiceText = getIntent().getStringExtra("invoice_text");
        if (invoiceText != null) {
            tvInvoiceContent.setText(invoiceText);
        }

        btnDone.setOnClickListener(v -> finish());
    }
}
