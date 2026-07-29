package com.example.app_clica;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.example.app_clica.model.Doctor;
import com.example.app_clica.model.Patient;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ReportActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private List<Doctor> doctors = new ArrayList<>();
    private List<Patient> patients = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        db = FirebaseFirestore.getInstance();

        findViewById(R.id.btnGeneratePdf).setOnClickListener(v -> fetchDataAndGeneratePdf());
    }

    private void fetchDataAndGeneratePdf() {
        db.collection("doctors").get().addOnSuccessListener(doctorDocs -> {
            doctors.clear();
            for (QueryDocumentSnapshot doc : doctorDocs) {
                Doctor d = doc.toObject(Doctor.class);
                d.id = doc.getId();
                doctors.add(d);
            }

            db.collection("patients").get().addOnSuccessListener(patientDocs -> {
                patients.clear();
                for (QueryDocumentSnapshot doc : patientDocs) {
                    Patient p = doc.toObject(Patient.class);
                    p.id = doc.getId();
                    patients.add(p);
                }
                generatePdf();
            });
        });
    }

    private void generatePdf() {
        if (patients.isEmpty()) {
            Toast.makeText(this, "No hay pacientes para reportar", Toast.LENGTH_SHORT).show();
            return;
        }

        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4 size
        PdfDocument.Page page = document.startPage(pageInfo);

        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();
        paint.setTextSize(16);

        int x = 50, y = 50;
        canvas.drawText("Reporte de Asignaciones Hospitalarias (Firebase)", x, y, paint);
        y += 40;
        paint.setTextSize(12);

        for (Patient p : patients) {
            String doctorName = "No asignado";
            for (Doctor d : doctors) {
                if (d.id.equals(p.assignedDoctorId)) {
                    doctorName = d.name + " " + d.lastName;
                    break;
                }
            }

            String line = "Paciente: " + p.name + " " + p.lastName + " -> Doctor: " + doctorName;
            canvas.drawText(line, x, y, paint);
            y += 20;
            if (y > 800) {
                document.finishPage(page);
                page = document.startPage(pageInfo);
                canvas = page.getCanvas();
                y = 50;
            }
        }

        document.finishPage(page);

        File file = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "ReporteHospitalFirebase.pdf");
        try {
            document.writeTo(new FileOutputStream(file));
            Toast.makeText(this, "PDF generado correctamente", Toast.LENGTH_SHORT).show();
            openPdf(file);
        } catch (IOException e) {
            Toast.makeText(this, "Error al generar PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }

        document.close();
    }

    private void openPdf(File file) {
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/pdf");
        intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No hay aplicación para ver PDFs instalada", Toast.LENGTH_SHORT).show();
        }
    }
}