package com.example.styleness;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class CategoriesFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_categories, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewCategories);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        List<String> categories = new ArrayList<>();
        categories.add("T-Shirts & Polos");
        categories.add("Hoodies & Sweatshirts");
        categories.add("Denim & Jeans");
        categories.add("Cargo & Casual Trousers");
        categories.add("Dresses & Skirts");
        categories.add("Jackets & Coats");
        categories.add("Sneakers & Athletics");
        categories.add("Leather Shoes & Boots");
        categories.add("Watches & Accessories");
        categories.add("Bags & Backpacks");
        categories.add("Hats & Caps");
        categories.add("Jewelry");

        CategoryAdapter adapter = new CategoryAdapter(categories);
        recyclerView.setAdapter(adapter);

        return view;
    }
}