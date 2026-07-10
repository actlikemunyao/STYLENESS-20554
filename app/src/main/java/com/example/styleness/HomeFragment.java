package com.example.styleness;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.auth.FirebaseAuth;
import android.text.Editable;
import android.text.TextWatcher;
import com.google.android.material.textfield.TextInputEditText;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.bumptech.glide.Glide;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private ProductAdapter adapter;
    private List<Product> productList;
    private List<Product> filteredList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        productList = new ArrayList<>();
        filteredList = new ArrayList<>();
        
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewFeatured);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));

        adapter = new ProductAdapter(filteredList);
        adapter.setOnAddToCartListener(product -> addProductToCart(product));
        recyclerView.setAdapter(adapter);

        ImageView bannerImage = view.findViewById(R.id.bannerImage);
        Glide.with(this)
                .load("https://images.unsplash.com/photo-1441986300917-64674bd600d8?q=80&w=1000&auto=format&fit=crop")
                .into(bannerImage);

        setupTrendingCategories(view);

        TextInputEditText etSearch = view.findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        fetchProductsFromFirestore();

        return view;
    }

    private void setupTrendingCategories(View view) {
        RecyclerView trendingRv = view.findViewById(R.id.recyclerViewTrendingCategories);
        trendingRv.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        List<TrendingCategory> trendingCategories = new ArrayList<>();
        trendingCategories.add(new TrendingCategory("Men's Clothes", R.drawable.ic_shirt));
        trendingCategories.add(new TrendingCategory("Women's Clothes", R.drawable.ic_shirt));
        trendingCategories.add(new TrendingCategory("Shoes", R.drawable.ic_shoes));
        trendingCategories.add(new TrendingCategory("Accessories", R.drawable.ic_launcher_foreground));

        TrendingCategoryAdapter trendingAdapter = new TrendingCategoryAdapter(trendingCategories);
        trendingRv.setAdapter(trendingAdapter);
    }

    private void filterProducts(String query) {
        filteredList.clear();
        if (query.isEmpty()) {
            filteredList.addAll(productList);
        } else {
            for (Product product : productList) {
                if (product.getName().toLowerCase().contains(query.toLowerCase())) {
                    filteredList.add(product);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void fetchProductsFromFirestore() {
        db.collection("products")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        productList.clear();
                        if (task.getResult().isEmpty()) {
                            android.util.Log.d("FirestoreDebug", "Collection 'products' is EMPTY");
                            Toast.makeText(getContext(), "No products found in database", Toast.LENGTH_LONG).show();
                        } else {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Product product = document.toObject(Product.class);
                                productList.add(product);
                                android.util.Log.d("FirestoreDebug", "Loaded: " + product.getName());
                            }
                        }
                        filterProducts(""); // Initial load
                    } else {
                        android.util.Log.e("FirestoreDebug", "Error getting products: ", task.getException());
                        Toast.makeText(getContext(), "Error loading products: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void addProductToCart(Product product) {
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(getContext(), "Please login to add to cart", Toast.LENGTH_SHORT).show();
            return;
        }
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).collection("cart")
                .add(product)
                .addOnSuccessListener(documentReference -> {
                    new MaterialAlertDialogBuilder(getContext())
                            .setMessage("Added to cart")
                            .setPositiveButton("View Cart", (dialog, which) -> {
                                if (getActivity() instanceof MainActivity) {
                                    com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
                                    bottomNav.setSelectedItemId(R.id.nav_cart);
                                }
                            })
                            .setNegativeButton("Close", null)
                            .show();
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to add to cart", Toast.LENGTH_SHORT).show());
    }
}