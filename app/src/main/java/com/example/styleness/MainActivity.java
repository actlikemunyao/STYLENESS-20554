package com.example.styleness;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Automatic Sync: Every time you build and run, we check if the data version changed.
        // If you want to force a refresh after changing code, increase the 'DATA_VERSION' number below.
        int DATA_VERSION = 2; // Change this to 2, 3, 4... to auto-refresh the store on build
        
        android.content.SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        int savedVersion = prefs.getInt("last_data_version", 0);

        if (DATA_VERSION > savedVersion) {
            clearAndPopulateProducts();
            prefs.edit().putInt("last_data_version", DATA_VERSION).apply();
            Toast.makeText(this, "Updating store database...", Toast.LENGTH_SHORT).show();
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (itemId == R.id.nav_categories) {
                selectedFragment = new CategoriesFragment();
            } else if (itemId == R.id.nav_messenger) {
                selectedFragment = new MessengerFragment();
            } else if (itemId == R.id.nav_cart) {
                selectedFragment = new CartFragment();
            } else if (itemId == R.id.nav_account) {
                selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            return true;
        });

        // Handle navigation from other activities
        handleIntent(getIntent());
    }

    @Override
    protected void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(android.content.Intent intent) {
        if (intent != null && "cart".equals(intent.getStringExtra("navigate_to"))) {
            BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
            bottomNav.setSelectedItemId(R.id.nav_cart);
        }
    }

    public void clearAndPopulateProducts() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        android.util.Log.d("FirestoreDebug", "Starting clearAndPopulateProducts...");
        
        db.collection("products").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                List<Task<Void>> deleteTasks = new ArrayList<>();
                for (QueryDocumentSnapshot doc : task.getResult()) {
                    deleteTasks.add(doc.getReference().delete());
                }

                // Wait for ALL deletions to finish before uploading new ones
                Tasks.whenAll(deleteTasks).addOnCompleteListener(allDeleted -> {
                    android.util.Log.d("FirestoreDebug", "Cleanup complete. Uploading fresh data...");
                    uploadFreshProducts(db);
                });
            } else {
                android.util.Log.e("FirestoreDebug", "Failed to clear collection: ", task.getException());
            }
        });
    }

    private void uploadFreshProducts(FirebaseFirestore db) {
        List<Product> realProducts = new ArrayList<>();
        android.util.Log.d("FirestoreDebug", "Uploading fresh products...");

        // MEN'S CLOTHES
        realProducts.add(new Product("Nike Tech Fleece Hoodie", "Men's Clothes", 130.00, "https://images.unsplash.com/photo-1556821840-3a63f95609a7?q=80&w=600&auto=format&fit=crop"));
        realProducts.add(new Product("Bape zip up hoodie", "Men's Clothes", 35.00, "https://image.goat.com/transform/v1/attachments/product_template_additional_pictures/images/079/989/264/original/1035658_03.jpg.jpeg?action=crop&width=750"));
        realProducts.add(new Product("Amiri denim jeans", "Men's Clothes", 85.00, "https://www.onudesignerwear.com/images/amiri-skinny-painter-jeans-aged-black-p15685-23343_image.jpg"));
        realProducts.add(new Product("Adidas Tiro Track Pants", "Men's Clothes", 50.00, "https://images.unsplash.com/photo-1552902865-b72c031ac5ea?q=80&w=600&auto=format&fit=crop"));

        // WOMEN'S CLOTHES
        realProducts.add(new Product("Nike Pro Training Leggings", "Women's Clothes", 55.00, "https://images.unsplash.com/photo-1506629082955-511b1aa562c8?q=80&w=600&auto=format&fit=crop"));
        realProducts.add(new Product("Adidas Oversized Logo Hoodie", "Women's Clothes", 70.00, "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?q=80&w=600&auto=format&fit=crop"));
        realProducts.add(new Product("Nike Essential Fleece Sweatshirt", "Women's Clothes", 65.00, "https://images.unsplash.com/photo-1551163943-3f6a855d1153?q=80&w=600&auto=format&fit=crop"));
        realProducts.add(new Product("Adidas 3-Stripes Biker Shorts", "Women's Clothes", 35.00, "https://images.unsplash.com/photo-1594633312681-425c7b97ccd1?q=80&w=600&auto=format&fit=crop"));

        // SHOES
        realProducts.add(new Product("Air Jordan 1 Retro High", "Shoes", 180.00, "https://www.footpatrol.com/cdn/shop/files/fp_763771_f_514e146c-03fe-42a2-8f02-e101640c663b.jpg?v=1781176036&width=1500"));
        realProducts.add(new Product("New Balance 9060 White", "Shoes", 110.00, "https://res.cloudinary.com/dbepcxgu9/image/upload/v1762763929/products/new-balance-9060_ZKyFk7.webp"));
        realProducts.add(new Product("Air Jordan 4 Military Black", "Shoes", 210.00, "https://i.ebayimg.com/images/g/s6oAAOSwbXdlJ6vV/s-l1200.jpg"));
        realProducts.add(new Product("Jumpman cactus jack", "Shoes", 160.00, "https://cdn.shopify.com/s/files/1/0006/4353/0817/files/Jordan-Jumpman-Jack-TR-University-Red_4.jpg?v=1713875585"));
        realProducts.add(new Product("Air Jordan 11 Cherry", "Shoes", 225.00, "https://100wears.com/wp-content/uploads/2022/12/3.4-1024x768.jpg"));
        realProducts.add(new Product("Vans knu skool", "Shoes", 185.00, "https://i.ebayimg.com/images/g/NWQAAOSwQhhktuWR/s-l400.jpg"));

        // ACCESSORIES
        realProducts.add(new Product("Rolex Submariner Date", "Accessories", 9500.00, "https://images.unsplash.com/photo-1523170335258-f5ed11844a49?q=80&w=600&auto=format&fit=crop"));
        realProducts.add(new Product("Ray-Ban Classic Wayfarer", "Accessories", 160.00, "https://images.unsplash.com/photo-1572635196237-14b3f281503f?q=80&w=600&auto=format&fit=crop"));
        realProducts.add(new Product("Supreme Canvas Backpack", "Accessories", 110.00, "https://assets.gqindia.com/photos/5cdc69987813c4bed52fc2af/1:1/w_1080,h_1080,c_limit/SupremeXLV-backpack.jpeg"));
        realProducts.add(new Product("Apple Watch Series 9", "Accessories", 399.00, "https://images.unsplash.com/photo-1546868871-7041f2a55e12?q=80&w=600&auto=format&fit=crop"));
        realProducts.add(new Product("Gucci GG Marmont Belt", "Accessories", 450.00, "https://i.ebayimg.com/images/g/6CIAAOSwUGRnp~Gw/s-l400.jpg"));

        for (Product p : realProducts) {
            db.collection("products").add(p).addOnSuccessListener(doc -> {
                android.util.Log.d("FirestoreDebug", "Added: " + p.getName());
            });
        }
    }
}