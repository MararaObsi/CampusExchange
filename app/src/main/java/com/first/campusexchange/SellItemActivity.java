package com.first.campusexchange;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class SellItemActivity extends AppCompatActivity {

    private EditText etPublisherName, etItemName, etPrice, etDescription;
    private Spinner spinnerCategory;
    private RadioGroup rgCondition;
    private ImageView ivUploadPreview;
    private View llUploadPlaceholder;
    
    private Uri selectedImageUri = null;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        // Crucial: Take persistable URI permissions if needed, but for simplicity here just displaying
                        ivUploadPreview.setImageURI(selectedImageUri);
                        ivUploadPreview.setVisibility(View.VISIBLE);
                        llUploadPlaceholder.setVisibility(View.GONE);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sell_item);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Publish Item");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        initializeViews();
        setupCategorySpinner();

        findViewById(R.id.btnUploadPhoto).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        findViewById(R.id.btnPublish).setOnClickListener(v -> publishListing());
    }

    private void initializeViews() {
        etPublisherName = findViewById(R.id.etPublisherName);
        etItemName = findViewById(R.id.etItemName);
        etPrice = findViewById(R.id.etPrice);
        etDescription = findViewById(R.id.etDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        rgCondition = findViewById(R.id.rgCondition);
        ivUploadPreview = findViewById(R.id.ivUploadPreview);
        llUploadPlaceholder = findViewById(R.id.llUploadPlaceholder);
    }

    private void setupCategorySpinner() {
        String[] categories = {"Books", "Electronics", "Stationery", "Lab", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void publishListing() {
        String publisher = etPublisherName.getText().toString().trim();
        String name = etItemName.getText().toString().trim();
        String price = etPrice.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        
        int selectedId = rgCondition.getCheckedRadioButtonId();
        
        if (publisher.isEmpty() || name.isEmpty() || price.isEmpty() || description.isEmpty() || selectedId == -1) {
            Toast.makeText(this, "Please fill in all details.", Toast.LENGTH_SHORT).show();
            return;
        }

        String condition = ((RadioButton) findViewById(selectedId)).getText().toString();
        String category = spinnerCategory.getSelectedItem().toString();

        Intent res = new Intent();
        res.putExtra("name", name);
        res.putExtra("category", category);
        res.putExtra("condition", condition);
        res.putExtra("price", price);
        res.putExtra("description", description);
        res.putExtra("publisher", publisher);
        
        if (selectedImageUri != null) {
            res.putExtra("image_uri", selectedImageUri.toString());
        }
        
        setResult(RESULT_OK, res);
        finish();
    }
}
