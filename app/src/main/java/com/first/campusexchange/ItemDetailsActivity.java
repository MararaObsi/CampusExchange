package com.first.campusexchange;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ItemDetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_details);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Retrieve product details
        String name = getIntent().getStringExtra("item_name");
        String category = getIntent().getStringExtra("item_category");
        String condition = getIntent().getStringExtra("item_condition");
        String price = getIntent().getStringExtra("item_price");
        String description = getIntent().getStringExtra("item_description");
        String publisher = getIntent().getStringExtra("item_publisher");
        int imageResId = getIntent().getIntExtra("item_image", R.drawable.ic_generic_item);
        String customUri = getIntent().getStringExtra("item_uri");

        // Display data
        ((TextView) findViewById(R.id.detailTitle)).setText(name);
        ((TextView) findViewById(R.id.detailCategory)).setText(category != null ? category.toUpperCase() : "OTHER");
        ((TextView) findViewById(R.id.detailCondition)).setText(String.format("Condition: %s", condition));
        ((TextView) findViewById(R.id.detailPrice)).setText(String.format("ETB %s", price));
        ((TextView) findViewById(R.id.detailDescription)).setText(description);
        ((TextView) findViewById(R.id.detailPublisherName)).setText(publisher != null ? publisher : "Campus Student");
        
        ImageView ivDetail = findViewById(R.id.ivDetailImage);
        if (customUri != null) {
            ivDetail.setImageURI(Uri.parse(customUri));
            ivDetail.setPadding(0,0,0,0);
            ivDetail.setScaleType(ImageView.ScaleType.CENTER_CROP);
        } else {
            ivDetail.setImageResource(imageResId);
        }

        if (publisher != null && !publisher.isEmpty()) {
            ((TextView) findViewById(R.id.detailPublisherInitial)).setText(String.valueOf(publisher.charAt(0)));
        }

        findViewById(R.id.btnContact).setOnClickListener(v -> {
            Toast.makeText(this, "Messaging feature coming soon! You will be able to chat with " + publisher, Toast.LENGTH_LONG).show();
        });
    }
}
