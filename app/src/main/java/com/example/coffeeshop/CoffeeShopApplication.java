package com.example.coffeeshop;

import android.app.Application;
import com.google.firebase.database.FirebaseDatabase;

public class CoffeeShopApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Enable Firebase offline persistence for your specific database
        FirebaseDatabase.getInstance("https://coffee-shop-9ac8a-default-rtdb.firebaseio.com/").setPersistenceEnabled(true);
    }
}
