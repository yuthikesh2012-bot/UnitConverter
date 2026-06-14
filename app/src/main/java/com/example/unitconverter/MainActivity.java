package com.example.unitconverter;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.unitconverter.databinding.ActivityMainBinding;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private final String[] categories = {"Length", "Weight", "Volume", "Area", "Temperature"};
    
    private final Map<String, String[]> unitMap = new HashMap<>();
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupUnitData();
        setupSpinners();
        setupListeners();
    }

    private void setupUnitData() {
        unitMap.put("Length", new String[]{"Centimeter", "Meter", "Kilometer", "Inch", "Foot", "Mile"});
        unitMap.put("Weight", new String[]{"Gram", "Kilogram", "Pound", "Ounce"});
        unitMap.put("Volume", new String[]{"Milliliter", "Liter", "Gallon", "Cubic Meter"});
        unitMap.put("Area", new String[]{"Square Meter", "Square Kilometer", "Square Foot", "Acre", "Hectare"});
        unitMap.put("Temperature", new String[]{"Celsius", "Fahrenheit", "Kelvin"});
    }

    private void setupSpinners() {
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, categories);
        binding.categorySelector.setAdapter(categoryAdapter);
        binding.categorySelector.setText(categories[0], false);
        updateUnitSpinners(categories[0]);

        binding.categorySelector.setOnItemClickListener((parent, view, position, id) -> {
            updateUnitSpinners(categories[position]);
        });
    }

    private void updateUnitSpinners(String category) {
        String[] units = unitMap.get(category);
        if (units != null) {
            ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, units);
            binding.unitFrom.setAdapter(unitAdapter);
            binding.unitTo.setAdapter(unitAdapter);
            binding.unitFrom.setText(units[0], false);
            binding.unitTo.setText(units[1 < units.length ? 1 : 0], false);
        }
    }

    private void setupListeners() {
        binding.btnConvert.setOnClickListener(v -> performConversion());
        
        binding.btnSwap.setOnClickListener(v -> {
            String from = binding.unitFrom.getText().toString();
            String to = binding.unitTo.getText().toString();
            binding.unitFrom.setText(to, false);
            binding.unitTo.setText(from, false);
            performConversion();
        });

        binding.btnCopy.setOnClickListener(v -> {
            String res = binding.tvResult.getText().toString();
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Conversion Result", res);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_SHORT).show();
        });
    }

    private void performConversion() {
        String inputStr = binding.etInput.getText().toString();
        if (inputStr.isEmpty()) {
            binding.etInput.setError("Enter value");
            return;
        }

        double input = Double.parseDouble(inputStr);
        String category = binding.categorySelector.getText().toString();
        String from = binding.unitFrom.getText().toString();
        String to = binding.unitTo.getText().toString();
        
        double output = convert(category, from, to, input);
        binding.tvResult.setText(String.format("%.4f", output));
    }

    private double convert(String category, String from, String to, double val) {
        if (from.equals(to)) return val;

        switch (category) {
            case "Length": return convertLength(from, to, val);
            case "Weight": return convertWeight(from, to, val);
            case "Volume": return convertVolume(from, to, val);
            case "Area": return convertArea(from, to, val);
            case "Temperature": return convertTemp(from, to, val);
            default: return val;
        }
    }

    private double convertLength(String from, String to, double val) {
        double inMeters = val;
        if (from.equals("Centimeter")) inMeters = val / 100.0;
        else if (from.equals("Kilometer")) inMeters = val * 1000.0;
        else if (from.equals("Inch")) inMeters = val * 0.0254;
        else if (from.equals("Foot")) inMeters = val * 0.3048;
        else if (from.equals("Mile")) inMeters = val * 1609.34;

        if (to.equals("Centimeter")) return inMeters * 100.0;
        if (to.equals("Kilometer")) return inMeters / 1000.0;
        if (to.equals("Inch")) return inMeters / 0.0254;
        if (to.equals("Foot")) return inMeters / 0.3048;
        if (to.equals("Mile")) return inMeters / 1609.34;
        return inMeters;
    }

    private double convertWeight(String from, String to, double val) {
        double inGrams = val;
        if (from.equals("Kilogram")) inGrams = val * 1000.0;
        else if (from.equals("Pound")) inGrams = val * 453.592;
        else if (from.equals("Ounce")) inGrams = val * 28.3495;

        if (to.equals("Kilogram")) return inGrams / 1000.0;
        if (to.equals("Pound")) return inGrams / 453.592;
        if (to.equals("Ounce")) return inGrams / 28.3495;
        return inGrams;
    }

    private double convertVolume(String from, String to, double val) {
        double inLiters = val;
        if (from.equals("Milliliter")) inLiters = val / 1000.0;
        else if (from.equals("Gallon")) inLiters = val * 3.78541;
        else if (from.equals("Cubic Meter")) inLiters = val * 1000.0;

        if (to.equals("Milliliter")) return inLiters * 1000.0;
        if (to.equals("Gallon")) return inLiters / 3.78541;
        if (to.equals("Cubic Meter")) return inLiters / 1000.0;
        return inLiters;
    }

    private double convertArea(String from, String to, double val) {
        double inSqMeters = val;
        if (from.equals("Square Kilometer")) inSqMeters = val * 1_000_000.0;
        else if (from.equals("Square Foot")) inSqMeters = val * 0.092903;
        else if (from.equals("Acre")) inSqMeters = val * 4046.86;
        else if (from.equals("Hectare")) inSqMeters = val * 10000.0;

        if (to.equals("Square Kilometer")) return inSqMeters / 1_000_000.0;
        if (to.equals("Square Foot")) return inSqMeters / 0.092903;
        if (to.equals("Acre")) return inSqMeters / 4046.86;
        if (to.equals("Hectare")) return inSqMeters / 10000.0;
        return inSqMeters;
    }

    private double convertTemp(String from, String to, double val) {
        double celsius = val;
        if (from.equals("Fahrenheit")) celsius = (val - 32) * 5 / 9;
        else if (from.equals("Kelvin")) celsius = val - 273.15;

        if (to.equals("Fahrenheit")) return (celsius * 9 / 5) + 32;
        if (to.equals("Kelvin")) return celsius + 273.15;
        return celsius;
    }
}
