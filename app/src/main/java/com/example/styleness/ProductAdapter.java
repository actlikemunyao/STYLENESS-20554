package com.example.styleness;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> productList;
    private OnItemRemoveListener removeListener;
    private OnAddToCartListener addToCartListener;

    public interface OnItemRemoveListener {
        void onRemove(int position);
    }

    public interface OnAddToCartListener {
        void onAdd(Product product);
    }

    public ProductAdapter(List<Product> productList) {
        this.productList = productList;
    }

    public ProductAdapter(List<Product> productList, OnItemRemoveListener removeListener) {
        this.productList = productList;
        this.removeListener = removeListener;
    }

    public void setOnAddToCartListener(OnAddToCartListener listener) {
        this.addToCartListener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.nameTextView.setText(product.getName());
        holder.priceTextView.setText(String.format(Locale.getDefault(), "$%.2f", product.getPrice()));
        
        // Clear existing image to prevent reusing old images during recycling
        Glide.with(holder.itemView.getContext()).clear(holder.productImageView);

        Glide.with(holder.itemView.getContext())
                .load(product.getImageUrl())
                .centerCrop()
                .placeholder(R.drawable.ic_shirt)
                .error(R.drawable.ic_shirt)
                .into(holder.productImageView);

        if (removeListener != null) {
            holder.btnRemove.setVisibility(View.VISIBLE);
            holder.btnRemove.setOnClickListener(v -> {
                android.widget.Toast.makeText(v.getContext(), "Trash icon clicked!", android.widget.Toast.LENGTH_SHORT).show();
                int adapterPos = holder.getAdapterPosition();
                if (adapterPos != RecyclerView.NO_POSITION) {
                    removeListener.onRemove(adapterPos);
                }
            });
        } else {
            holder.btnRemove.setVisibility(View.GONE);
        }

        if (addToCartListener != null) {
            holder.btnAddToCartQuick.setVisibility(View.VISIBLE);
            holder.btnAddToCartQuick.setOnClickListener(v -> addToCartListener.onAdd(product));
        } else {
            holder.btnAddToCartQuick.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ProductDetailActivity.class);
            intent.putExtra("product_name", product.getName());
            intent.putExtra("product_price", product.getPrice());
            intent.putExtra("product_image_url", product.getImageUrl());
            intent.putExtra("product_category", product.getCategory());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView productImageView;
        TextView nameTextView;
        TextView priceTextView;
        View btnRemove;
        View btnAddToCartQuick;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productImageView = itemView.findViewById(R.id.productImage);
            nameTextView = itemView.findViewById(R.id.productName);
            priceTextView = itemView.findViewById(R.id.productPrice);
            btnRemove = itemView.findViewById(R.id.btnRemove);
            btnAddToCartQuick = itemView.findViewById(R.id.btnAddToCartQuick);
        }
    }
}