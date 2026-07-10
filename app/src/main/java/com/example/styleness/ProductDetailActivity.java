package com.example.styleness;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        String name = getIntent().getStringExtra("product_name");
        double price = getIntent().getDoubleExtra("product_price", 0.0);
        String imageUrl = getIntent().getStringExtra("product_image_url");
        String category = getIntent().getStringExtra("product_category");

        ImageView imageView = findViewById(R.id.detailImage);
        TextView nameView = findViewById(R.id.detailName);
        TextView priceView = findViewById(R.id.detailPrice);
        Button addToCart = findViewById(R.id.btnAddToCart);

        Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.ic_shirt)
                .into(imageView);
                
        nameView.setText(name);
        priceView.setText(String.format(Locale.getDefault(), "$%.2f", price));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        addToCart.setOnClickListener(v -> {
            if (mAuth.getCurrentUser() != null) {
                addProductToCart(new Product(name, category, price, imageUrl));
            } else {
                Toast.makeText(this, "Please login to add items to cart", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addProductToCart(Product product) {
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).collection("cart")
                .add(product)
                .addOnSuccessListener(documentReference -> {
                    new MaterialAlertDialogBuilder(ProductDetailActivity.this)
                            .setMessage("Added to cart")
                            .setPositiveButton("View Cart", (dialog, which) -> {
                                android.content.Intent intent = new android.content.Intent(ProductDetailActivity.this, MainActivity.class);
                                intent.putExtra("navigate_to", "cart");
                                startActivity(intent);
                            })
                            .setNegativeButton("Close", null)
                            .show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(ProductDetailActivity.this, "Failed to add to cart.", Toast.LENGTH_SHORT).show();
                });
    }
}