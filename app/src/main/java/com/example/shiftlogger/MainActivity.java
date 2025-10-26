package com.example.shiftlogger;

import android.Manifest;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    TextView tvLast, tvInfo;
    Button btnPunch, btnOpen;
    private File csvFile;
    private DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvLast = findViewById(R.id.tvLast);
        tvInfo = findViewById(R.id.tvInfo);
        btnPunch = findViewById(R.id.btnPunch);
        btnOpen = findViewById(R.id.btnOpen);

        requestStoragePermission();

        csvFile = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "attendance_log.csv");
        ensureHeader();

        btnPunch.setOnClickListener(v -> onPunch());
        btnOpen.setOnClickListener(v -> openCsv());
    }

    private void requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                startActivity(intent);
            }
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE}, 101);
        }
    }

    private void ensureHeader() {
        if (!csvFile.exists()) {
            try {
                FileWriter fw = new FileWriter(csvFile, true);
                fw.append("Date,Type,Time,Shift,Notes\n");
                fw.flush();
                fw.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void onPunch() {
        LocalDateTime now = LocalDateTime.now();
        LocalDate date = now.toLocalDate();
        LocalTime time = now.toLocalTime();

        String shift = detectShift(date.getDayOfWeek().getValue(), time);
        String type = determineTypeForToday(date);

        String timeStr = now.format(dtf);
        String note = "";

        try {
            FileWriter fw = new FileWriter(csvFile, true);
            fw.append(String.format("%s,%s,%s,%s,%s\n", date.toString(), type, time.format(DateTimeFormatter.ofPattern("HH:mm:ss")), shift, note));
            fw.flush();
            fw.close();
            tvLast.setText("آخر تسجيل: " + type + "  - " + time.format(DateTimeFormatter.ofPattern("HH:mm:ss")) + " (شيفت: " + shift + ")");
        } catch (IOException e) {
            e.printStackTrace();
            tvLast.setText("خطأ في حفظ السجل");
        }
    }

    private String determineTypeForToday(LocalDate date) {
        try {
            java.util.List<String> lines = java.nio.file.Files.readAllLines(csvFile.toPath());
            int count = 0;
            for (String l : lines) {
                if (l.startsWith(date.toString())) count++;
            }
            if (count == 0) return "Entry";
            if (count == 1) return "Exit";
            return "Entry";
        } catch (IOException e) {
            return "Entry";
        }
    }

    private String detectShift(int dayOfWeekValue, LocalTime time) {
        boolean isThu = (dayOfWeekValue == 4);
        boolean isFri = (dayOfWeekValue == 5);
        boolean isSatToWed = (dayOfWeekValue == 6 || dayOfWeekValue == 7 || dayOfWeekValue == 1 || dayOfWeekValue == 2 || dayOfWeekValue == 3);

        LocalTime morningStart = LocalTime.of(9,0);
        LocalTime morningEnd = LocalTime.of(17,0);
        LocalTime eveningStart = LocalTime.of(15,0);
        LocalTime eveningEnd = (isThu || isFri) ? LocalTime.of(23,0) : LocalTime.of(22,0);

        if (!time.isBefore(morningStart) && !time.isAfter(morningEnd)) return "Morning";
        if (!time.isBefore(eveningStart) && !time.isAfter(eveningEnd)) return "Evening";
        long toMorning = Math.abs(time.toSecondOfDay() - morningStart.toSecondOfDay());
        long toEvening = Math.abs(time.toSecondOfDay() - eveningStart.toSecondOfDay());
        return (toMorning <= toEvening) ? "Morning" : "Evening";
    }

    private void openCsv() {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        Uri uri = Uri.fromFile(csvFile);
        intent.setDataAndType(uri, "text/csv");
        intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(intent);
        } catch (Exception e) {
            tvInfo.setText("File saved at: " + csvFile.getAbsolutePath());
        }
    }
}
