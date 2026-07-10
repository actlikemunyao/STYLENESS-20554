package com.example.styleness;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CartFragment extends Fragment {

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private ProductAdapter adapter;
    private List<Product> cartList;
    private List<String> cartDocIds; // Store document IDs to delete from Firestore

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        cartList = new ArrayList<>();
        cartDocIds = new ArrayList<>();

        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewCart); // Ensure this ID exists in fragment_cart.xml
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            adapter = new ProductAdapter(cartList, position -> removeFromCart(position));
            recyclerView.setAdapter(adapter);
        }

        if (mAuth.getCurrentUser() != null) {
            loadCartFromFirestore();
        } else {
            Toast.makeText(getContext(), "Please login to see your cart", Toast.LENGTH_SHORT).show();
        }

        Button btnCheckout = view.findViewById(R.id.btnCheckout);
        btnCheckout.setOnClickListener(v -> {
            if (cartList.isEmpty()) {
                Toast.makeText(getContext(), "Your cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(getContext(), CheckoutActivity.class);
            startActivity(intent);
        });

        return view;
    }

    private void loadCartFromFirestore() {
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).collection("cart")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        cartList.clear();
                        cartDocIds.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Product product = document.toObject(Product.class);
                            cartList.add(product);
                            cartDocIds.add(document.getId());
                        }
                        if (adapter != null) adapter.notifyDataSetChanged();
                    }
                });
    }

    private void removeFromCart(int position) {
        if (mAuth.getCurrentUser() == null) return;
        
        Toast.makeText(getContext(), "Removing item...", Toast.LENGTH_SHORT).show();
        
        String userId = mAuth.getCurrentUser().getUid();
        String docId = cartDocIds.get(position);

        db.collection("users").document(userId).collection("cart").document(docId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    cartList.remove(position);
                    cartDocIds.remove(position);
                    adapter.notifyItemRemoved(position);
                    adapter.notifyItemRangeChanged(position, cartList.size());
                    Toast.makeText(getContext(), "Item removed", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to remove item", Toast.LENGTH_SHORT).show());
    }
}