package com.example.healthtech;

import java.nio.charset.StandardCharsets;

public final class ReportPdf {
    public byte[] render(Appointment appointment) {
        String text = "Appointment report | patient=" + appointment.patientReference()
                + " | clinician=" + appointment.clinician()
                + " | scheduled=" + appointment.scheduledAt();
        String body = "BT /F1 11 Tf 40 760 Td (" + escape(text) + ") Tj ET";
        String pdf = "%PDF-1.4\n"
                + "1 0 obj<</Type/Catalog/Pages 2 0 R>>endobj\n"
                + "2 0 obj<</Type/Pages/Count 1/Kids[3 0 R]>>endobj\n"
                + "3 0 obj<</Type/Page/Parent 2 0 R/MediaBox[0 0 612 792]/Resources<</Font<</F1 4 0 R>>>>/Contents 5 0 R>>endobj\n"
                + "4 0 obj<</Type/Font/Subtype/Type1/BaseFont/Helvetica>>endobj\n"
                + "5 0 obj<</Length " + body.length() + ">>stream\n" + body + "\nendstream endobj\n"
                + "trailer<</Root 1 0 R>>\n%%EOF\n";
        return pdf.getBytes(StandardCharsets.US_ASCII);
    }

    private String escape(String value) { return value.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)"); }
}
