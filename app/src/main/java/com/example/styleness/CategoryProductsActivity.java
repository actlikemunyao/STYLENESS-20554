package com.example.styleness;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CategoryProductsActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private ProductAdapter adapter;
    private List<Product> productList;
    private String categoryName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_products);

        categoryName = getIntent().getStringExtra("category_name");
        TextView titleView = findViewById(R.id.categoryTitle);
        titleView.setText(categoryName);

        db = FirebaseFirestore.getInstance();
        productList = new ArrayList<>();
        
        RecyclerView recyclerView = findViewById(R.id.recyclerViewCategoryProducts);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new ProductAdapter(productList);
        recyclerView.setAdapter(adapter);

        fetchCategoryProducts();
    }

    private void fetchCategoryProducts() {
        db.collection("products")
                .whereEqualTo("category", categoryName)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        productList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Product product = document.toObject(Product.class);
                            productList.add(product);
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }
}