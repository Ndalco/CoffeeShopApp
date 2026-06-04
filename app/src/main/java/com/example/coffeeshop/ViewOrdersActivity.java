package com.example.coffeeshop;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ViewOrdersActivity extends AppCompatActivity {

    private RecyclerView rvOrders;
    private OrderAdapter adapter;
    private List<Order> orderList;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_orders);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.viewOrdersMain), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        rvOrders = findViewById(R.id.rvOrders);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));

        orderList = new ArrayList<>();
        adapter = new OrderAdapter(orderList);
        rvOrders.setAdapter(adapter);

        mDatabase = FirebaseDatabase.getInstance("https://coffee-shop-9ac8a-default-rtdb.firebaseio.com/").getReference("orders");
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                android.util.Log.d("FirebaseData", "Data received! Count: " + snapshot.getChildrenCount());
                orderList.clear();
                if (!snapshot.exists()) {
                    Toast.makeText(ViewOrdersActivity.this, "No orders found in database.", Toast.LENGTH_SHORT).show();
                }
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Order order = postSnapshot.getValue(Order.class);
                    if (order != null) {
                        orderList.add(order);
                    }
                }
                Collections.reverse(orderList);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                String errorMessage = "Database Error: " + error.getMessage();
                if (error.getCode() == DatabaseError.PERMISSION_DENIED) {
                    errorMessage = "Permission Denied! Check your Firebase Rules.";
                }
                Toast.makeText(ViewOrdersActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                android.util.Log.e("FirebaseData", "Error: " + error.getDetails() + " | " + error.getMessage());
            }
        });
    }
}
