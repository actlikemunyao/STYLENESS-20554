package com.example.styleness;

public class Product {
    private String name;
    private String category;
    private double price;
    private String imageUrl;

    // Required no-argument constructor for Firestore
    public Product() {}

    public Product(String name, String category, double price, String imageUrl) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.imageUrl = imageUrl;
    }

    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public String getImageUrl() { return imageUrl; }
}