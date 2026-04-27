package com.example.gramswaraj;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.pdf.PdfDocument;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class PdfGenerator {

    // 1. Domicile/Age Certificate Method
    public static File generateDomicilePDF(Context context,String filename ,String name, String dob, String village, String taluka, String dist) {
        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        Paint borderPaint = new Paint();

        // --- REAL TIME DATE & TIME LOGIC ---
        java.util.Date now = new java.util.Date();
        java.text.SimpleDateFormat dateFormatter = new java.text.SimpleDateFormat("dd/MM/yyyy");
        java.text.SimpleDateFormat timeFormatter = new java.text.SimpleDateFormat("hh:mm:ss a");
        java.text.SimpleDateFormat dayFormatter = new java.text.SimpleDateFormat("EEEE");

        String currentDate = dateFormatter.format(now);
        String currentTime = timeFormatter.format(now);
        String currentDay = dayFormatter.format(now);

        // A4 Size (595 x 842 points)
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        // --- 1. DOUBLE BORDER ---
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(2f);
        canvas.drawRect(20, 20, 575, 822, borderPaint); // Outer border
        borderPaint.setStrokeWidth(0.5f);
        canvas.drawRect(25, 25, 570, 817, borderPaint); // Inner border

        // --- 2. HEADER ---
        paint.setTextSize(16f);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("GOVERNMENT OF MAHARASHTRA", 297, 60, paint);

        paint.setTextSize(14f);
        canvas.drawText("GRAMPANCHAYAT OFFICE, " + village.toUpperCase(), 297, 85, paint);

        // --- 3. REFERENCES & SERIAL NO ---
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(10f);
        paint.setFakeBoldText(false);
        canvas.drawText("Ref 1: G.R.P.A.D. No. 76-A-Disb-Vadi, Dated 26.8.1971", 50, 130, paint);
        // Updated Ref 2 with Real Date and Day
        canvas.drawText("Ref 2: Processed on " + currentDay + ", Dated " + currentDate, 50, 145, paint);

        canvas.drawText("Serial No : " + System.currentTimeMillis() / 1000, 420, 130, paint);
        canvas.drawText("District : " + dist, 420, 145, paint);

        // --- 4. TITLE ---
        paint.setTextSize(15f);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("CERTIFICATE OF AGE, NATIONALITY AND DOMICILE", 297, 200, paint);
        paint.setTextSize(11f);
        canvas.drawText("(Issued by Authorities in the State of Maharashtra)", 297, 220, paint);

        // --- 5. MAIN BODY TEXT ---
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setFakeBoldText(false);
        paint.setTextSize(12f);

        int startY = 270;
        String p1 = "On submission of the evidence and reports, it is hereby certified that";
        String p2 = "Shri/Kumari " + name.toUpperCase() + " was born on " + dob + ".";
        String p3 = "He/She is a resident of Village " + village + ", Taluka " + taluka + ",";
        String p4 = "District " + dist + " in the State of MAHARASHTRA.";
        String p5 = "He/She is a CITIZEN OF INDIA as per the Constitution of India.";

        canvas.drawText(p1, 50, startY, paint);
        canvas.drawText(p2, 50, startY + 25, paint);
        canvas.drawText(p3, 50, startY + 50, paint);
        canvas.drawText(p4, 50, startY + 75, paint);
        canvas.drawText(p5, 50, startY + 100, paint);

        // --- 6. PARTICULARS OF PROOFS ---
        paint.setFakeBoldText(true);
        canvas.drawText("PARTICULARS OF PROOFS SUBMITTED:", 50, startY + 150, paint);
        paint.setFakeBoldText(false);
        canvas.drawText("1. School Leaving Certificate", 50, startY + 175, paint);
        canvas.drawText("2. Ration Card / Aadhaar Card", 50, startY + 195, paint);
        canvas.drawText("3. Self Declaration", 50, startY + 215, paint);

        // --- 7. FOOTER (Place, Date & Sign) ---
        canvas.drawText("Place: " + village, 50, 720, paint);
        canvas.drawText("Date: " + currentDate, 50, 740, paint);
        canvas.drawText("Time: " + currentTime, 50, 760, paint);

        // Signature Box
        borderPaint.setStrokeWidth(1f);
        canvas.drawRect(380, 650, 540, 750, borderPaint);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Signature & Stamp", 460, 670, paint);
        paint.setTextSize(10f);
        paint.setFakeBoldText(true);
        canvas.drawText("Gramsevak/Sarpanch", 460, 730, paint);
        canvas.drawText(village, 460, 745, paint);

        // Bottom Line
        paint.setTextSize(9f);
        paint.setFakeBoldText(false);
        canvas.drawText("Printed by: Grampanchayat Digital Services System on " + currentDate + " at " + currentTime, 297, 795, paint);

        pdfDocument.finishPage(page);

        File file = new File(context.getExternalFilesDir(null), filename);
        try {
            pdfDocument.writeTo(new FileOutputStream(file));
        } catch (IOException e) { e.printStackTrace(); }
        pdfDocument.close();
        return file;
    }

    // 2. Caste Certificate Method
    public static File generateCastePDF(Context context,String filename, String name, String fatherName, String caste, String subCaste, String village, String taluka, String dist) {
        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        Paint borderPaint = new Paint();

        // --- TIME LOGIC ---
        java.util.Date now = new java.util.Date();
        java.text.SimpleDateFormat dateFormatter = new java.text.SimpleDateFormat("dd/MM/yyyy");
        String currentDate = dateFormatter.format(now);

        // A4 Size (595 x 842 points)
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        // --- 1. DOUBLE BORDER ---
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(2f);
        canvas.drawRect(20, 20, 575, 822, borderPaint);
        borderPaint.setStrokeWidth(0.5f);
        canvas.drawRect(25, 25, 570, 817, borderPaint);

        // --- 2. HEADER ---
        paint.setTextSize(16f);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("FORM OF CASTE CERTIFICATE", 297, 60, paint);

        paint.setTextSize(12f);
        canvas.drawText("GOVERNMENT OF MAHARASHTRA", 297, 80, paint);
        canvas.drawText("OFFICE OF THE TAHSILDAR / SUB-DIVISIONAL OFFICER, " + dist.toUpperCase(), 297, 100, paint);

        // --- 3. METADATA ---
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(10f);
        paint.setFakeBoldText(false);
        canvas.drawText("Outward No: CC/" + (System.currentTimeMillis() / 100000), 50, 140, paint);
        canvas.drawText("Date: " + currentDate, 450, 140, paint);

        // --- 4. TITLE ---
        paint.setTextSize(15f);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("CASTE CERTIFICATE", 297, 190, paint);

        // --- 5. MAIN CONTENT ---
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setFakeBoldText(false);
        paint.setTextSize(12f);

        int startY = 240;
        String line1 = "This is to certify that Shri/Kumari " + name.toUpperCase();
        String line2 = "Son/Daughter of " + fatherName.toUpperCase() + ", of Village " + village;
        String line3 = "Taluka " + taluka + ", in District " + dist + " of the State of Maharashtra";
        String line4 = "belongs to the " + caste.toUpperCase() + " Caste / Tribe which is";
        String line5 = "recognized as a Scheduled Caste / Scheduled Tribe / OBC under:";

        canvas.drawText(line1, 50, startY, paint);
        canvas.drawText(line2, 50, startY + 25, paint);
        canvas.drawText(line3, 50, startY + 50, paint);
        canvas.drawText(line4, 50, startY + 75, paint);
        canvas.drawText(line5, 50, startY + 100, paint);

        // Legal Reference
        paint.setTextSize(10f);
        paint.setFakeBoldText(true);
        canvas.drawText("The Constitution (Scheduled Castes) Order, 1950 (as amended).", 50, startY + 130, paint);

        // Resident confirmation
        paint.setFakeBoldText(false);
        paint.setTextSize(12f);
        String line6 = "Shri/Kumari " + name + " and his/her family ordinarily reside(s) in";
        String line7 = "Village " + village + ", District " + dist + " of the State of Maharashtra.";
        canvas.drawText(line6, 50, startY + 170, paint);
        canvas.drawText(line7, 50, startY + 195, paint);

        // --- 6. SIGNATURE BLOCK ---
        paint.setFakeBoldText(true);
        canvas.drawText("Place: " + taluka, 50, 700, paint);
        canvas.drawText("Date: " + currentDate, 50, 720, paint);

        // Designation Box
        borderPaint.setStrokeWidth(1f);
        canvas.drawRect(350, 650, 540, 750, borderPaint);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Digital Signature", 445, 670, paint);
        paint.setTextSize(10f);
        canvas.drawText("Tahsildar / Authorized Officer", 445, 730, paint);
        canvas.drawText(dist + ", Maharashtra", 445, 745, paint);

        // Footer
        paint.setTextSize(8f);
        paint.setFakeBoldText(false);
        canvas.drawText("This is a system-generated document. Verification can be done via MahaOnline portal.", 297, 800, paint);

        pdfDocument.finishPage(page);

        File file = new File(context.getExternalFilesDir(null), filename);
        try {
            pdfDocument.writeTo(new FileOutputStream(file));
        } catch (IOException e) { e.printStackTrace(); }
        pdfDocument.close();
        return file;
    }
    public static File generateNonCreamyLayerPDF(Context context,String filename, String name, String fatherName, String caste, String category, String village, String taluka, String dist, String validUntil) {
        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        Paint borderPaint = new Paint();

        // --- DATE LOGIC ---
        java.util.Date now = new java.util.Date();
        java.text.SimpleDateFormat dateFormatter = new java.text.SimpleDateFormat("dd/MM/yyyy");
        String currentDate = dateFormatter.format(now);

        // A4 Size
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        // --- 1. DOUBLE BORDER ---
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(2f);
        canvas.drawRect(20, 20, 575, 822, borderPaint);
        borderPaint.setStrokeWidth(0.5f);
        canvas.drawRect(25, 25, 570, 817, borderPaint);

        // --- 2. HEADER ---
        paint.setTextSize(16f);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("FORM OF NON-CREAMY LAYER CERTIFICATE", 297, 60, paint);

        paint.setTextSize(12f);
        canvas.drawText("GOVERNMENT OF MAHARASHTRA", 297, 80, paint);
        canvas.drawText("OFFICE OF THE SUB-DIVISIONAL OFFICER, " + dist.toUpperCase(), 297, 100, paint);

        // --- 3. METADATA ---
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(10f);
        paint.setFakeBoldText(false);
        canvas.drawText("Certificate No: NCL/" + (System.currentTimeMillis() / 10000), 50, 140, paint);
        canvas.drawText("Date: " + currentDate, 450, 140, paint);

        // --- 4. TITLE ---
        paint.setTextSize(14f);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("NON-CREAMY LAYER CERTIFICATE", 297, 185, paint);
        paint.setTextSize(10f);
        canvas.drawText("(Valid for the Year: " + validUntil + ")", 297, 200, paint);

        // --- 5. MAIN CONTENT ---
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setFakeBoldText(false);
        paint.setTextSize(11f);

        int startY = 240;
        String l1 = "This is to certify that Shri/Kumari " + name.toUpperCase() + ", Son/Daughter of ";
        String l2 = fatherName.toUpperCase() + ", resident of Village " + village + ", Taluka " + taluka;
        String l3 = "District " + dist + " in the State of Maharashtra belongs to the " + caste.toUpperCase();
        String l4 = "Caste/Community which is recognized as a " + category.toUpperCase() + " (Backward Class).";

        canvas.drawText(l1, 50, startY, paint);
        canvas.drawText(l2, 50, startY + 20, paint);
        canvas.drawText(l3, 50, startY + 40, paint);
        canvas.drawText(l4, 50, startY + 60, paint);

        // Creamy Layer Clause
        int clauseY = startY + 100;
        String c1 = "This is also to certify that he/she does NOT belong to the persons/sections";
        String c2 = "(Creamy Layer) mentioned in Column 3 of the Schedule to the Government";
        String c3 = "Resolution, Department of Personnel and Training, No. 36012/22/93-Estt.(SCT).";

        paint.setFakeBoldText(true);
        canvas.drawText(c1, 50, clauseY, paint);
        canvas.drawText(c2, 50, clauseY + 20, paint);
        canvas.drawText(c3, 50, clauseY + 40, paint);

        // Validity Clause
        paint.setFakeBoldText(false);
        canvas.drawText("This certificate is valid up to: " + validUntil, 50, clauseY + 80, paint);

        // --- 6. SIGNATURE BLOCK ---
        paint.setFakeBoldText(true);
        canvas.drawText("Place: " + dist, 50, 700, paint);
        canvas.drawText("Date: " + currentDate, 50, 720, paint);

        borderPaint.setStrokeWidth(1f);
        canvas.drawRect(350, 650, 540, 750, borderPaint);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Digital Signature", 445, 670, paint);
        paint.setTextSize(9f);
        canvas.drawText("Sub-Divisional Officer / Tahsildar", 445, 730, paint);
        canvas.drawText(dist + ", Maharashtra", 445, 745, paint);

        // Footer
        paint.setTextSize(8f);
        paint.setFakeBoldText(false);
        canvas.drawText("System Generated Document. For verification, visit MahaOnline Portal.", 297, 800, paint);

        pdfDocument.finishPage(page);

        File file = new File(context.getExternalFilesDir(null), filename);
        try {
            pdfDocument.writeTo(new FileOutputStream(file));
        } catch (IOException e) { e.printStackTrace(); }
        pdfDocument.close();
        return file;
    }


    public static File generateIncomeCertificatePDF(Context context, String filename,String name, String fatherName, String village, String taluka, String dist, String incomeAmount, String year) {
        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        Paint borderPaint = new Paint();

        // --- DATE LOGIC ---
        java.util.Date now = new java.util.Date();
        java.text.SimpleDateFormat dateFormatter = new java.text.SimpleDateFormat("dd/MM/yyyy");
        String currentDate = dateFormatter.format(now);

        // A4 Size (595 x 842 points)
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        // --- 1. DOUBLE BORDER ---
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(2f);
        canvas.drawRect(20, 20, 575, 822, borderPaint);
        borderPaint.setStrokeWidth(0.5f);
        canvas.drawRect(25, 25, 570, 817, borderPaint);

        // --- 2. HEADER ---
        paint.setTextSize(16f);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("INCOME CERTIFICATE", 297, 60, paint);

        paint.setTextSize(12f);
        canvas.drawText("GOVERNMENT OF MAHARASHTRA", 297, 80, paint);
        canvas.drawText("OFFICE OF THE TAHSILDAR, " + taluka.toUpperCase(), 297, 100, paint);

        // --- 3. METADATA ---
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(10f);
        paint.setFakeBoldText(false);
        canvas.drawText("Outward No: INC/" + (System.currentTimeMillis() / 100000), 50, 140, paint);
        canvas.drawText("Date: " + currentDate, 450, 140, paint);

        // --- 4. TITLE ---
        paint.setTextSize(15f);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("CERTIFICATE OF INCOME", 297, 190, paint);

        // --- 5. MAIN CONTENT ---
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setFakeBoldText(false);
        paint.setTextSize(12f);

        int startY = 250;
        String l1 = "This is to certify that Shri/Kumari " + name.toUpperCase();
        String l2 = "Son/Daughter of " + fatherName.toUpperCase() + ", of Village " + village;
        String l3 = "Taluka " + taluka + ", in District " + dist + " in the State of Maharashtra.";

        canvas.drawText(l1, 50, startY, paint);
        canvas.drawText(l2, 50, startY + 25, paint);
        canvas.drawText(l3, 50, startY + 50, paint);

        // Income Statement
        int incomeY = startY + 100;
        paint.setFakeBoldText(true);
        canvas.drawText("As per the reports and evidence submitted, his/her family income", 50, incomeY, paint);
        canvas.drawText("from all sources for the year " + year + " is as follows:", 50, incomeY + 25, paint);

        paint.setFakeBoldText(false);
        paint.setTextSize(13f);
        canvas.drawText("Total Annual Income: ₹ " + incomeAmount + "/-", 70, incomeY + 65, paint);
        canvas.drawText("(In Words: Rupees " + incomeAmount + " Only)", 70, incomeY + 85, paint);

        // Purpose Clause
        paint.setTextSize(11f);
        canvas.drawText("This certificate is issued for the purpose of Education/Scholarship/Other.", 50, incomeY + 140, paint);
        canvas.drawText("This certificate is valid for the financial year " + year + ".", 50, incomeY + 160, paint);

        // --- 6. SIGNATURE BLOCK ---
        paint.setFakeBoldText(true);
        canvas.drawText("Place: " + taluka, 50, 700, paint);
        canvas.drawText("Date: " + currentDate, 50, 720, paint);

        // Designation Box
        borderPaint.setStrokeWidth(1f);
        canvas.drawRect(350, 650, 540, 750, borderPaint);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Digital Signature", 445, 670, paint);
        paint.setTextSize(10f);
        canvas.drawText("Tahsildar / Naib Tahsildar", 445, 730, paint);
        canvas.drawText(taluka + ", Maharashtra", 445, 745, paint);

        // Footer
        paint.setTextSize(8f);
        paint.setFakeBoldText(false);
        canvas.drawText("System generated document. Accuracy depends on applicant's declaration.", 297, 800, paint);

        pdfDocument.finishPage(page);

        File file = new File(context.getExternalFilesDir(null), filename);
        try {
            pdfDocument.writeTo(new FileOutputStream(file));
        } catch (IOException e) { e.printStackTrace(); }
        pdfDocument.close();
        return file;
    }


    public static File generateDeathCertificatePDF(Context context, String filename,String deceasedName, String gender, String dod, String placeOfDeath, String fatherHusbandName, String motherName, String village, String taluka, String dist) {
        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        Paint borderPaint = new Paint();

        // --- DATE LOGIC ---
        java.util.Date now = new java.util.Date();
        java.text.SimpleDateFormat dateFormatter = new java.text.SimpleDateFormat("dd/MM/yyyy");
        String currentDate = dateFormatter.format(now);

        // A4 Size (595 x 842 points)
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        // --- 1. DOUBLE BORDER ---
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(2f);
        canvas.drawRect(20, 20, 575, 822, borderPaint);
        borderPaint.setStrokeWidth(0.5f);
        canvas.drawRect(25, 25, 570, 817, borderPaint);

        // --- 2. HEADER ---
        paint.setTextSize(16f);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("FORM NO. 6", 297, 50, paint);

        paint.setTextSize(14f);
        canvas.drawText("DEATH CERTIFICATE", 297, 75, paint);

        paint.setTextSize(11f);
        paint.setFakeBoldText(false);
        canvas.drawText("GOVERNMENT OF MAHARASHTRA", 297, 95, paint);
        canvas.drawText("HEALTH DEPARTMENT - GRAMPANCHAYAT " + village.toUpperCase(), 297, 110, paint);
        canvas.drawText("(Issued under Section 12/17 of the Registration of Births and Deaths Act, 1969)", 297, 125, paint);

        // --- 3. REGISTRATION DETAILS ---
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(10f);
        canvas.drawText("Registration No: " + (System.currentTimeMillis() / 1000000), 50, 160, paint);
        canvas.drawText("Date of Registration: " + currentDate, 400, 160, paint);

        // --- 4. MAIN BODY ---
        paint.setTextSize(12f);
        int startY = 210;

        canvas.drawText("This is to certify that the following information has been taken from the", 50, startY, paint);
        canvas.drawText("original record of death which is the register for Village " + village + ",", 50, startY + 20, paint);
        canvas.drawText("Taluka " + taluka + " of District " + dist + " of State Maharashtra.", 50, startY + 40, paint);

        // Information Table Style
        int tableY = startY + 80;
        paint.setFakeBoldText(true);

        canvas.drawText("Name of Deceased :", 50, tableY, paint);
        paint.setFakeBoldText(false);
        canvas.drawText(deceasedName.toUpperCase(), 220, tableY, paint);

        paint.setFakeBoldText(true);
        canvas.drawText("Gender :", 50, tableY + 30, paint);
        paint.setFakeBoldText(false);
        canvas.drawText(gender, 220, tableY + 30, paint);

        paint.setFakeBoldText(true);
        canvas.drawText("Date of Death :", 50, tableY + 60, paint);
        paint.setFakeBoldText(false);
        canvas.drawText(dod, 220, tableY + 60, paint);

        paint.setFakeBoldText(true);
        canvas.drawText("Place of Death :", 50, tableY + 90, paint);
        paint.setFakeBoldText(false);
        canvas.drawText(placeOfDeath, 220, tableY + 90, paint);

        paint.setFakeBoldText(true);
        canvas.drawText("Name of Father/Husband :", 50, tableY + 120, paint);
        paint.setFakeBoldText(false);
        canvas.drawText(fatherHusbandName.toUpperCase(), 220, tableY + 120, paint);

        paint.setFakeBoldText(true);
        canvas.drawText("Name of Mother :", 50, tableY + 150, paint);
        paint.setFakeBoldText(false);
        canvas.drawText(motherName.toUpperCase(), 220, tableY + 150, paint);

        // --- 5. SIGNATURE BLOCK ---
        paint.setFakeBoldText(true);
        canvas.drawText("Date of Issue: " + currentDate, 50, 720, paint);

        borderPaint.setStrokeWidth(1f);
        canvas.drawRect(350, 650, 540, 750, borderPaint);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Digital Signature", 445, 670, paint);
        paint.setTextSize(10f);
        canvas.drawText("Registrar (Birth & Death)", 445, 730, paint);
        canvas.drawText("Grampanchayat " + village, 445, 745, paint);

        // Footer Note
        paint.setTextSize(8f);
        paint.setFakeBoldText(false);
        canvas.drawText("Ensure that this certificate is used only for legal purposes.", 297, 800, paint);

        pdfDocument.finishPage(page);

        File file = new File(context.getExternalFilesDir(null), filename);
        try {
            pdfDocument.writeTo(new FileOutputStream(file));
        } catch (IOException e) { e.printStackTrace(); }
        pdfDocument.close();
        return file;
    }


    public static File generateResidentCertificatePDF(Context context, String filename,String name, String fatherHusbandName, String village, String taluka, String dist, String yearsSince) {
        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        Paint borderPaint = new Paint();

        // --- DATE LOGIC ---
        java.util.Date now = new java.util.Date();
        java.text.SimpleDateFormat dateFormatter = new java.text.SimpleDateFormat("dd/MM/yyyy");
        String currentDate = dateFormatter.format(now);

        // A4 Size (595 x 842 points)
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        // --- 1. DOUBLE BORDER ---
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(2f);
        canvas.drawRect(20, 20, 575, 822, borderPaint);
        borderPaint.setStrokeWidth(0.5f);
        canvas.drawRect(25, 25, 570, 817, borderPaint);

        // --- 2. HEADER ---
        paint.setTextSize(16f);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("RESIDENT CERTIFICATE", 297, 60, paint);

        paint.setTextSize(12f);
        canvas.drawText("GOVERNMENT OF MAHARASHTRA", 297, 80, paint);
        canvas.drawText("GRAMPANCHAYAT OFFICE, " + village.toUpperCase(), 297, 100, paint);

        // --- 3. METADATA ---
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(10f);
        paint.setFakeBoldText(false);
        canvas.drawText("Outward No: RES/" + (System.currentTimeMillis() / 100000), 50, 140, paint);
        canvas.drawText("Date: " + currentDate, 450, 140, paint);

        // --- 4. TITLE ---
        paint.setTextSize(15f);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("TO WHOMSOEVER IT MAY CONCERN", 297, 190, paint);

        // --- 5. MAIN CONTENT ---
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setFakeBoldText(false);
        paint.setTextSize(12f);

        int startY = 250;
        String l1 = "This is to certify that Shri/Kumari " + name.toUpperCase();
        String l2 = "Son/Daughter/Wife of " + fatherHusbandName.toUpperCase() + " is a";
        String l3 = "bonafide resident of Village " + village + ", Taluka " + taluka;
        String l4 = "District " + dist + " in the State of Maharashtra.";
        String l5 = "He/She has been staying at the above-mentioned address for";
        String l6 = "the last " + yearsSince + " years.";

        canvas.drawText(l1, 50, startY, paint);
        canvas.drawText(l2, 50, startY + 25, paint);
        canvas.drawText(l3, 50, startY + 50, paint);
        canvas.drawText(l4, 50, startY + 75, paint);
        canvas.drawText(l5, 50, startY + 110, paint);
        canvas.drawText(l6, 50, startY + 135, paint);

        // Character Clause
        canvas.drawText("To the best of my knowledge, he/she bears a good moral character.", 50, startY + 180, paint);

        // --- 6. SIGNATURE BLOCK ---
        paint.setFakeBoldText(true);
        canvas.drawText("Place: " + village, 50, 700, paint);
        canvas.drawText("Date: " + currentDate, 50, 720, paint);

        // Designation Box
        borderPaint.setStrokeWidth(1f);
        canvas.drawRect(350, 650, 540, 750, borderPaint);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Signature & Stamp", 445, 670, paint);
        paint.setTextSize(10f);
        canvas.drawText("Gramsevak / Sarpanch", 445, 730, paint);
        canvas.drawText("Grampanchayat " + village, 445, 745, paint);

        // Footer
        paint.setTextSize(8f);
        paint.setFakeBoldText(false);
        canvas.drawText("Note: This certificate is issued based on local inquiry and self-declaration.", 297, 800, paint);

        pdfDocument.finishPage(page);

        File file = new File(context.getExternalFilesDir(null), filename);
        try {
            pdfDocument.writeTo(new FileOutputStream(file));
        } catch (IOException e) { e.printStackTrace(); }
        pdfDocument.close();
        return file;
    }

    public static File generateSmallFamilyPDF(Context context,String filename, String name, String fatherHusbandName, String gender, String village, String taluka, String dist, String childrenCount) {
        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        Paint borderPaint = new Paint();

        // --- DATE LOGIC ---
        java.util.Date now = new java.util.Date();
        java.text.SimpleDateFormat dateFormatter = new java.text.SimpleDateFormat("dd/MM/yyyy");
        String currentDate = dateFormatter.format(now);

        // A4 Size (595 x 842 points)
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        // --- 1. DOUBLE BORDER ---
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(2f);
        canvas.drawRect(20, 20, 575, 822, borderPaint);
        borderPaint.setStrokeWidth(0.5f);
        canvas.drawRect(25, 25, 570, 817, borderPaint);

        // --- 2. HEADER ---
        paint.setTextSize(16f);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("DECLARATION (FORM-A)", 297, 60, paint);

        paint.setTextSize(14f);
        canvas.drawText("SMALL FAMILY CERTIFICATE", 297, 85, paint);

        // --- 3. TITLE ---
        paint.setTextSize(11f);
        paint.setFakeBoldText(false);
        canvas.drawText("(As per Maharashtra Civil Services Declaration of Small Family Rules, 2005)", 297, 110, paint);

        // --- 4. MAIN CONTENT ---
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(12f);

        int startY = 180;
        String prefix = gender.equalsIgnoreCase("Male") ? "Shri " : "Smt/Kum ";
        String relation = gender.equalsIgnoreCase("Male") ? "son of " : "daughter/wife of ";

        canvas.drawText("I, " + prefix + name.toUpperCase() + ",", 50, startY, paint);
        canvas.drawText(relation + fatherHusbandName.toUpperCase() + ",", 50, startY + 25, paint);
        canvas.drawText("aged ______ years, resident of Village " + village + ", Taluka " + taluka + ",", 50, startY + 50, paint);
        canvas.drawText("District " + dist + ", do hereby declare as follows:", 50, startY + 75, paint);

        // Declaration Clauses
        int clauseY = startY + 120;
        paint.setFakeBoldText(true);
        canvas.drawText("1. I have submitted my application for the post of _________________.", 50, clauseY, paint);

        paint.setFakeBoldText(false);
        canvas.drawText("2. I have " + childrenCount + " living children as on today.", 50, clauseY + 30, paint);
        canvas.drawText("   Out of these, the number of children born after 28th March 2005", 50, clauseY + 50, paint);
        canvas.drawText("   is _______ (mention number if any).", 50, clauseY + 70, paint);

        canvas.drawText("3. I am aware that if any of the information provided by me is found", 50, clauseY + 110, paint);
        canvas.drawText("   to be incorrect, I shall be liable for disqualification for the", 50, clauseY + 130, paint);
        canvas.drawText("   said post and/or service.", 50, clauseY + 150, paint);

        // --- 5. SIGNATURE BLOCK ---
        paint.setFakeBoldText(true);
        canvas.drawText("Place: " + village, 50, 680, paint);
        canvas.drawText("Date: " + currentDate, 50, 705, paint);

        // Right aligned signature
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("________________________", 545, 715, paint);
        canvas.drawText("(Signature of Applicant)", 545, 735, paint);
        paint.setTextSize(10f);
        canvas.drawText(name.toUpperCase(), 545, 755, paint);

        // Footer
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(8f);
        paint.setFakeBoldText(false);
        canvas.drawText("This is a self-declaration format as per Government of Maharashtra norms.", 297, 800, paint);

        pdfDocument.finishPage(page);

        File file = new File(context.getExternalFilesDir(null), filename);
        try {
            pdfDocument.writeTo(new FileOutputStream(file));
        } catch (IOException e) { e.printStackTrace(); }
        pdfDocument.close();
        return file;
    }


    public static File generateUnemploymentPDF(Context context, String filename,String name, String fatherHusbandName, String dob, String education, String village, String taluka, String dist) {
        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        Paint borderPaint = new Paint();

        // --- DATE LOGIC ---
        java.util.Date now = new java.util.Date();
        java.text.SimpleDateFormat dateFormatter = new java.text.SimpleDateFormat("dd/MM/yyyy");
        String currentDate = dateFormatter.format(now);

        // A4 Size (595 x 842 points)
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        // --- 1. DOUBLE BORDER ---
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(2f);
        canvas.drawRect(20, 20, 575, 822, borderPaint);
        borderPaint.setStrokeWidth(0.5f);
        canvas.drawRect(25, 25, 570, 817, borderPaint);

        // --- 2. HEADER ---
        paint.setTextSize(16f);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("UNEMPLOYMENT CERTIFICATE", 297, 60, paint);

        paint.setTextSize(12f);
        canvas.drawText("GOVERNMENT OF MAHARASHTRA", 297, 80, paint);
        canvas.drawText("OFFICE OF THE TAHSILDAR / SDO, " + dist.toUpperCase(), 297, 100, paint);

        // --- 3. METADATA ---
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(10f);
        paint.setFakeBoldText(false);
        canvas.drawText("Outward No: UNEM/" + (System.currentTimeMillis() / 100000), 50, 140, paint);
        canvas.drawText("Date: " + currentDate, 450, 140, paint);

        // --- 4. TITLE ---
        paint.setTextSize(15f);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("CERTIFICATE OF UNEMPLOYMENT", 297, 190, paint);

        // --- 5. MAIN CONTENT ---
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setFakeBoldText(false);
        paint.setTextSize(12f);

        int startY = 250;
        String l1 = "This is to certify that Shri/Kumari " + name.toUpperCase();
        String l2 = "Son/Daughter of " + fatherHusbandName.toUpperCase() + ", of Village " + village;
        String l3 = "Taluka " + taluka + ", in District " + dist + " is a resident of";
        String l4 = "Maharashtra State.";

        canvas.drawText(l1, 50, startY, paint);
        canvas.drawText(l2, 50, startY + 25, paint);
        canvas.drawText(l3, 50, startY + 50, paint);
        canvas.drawText(l4, 50, startY + 75, paint);

        // Details Table
        int infoY = startY + 120;
        paint.setFakeBoldText(true);
        canvas.drawText("Applicant Details:", 50, infoY, paint);
        paint.setFakeBoldText(false);
        canvas.drawText("1. Date of Birth      : " + dob, 70, infoY + 30, paint);
        canvas.drawText("2. Qualification      : " + education, 70, infoY + 55, paint);
        canvas.drawText("3. Employment Status  : Currently Unemployed", 70, infoY + 80, paint);

        // Confirmation
        int statementY = infoY + 130;
        String s1 = "It is further certified that as per the records and local inquiry,";
        String s2 = "he/she is not employed in any Government, Semi-Government, or";
        String s3 = "Private sector and has no fixed source of income as of today.";

        canvas.drawText(s1, 50, statementY, paint);
        canvas.drawText(s2, 50, statementY + 25, paint);
        canvas.drawText(s3, 50, statementY + 50, paint);

        // Purpose
        canvas.drawText("This certificate is issued for the purpose of _________________.", 50, statementY + 90, paint);

        // --- 6. SIGNATURE BLOCK ---
        paint.setFakeBoldText(true);
        canvas.drawText("Place: " + taluka, 50, 720, paint);
        canvas.drawText("Date: " + currentDate, 50, 740, paint);

        borderPaint.setStrokeWidth(1f);
        canvas.drawRect(350, 650, 540, 750, borderPaint);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Digital Signature", 445, 670, paint);
        paint.setTextSize(10f);
        canvas.drawText("Authorized Officer", 445, 730, paint);
        canvas.drawText(dist + ", Maharashtra", 445, 745, paint);

        // Footer
        paint.setTextSize(8f);
        paint.setFakeBoldText(false);
        canvas.drawText("Note: This certificate is based on the information provided by the applicant.", 297, 800, paint);

        pdfDocument.finishPage(page);

        File file = new File(context.getExternalFilesDir(null), filename);
        try {
            pdfDocument.writeTo(new FileOutputStream(file));
        } catch (IOException e) { e.printStackTrace(); }
        pdfDocument.close();
        return file;
    }


    public static File generateMarriageCertificatePDF(Context context, String filename,String groomName, String brideName, String marriageDate, String marriagePlace, String village, String taluka, String dist, String groomPhotoPath, String bridePhotoPath) {
        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        Paint borderPaint = new Paint();

        java.util.Date now = new java.util.Date();
        java.text.SimpleDateFormat dateFormatter = new java.text.SimpleDateFormat("dd/MM/yyyy");
        String currentDate = dateFormatter.format(now);

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        // --- 1. BORDER ---
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(2f);
        canvas.drawRect(20, 20, 575, 822, borderPaint);

        // --- 2. HEADER ---
        paint.setTextSize(16f);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("FORM NO. 16 (Rule 10)", 297, 50, paint);
        canvas.drawText("MARRIAGE CERTIFICATE", 297, 75, paint);

        paint.setTextSize(10f);
        paint.setFakeBoldText(false);
        canvas.drawText("GOVERNMENT OF MAHARASHTRA", 297, 95, paint);
        canvas.drawText("Issued under Maharashtra Regulation of Marriage Bureaus and Registration of Marriages Act, 1998", 297, 110, paint);

        // --- 3. PHOTO LOGIC ---
        // फोटोची जागा ठरवणे (Groom - Left, Bride - Right)
        drawPhoto(canvas, groomPhotoPath, 80, 140, "GROOM");
        drawPhoto(canvas, bridePhotoPath, 415, 140, "BRIDE");

        // --- 4. MAIN CONTENT ---
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(12f);
        int startY = 320;

        canvas.drawText("This is to certify that the marriage between:", 50, startY, paint);

        paint.setFakeBoldText(true);
        canvas.drawText("Groom: " + groomName.toUpperCase(), 50, startY + 30, paint);
        canvas.drawText("Bride: " + brideName.toUpperCase(), 50, startY + 55, paint);
        paint.setFakeBoldText(false);

        canvas.drawText("was solemnized on (Date): " + marriageDate, 50, startY + 90, paint);
        canvas.drawText("at (Place of Marriage): " + marriagePlace, 50, startY + 115, paint);
        canvas.drawText("in the presence of witnesses as per the rules of local authority.", 50, startY + 140, paint);

        // Registration Details
        int regY = startY + 180;
        canvas.drawText("Registration No: " + (System.currentTimeMillis() / 100000), 50, regY, paint);
        canvas.drawText("Registration Date: " + currentDate, 50, regY + 25, paint);
        canvas.drawText("Village/City: " + village + ", Taluka: " + taluka, 50, regY + 50, paint);

        // --- 5. SIGNATURE BLOCK ---
        paint.setFakeBoldText(true);
        canvas.drawText("Date: " + currentDate, 50, 720, paint);

        borderPaint.setStrokeWidth(1f);
        canvas.drawRect(350, 680, 540, 760, borderPaint);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Registrar of Marriages", 445, 775, paint);
        paint.setTextSize(10f);
        canvas.drawText("Grampanchayat/Municipal Council", 445, 790, paint);

        pdfDocument.finishPage(page);

        File file = new File(context.getExternalFilesDir(null), filename);
        try {
            pdfDocument.writeTo(new FileOutputStream(file));
        } catch (IOException e) { e.printStackTrace(); }
        pdfDocument.close();
        return file;
    }

    // --- फोटो ड्रॉ करण्यासाठी हेल्पवर मेथड ---
    private static void drawPhoto(Canvas canvas, String path, int x, int y, String label) {
        Paint paint = new Paint();
        Paint border = new Paint();
        border.setStyle(Paint.Style.STROKE);
        border.setStrokeWidth(1f);

        int width = 100;
        int height = 120;

        // फोटोची चौकट (Empty Box)
        canvas.drawRect(x, y, x + width, y + height, border);

        File imgFile = new File(path);
        if (imgFile.exists()) {
            Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
            if (bitmap != null) {
                // फोटो रिसाईज करून चौकटीत बसवणे
                Rect dest = new Rect(x, y, x + width, y + height);
                canvas.drawBitmap(bitmap, null, dest, paint);
            }
        } else {
            // जर फोटो सापडला नाही तर मजकूर दाखवणे
            paint.setTextSize(10f);
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("No Photo", x + (width / 2), y + (height / 2), paint);
        }

        // लेबल (GROOM/BRIDE)
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(label, x + (width / 2), y + height + 15, paint);
    }
}


