package com.example.styleness;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewFeatured);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));

        List<Product> featuredProducts = new ArrayList<>();
        
        // Curated images to match the streetwear/urban vibe of your provided cargo trousers
        featuredProducts.add(new Product("Urban Cargo Jeans", "Trousers", 85.00, 
                "https://images.unsplash.com/photo-1624373401503-455b508f7783?q=80&w=600&auto=format&fit=crop"));
        
        featuredProducts.add(new Product("Oversized Streetwear Tee", "Shirts", 35.00, 
                "https://images.unsplash.com/photo-1576566588028-4147f3842f27?q=80&w=600&auto=format&fit=crop"));
        
        featuredProducts.add(new Product("Casual Street Dress", "Dresses", 65.00, 
                "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?q=80&w=600&auto=format&fit=crop"));
        
        featuredProducts.add(new Product("White Classic Kicks", "Shoes", 95.00, 
                "https://images.unsplash.com/photo-1549298916-b41d501d3772?q=80&w=600&auto=format&fit=crop"));

        featuredProducts.add(new Product("Modern Graphic Hoodie", "Shirts", 55.00, 
                "https://images.unsplash.com/photo-1556821840-3a63f95609a7?q=80&w=600&auto=format&fit=crop"));

        featuredProducts.add(new Product("Utility Joggers", "Trousers", 75.00, 
                "https://images.unsplash.com/photo-1552902865-b72c031ac5ea?q=80&w=600&auto=format&fit=crop"));

        ProductAdapter adapter = new ProductAdapter(featuredProducts);
        recyclerView.setAdapter(adapter);

        return view;
    }
}