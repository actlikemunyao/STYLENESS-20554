package com.example.styleness;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        String name = getIntent().getStringExtra("product_name");
        double price = getIntent().getDoubleExtra("product_price", 0.0);
        String imageUrl = getIntent().getStringExtra("product_image_url");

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

        addToCart.setOnClickListener(v -> Toast.makeText(this, "Added to cart!", Toast.LENGTH_SHORT).show());
    }
}