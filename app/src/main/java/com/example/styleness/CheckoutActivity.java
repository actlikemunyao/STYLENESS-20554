package com.example.styleness;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CheckoutActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        Button btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        btnPlaceOrder.setOnClickListener(v -> {
            if (mAuth.getCurrentUser() != null) {
                placeOrder();
            } else {
                Toast.makeText(this, "Please login to place order", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void placeOrder() {
        String userId = mAuth.getCurrentUser().getUid();
        
        // 1. Get items from cart
        db.collection("users").document(userId).collection("cart")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        List<Product> items = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            items.add(doc.toObject(Product.class));
                        }
                        
                        // 2. Create order object
                        Map<String, Object> order = new HashMap<>();
                        order.put("items", items);
                        order.put("timestamp", System.currentTimeMillis());
                        order.put("status", "Placed");

                        // 3. Save to orders history
                        db.collection("users").document(userId).collection("orders")
                                .add(order)
                                .addOnSuccessListener(documentReference -> {
                                    // 4. Clear cart
                                    clearCart(userId, task.getResult());
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(CheckoutActivity.this, "Failed to place order.", Toast.LENGTH_SHORT).show();
                                });
                    } else {
                        Toast.makeText(CheckoutActivity.this, "Cart is empty.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void clearCart(String userId, Iterable<QueryDocumentSnapshot> cartDocs) {
        for (QueryDocumentSnapshot doc : cartDocs) {
            doc.getReference().delete();
        }
        Toast.makeText(this, "Order placed successfully! Cart cleared.", Toast.LENGTH_LONG).show();
        finish();
    }
}