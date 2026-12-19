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
                        ivUploadPreview.setImageURI(selectedImageUri);
                        ivUploadPreview.setVisibility(View.VISIBLE);
                        llUploadPlaceholder.setVisibility(View.GONE);
                        Toast.makeText(this, "Photo attached!", Toast.LENGTH_SHORT).show();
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
            getSupportActionBar().setTitle("Post New Item");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Initialize Views
        etPublisherName = findViewById(R.id.etPublisherName);
        etItemName = findViewById(R.id.etItemName);
        etPrice = findViewById(R.id.etPrice);
        etDescription = findViewById(R.id.etDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        rgCondition = findViewById(R.id.rgCondition);
        ivUploadPreview = findViewById(R.id.ivUploadPreview);
        llUploadPlaceholder = findViewById(R.id.llUploadPlaceholder);

        // Setup Category Spinner
        String[] categories = {"Books", "Electronics", "Stationery", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        findViewById(R.id.btnUploadPhoto).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        findViewById(R.id.btnPublish).setOnClickListener(v -> publishListing());
    }

    private void publishListing() {
        String publisher = etPublisherName.getText().toString().trim();
        String name = etItemName.getText().toString().trim();
        String price = etPrice.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        
        int selectedConditionId = rgCondition.getCheckedRadioButtonId();
        
        if (publisher.isEmpty() || name.isEmpty() || price.isEmpty() || description.isEmpty() || selectedConditionId == -1) {
            Toast.makeText(this, "Please fill in all details.", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton rbSelected = findViewById(selectedConditionId);
        String condition = rbSelected.getText().toString();
        String category = spinnerCategory.getSelectedItem().toString();

        Intent resultData = new Intent();
        resultData.putExtra("name", name);
        resultData.putExtra("category", category);
        resultData.putExtra("condition", condition);
        resultData.putExtra("price", price);
        resultData.putExtra("description", description);
        resultData.putExtra("publisher", publisher);
        
        setResult(RESULT_OK, resultData);
        finish();
    }
}
