package com.first.campusexchange;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // UI Containers
    private LinearLayout boardContent, profileContent, listingsContainer;
    
    // Main UI Views
    private EditText etSearch;
    private TextView screenTitle, screenSubtitle, tvMyListingsCount;
    private TextView catAll, catBooks, catElectronics, catStationery, catLab, catOther;

    // Navigation Views
    private View drawerOverlay;
    private LinearLayout navigationDrawer;
    private TextView btnMenu, btnCloseDrawer;
    private LinearLayout navHome, navExplore, navSell, navMyItems, navProfile;

    private String selectedCategory = "All";
    private String currentDestination = "Home";
    private final String currentUser = "Mari"; 

    private final List<Item> items = new ArrayList<>();
    private SharedPreferences preferences;

    // Result Launcher for SellItemActivity
    private final ActivityResultLauncher<Intent> sellItemLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    
                    Item newItem = new Item(
                            data.getStringExtra("name"),
                            data.getStringExtra("category"),
                            data.getStringExtra("condition"),
                            data.getStringExtra("price"),
                            data.getStringExtra("description"),
                            data.getStringExtra("publisher"),
                            R.drawable.ic_generic_item
                    );
                    
                    String imageUri = data.getStringExtra("image_uri");
                    if (imageUri != null) {
                        newItem.customImageUri = imageUri;
                    }
                    
                    items.add(0, newItem);
                    selectDestination("My Items");
                    Toast.makeText(this, "Product Published Successfully!", Toast.LENGTH_LONG).show();
                }
            }
    );

    public static class Item {
        String name, category, condition, price, description, publisher;
        int imageResId;
        String customImageUri;

        public Item(String name, String category, String condition, String price, String description, String publisher, int imageResId) {
            this.name = name;
            this.category = category;
            this.condition = condition;
            this.price = price;
            this.description = description;
            this.publisher = publisher;
            this.imageResId = imageResId;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        preferences = getSharedPreferences("CampusExchangeSettings", MODE_PRIVATE);

        initializeViews();
        loadInitialData();
        setupDrawer();
        setupSearch();
        setupCategories();
        setupBackNavigation();

        selectDestination("Home");
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (navigationDrawer.getVisibility() == View.VISIBLE) {
                    closeDrawer();
                } else if (!currentDestination.equals("Home")) {
                    selectDestination("Home");
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void initializeViews() {
        boardContent = findViewById(R.id.boardContent);
        profileContent = findViewById(R.id.profileContent);
        listingsContainer = findViewById(R.id.listingsContainer);
        etSearch = findViewById(R.id.etSearch);
        screenTitle = findViewById(R.id.screenTitle);
        screenSubtitle = findViewById(R.id.screenSubtitle);
        tvMyListingsCount = findViewById(R.id.tvMyListingsCount);

        catAll = findViewById(R.id.catAll);
        catBooks = findViewById(R.id.catBooks);
        catElectronics = findViewById(R.id.catElectronics);
        catStationery = findViewById(R.id.catStationery);
        catLab = findViewById(R.id.catLab);
        catOther = findViewById(R.id.catOther);

        btnMenu = findViewById(R.id.btnMenu);
        btnCloseDrawer = findViewById(R.id.btnCloseDrawer);
        drawerOverlay = findViewById(R.id.drawerOverlay);
        navigationDrawer = findViewById(R.id.navigationDrawer);

        navHome = findViewById(R.id.navHome);
        navExplore = findViewById(R.id.navExplore);
        navSell = findViewById(R.id.navSell);
        navMyItems = findViewById(R.id.navMyItems);
        navProfile = findViewById(R.id.navProfile);

        findViewById(R.id.btnLogout).setOnClickListener(v -> 
            Toast.makeText(this, "Logged out from CampusExchange.", Toast.LENGTH_SHORT).show()
        );
    }


    private void loadInitialData() {

        items.clear();

        items.add(new Item("MacBook Air M2", "Electronics", "New", "55000",
                "Powerful M2 chip, 8GB RAM, 256GB SSD. Used for 3 months. Perfect for CS students.",
                "Mari", R.drawable.macbook));

        items.add(new Item("University Biology", "Books", "Good", "600",
                "Campbell Biology 12th Edition. Essential for pre-med students.",
                "Abebe", R.drawable.university_biology));

        items.add(new Item("Engineering Calculator", "Electronics", "Used", "950",
                "Casio FX-991EX ClassWiz. Essential for engineering final exams.",
                "Kebede", R.drawable.engineering_calculator));

        items.add(new Item("Algorithm Design", "Books", "New", "1100",
                "Introduction to Algorithms (CLRS) 4th Edition. Brand new copy.",
                "Sara", R.drawable.algorithm_design));

        items.add(new Item("Campus Backpack", "Other", "Good", "1800",
                "Anti-theft water-resistant backpack with hidden USB port and 15-inch laptop slot.",
                "Mari", R.drawable.campus_backpack));

        items.add(new Item("Adjustable Desk Lamp", "Other", "Used", "400",
                "Bright LED lamp with 3 color modes. Perfect for late-night study.",
                "Hanna", R.drawable.adjustable_desk_lamp));

        items.add(new Item("Smart Student Watch", "Electronics", "New", "3200",
                "Fitness tracking and classroom notifications. 10-day battery life.",
                "Dawit", R.drawable.smart_student_watch));

        items.add(new Item("Organic Chemistry", "Books", "Good", "500",
                "Klein's Organic Chemistry. Very helpful for second-year chemistry students.",
                "Samuel", R.drawable.organic_chemistry));

        items.add(new Item("Math Geometry Set", "Stationery", "New", "150",
                "Full metal set with compass, protractor, and various rulers.",
                "Mari", R.drawable.math_geometry_set));

        items.add(new Item("Lab Safety Goggles", "Lab", "Like new", "250",
                "Clear goggles, fog-resistant. Required for all lab practicals.",
                "Beti", R.drawable.lab_safety_goggles));
    }


    private void setupDrawer() {
        btnMenu.setOnClickListener(v -> openDrawer());
        btnCloseDrawer.setOnClickListener(v -> closeDrawer());
        drawerOverlay.setOnClickListener(v -> closeDrawer());

        navHome.setOnClickListener(v -> { selectDestination("Home"); closeDrawer(); });
        navExplore.setOnClickListener(v -> { selectDestination("Explore"); closeDrawer(); });
        navSell.setOnClickListener(v -> {
            closeDrawer();
            sellItemLauncher.launch(new Intent(this, SellItemActivity.class));
        });
        navMyItems.setOnClickListener(v -> { selectDestination("My Items"); closeDrawer(); });
        navProfile.setOnClickListener(v -> { selectDestination("Profile"); closeDrawer(); });
    }

    private void refreshListings() {
        listingsContainer.removeAllViews();
        String searchText = etSearch.getText().toString().toLowerCase(Locale.ROOT).trim();

        int myListingsCount = 0;
        for (Item item : items) {
            if (item.publisher.equalsIgnoreCase(currentUser)) myListingsCount++;
            
            boolean matchesSearch = item.name.toLowerCase(Locale.ROOT).contains(searchText) 
                                 || item.category.toLowerCase(Locale.ROOT).contains(searchText);
            boolean matchesCategory = selectedCategory.equals("All") || item.category.equalsIgnoreCase(selectedCategory);
            boolean matchesFilter = !currentDestination.equals("My Items") || item.publisher.equalsIgnoreCase(currentUser);

            if (matchesSearch && matchesCategory && matchesFilter) {
                addListingView(item);
            }
        }
        
        if (tvMyListingsCount != null) tvMyListingsCount.setText(String.valueOf(myListingsCount));

        if (listingsContainer.getChildCount() == 0 && !currentDestination.equals("Profile")) {
            TextView emptyText = new TextView(this);
            String msg = currentDestination.equals("My Items") ? "You haven't posted any items yet." : "No matching items found on the board.";
            emptyText.setText(msg);
            emptyText.setTextColor(getColor(R.color.text_secondary));
            emptyText.setPadding(0, 150, 0, 0);
            emptyText.setGravity(android.view.Gravity.CENTER);
            listingsContainer.addView(emptyText);
        }
    }

    private void addListingView(Item item) {
        View card = getLayoutInflater().inflate(R.layout.item_listing_card, listingsContainer, false);
        ((TextView) card.findViewById(R.id.tvItemTitle)).setText(item.name);
        ((TextView) card.findViewById(R.id.tvItemPrice)).setText(String.format("ETB %s", item.price));
        ((TextView) card.findViewById(R.id.tvItemSeller)).setText("Seller: " + item.publisher);
        
        ImageView ivProduct = card.findViewById(R.id.ivProduct);
        if (item.customImageUri != null) {
            ivProduct.setImageURI(Uri.parse(item.customImageUri));
            card.findViewById(R.id.tvProductPlaceholder).setVisibility(View.GONE);
        } else if (item.imageResId != 0) {
            ivProduct.setImageResource(item.imageResId);
            card.findViewById(R.id.tvProductPlaceholder).setVisibility(View.GONE);
        }

        card.setOnClickListener(v -> {
            Intent intent = new Intent(this, ItemDetailsActivity.class);
            intent.putExtra("item_name", item.name);
            intent.putExtra("item_category", item.category);
            intent.putExtra("item_condition", item.condition);
            intent.putExtra("item_price", item.price);
            intent.putExtra("item_description", item.description);
            intent.putExtra("item_publisher", item.publisher);
            intent.putExtra("item_image", item.imageResId);
            intent.putExtra("item_uri", item.customImageUri);
            startActivity(intent);
        });
        listingsContainer.addView(card);
    }

    private void openDrawer() {
        drawerOverlay.setVisibility(View.VISIBLE);
        navigationDrawer.setVisibility(View.VISIBLE);
        navigationDrawer.setTranslationX(-navigationDrawer.getWidth());
        navigationDrawer.animate().translationX(0).setDuration(260).setInterpolator(new DecelerateInterpolator()).start();
    }

    private void closeDrawer() {
        navigationDrawer.animate().translationX(-navigationDrawer.getWidth()).setDuration(220).withEndAction(() -> {
            navigationDrawer.setVisibility(View.GONE);
            drawerOverlay.setVisibility(View.GONE);
        }).start();
    }

    private void selectDestination(String destination) {
        currentDestination = destination;
        resetDrawerStyles();
        
        boolean isProfile = destination.equals("Profile");
        boardContent.setVisibility(isProfile ? View.GONE : View.VISIBLE);
        profileContent.setVisibility(isProfile ? View.VISIBLE : View.GONE);

        switch (destination) {
            case "Home":
                screenTitle.setText("Campus Board");
                screenSubtitle.setText("Discover useful items from other students.");
                navHome.setBackgroundResource(R.drawable.bg_drawer_selected);
                selectedCategory = "All";
                etSearch.setText("");
                break;
            case "Explore":
                screenTitle.setText("Marketplace");
                screenSubtitle.setText("Browse all available campus listings.");
                navExplore.setBackgroundResource(R.drawable.bg_drawer_selected);
                selectedCategory = "All";
                etSearch.setText("");
                etSearch.requestFocus();
                showKeyboard();
                break;
            case "My Items":
                screenTitle.setText("My Listings");
                screenSubtitle.setText("Items you've posted on the exchange board.");
                navMyItems.setBackgroundResource(R.drawable.bg_drawer_selected);
                break;
            case "Profile":
                screenTitle.setText("Student Profile");
                screenSubtitle.setText("Manage your account and stats.");
                navProfile.setBackgroundResource(R.drawable.bg_drawer_selected);
                break;
        }
        updateCategoryUI();
        refreshListings();
    }

    private void showKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.showSoftInput(etSearch, InputMethodManager.SHOW_IMPLICIT);
    }

    private void resetDrawerStyles() {
        navHome.setBackgroundResource(0);
        navExplore.setBackgroundResource(0);
        navSell.setBackgroundResource(0);
        navMyItems.setBackgroundResource(0);
        navProfile.setBackgroundResource(0);
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { refreshListings(); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void setupCategories() {
        catAll.setOnClickListener(v -> selectCategory("All"));
        catBooks.setOnClickListener(v -> selectCategory("Books"));
        catElectronics.setOnClickListener(v -> selectCategory("Electronics"));
        catStationery.setOnClickListener(v -> selectCategory("Stationery"));
        catLab.setOnClickListener(v -> selectCategory("Lab"));
        catOther.setOnClickListener(v -> selectCategory("Other"));
    }

    private void selectCategory(String category) {
        selectedCategory = category;
        updateCategoryUI();
        refreshListings();
    }

    private void updateCategoryUI() {
        TextView[] views = {catAll, catBooks, catElectronics, catStationery, catLab, catOther};
        String[] names = {"All", "Books", "Electronics", "Stationery", "Lab", "Other"};
        for (int i = 0; i < views.length; i++) {
            if (names[i].equals(selectedCategory)) {
                views[i].setBackgroundResource(R.drawable.bg_category_selected);
                views[i].setTextColor(getColor(R.color.white));
            } else {
                views[i].setBackgroundResource(R.drawable.bg_card);
                views[i].setTextColor(getColor(R.color.text_secondary));
            }
        }
    }
}
