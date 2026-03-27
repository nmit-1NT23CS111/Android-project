package com.example.emi_calculater;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    EditText etPrincipal, etRate, etTenure;
    Button btnCalculate, btnReset;
    TextView tvEMI, tvInterest, tvTotal;
    TextView tvStartDate, tvEndDate;

    Calendar startCalendar = Calendar.getInstance();  // for start date

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etPrincipal = findViewById(R.id.etPrincipal);
        etRate = findViewById(R.id.etRate);
        etTenure = findViewById(R.id.etTenure);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnReset = findViewById(R.id.btnReset);

        tvEMI = findViewById(R.id.tvEMI);
        tvInterest = findViewById(R.id.tvInterest);
        tvTotal = findViewById(R.id.tvTotal);
        tvStartDate = findViewById(R.id.tvStartDate);
        tvEndDate = findViewById(R.id.tvEndDate);

        tvStartDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new DatePickerDialog(MainActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        startCalendar.set(Calendar.YEAR, year);
                        startCalendar.set(Calendar.MONTH, month);
                        startCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                        updateStartDate();
                    }
                }, startCalendar.get(Calendar.YEAR), startCalendar.get(Calendar.MONTH), startCalendar.get(Calendar.DAY_OF_MONTH)).show();
            }
        });

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                calculateEMI();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etPrincipal.setText("");
                etRate.setText("");
                etTenure.setText("");

                tvEMI.setText("Monthly EMI:");
                tvInterest.setText("Total Interest:");
                tvTotal.setText("Total Payment:");
                tvStartDate.setText("Select EMI Start Date");
                tvEndDate.setText("EMI End Date: ");
            }
        });
    }

    private void updateStartDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        tvStartDate.setText("Start Date: " + sdf.format(startCalendar.getTime()));

        if (!etTenure.getText().toString().isEmpty()) {
            int tenureMonths = Integer.parseInt(etTenure.getText().toString());
            Calendar endCalendar = (Calendar) startCalendar.clone();
            endCalendar.add(Calendar.MONTH, tenureMonths);
            tvEndDate.setText("EMI End Date: " + sdf.format(endCalendar.getTime()));
        } else {
            tvEndDate.setText("EMI End Date: --");
        }
    }

    private void calculateEMI() {
        try {
            double principal = Double.parseDouble(etPrincipal.getText().toString());
            double annualRate = Double.parseDouble(etRate.getText().toString());
            int tenureMonths = Integer.parseInt(etTenure.getText().toString());

            double monthlyRate = annualRate / 12 / 100;
            double emi;

            if (monthlyRate == 0) {
                emi = principal / tenureMonths;
            } else {
                double factor = Math.pow(1 + monthlyRate, tenureMonths);
                emi = (principal * monthlyRate * factor) / (factor - 1);
            }

            double totalPayment = emi * tenureMonths;
            double totalInterest = totalPayment - principal;

            tvEMI.setText(String.format("Monthly EMI: ₹%.2f", emi));
            tvInterest.setText(String.format("Total Interest: ₹%.2f", totalInterest));
            tvTotal.setText(String.format("Total Payment: ₹%.2f", totalPayment));

            updateStartDate(); // Recalculate end date if needed

        } catch (Exception e) {
            Toast.makeText(this, "Please enter valid input", Toast.LENGTH_SHORT).show();
        }
    }
}
