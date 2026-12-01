package com.civicsphere.api.controller;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class SimplePdf {
    private SimplePdf() {}

    public static byte[] create(String text) {
        List<String> lines = new ArrayList<>();
        for (String line : text.replaceAll("[^\\x20-\\x7E\\n]", " ").split("\n")) {
            for (int i = 0; i < line.length(); i += 95) {
                lines.add(line.substring(i, Math.min(i + 95, line.length())));
            }
        }
        StringBuilder content = new StringBuilder("BT /F1 10 Tf 40 800 Td 14 TL\n");
        for (String line : lines) {
            content.append("(").append(escape(line)).append(") Tj T*\n");
        }
        content.append("ET");
        byte[] contentBytes = content.toString().getBytes(StandardCharsets.ISO_8859_1);
        StringBuilder pdf = new StringBuilder();
        pdf.append("%PDF-1.4\n");
        int[] offsets = new int[6];
        offsets[1] = pdf.length();
        pdf.append("1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n");
        offsets[2] = pdf.length();
        pdf.append("2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n");
        offsets[3] = pdf.length();
        pdf.append("3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >> endobj\n");
        pdf.append("4 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n");
        offsets[5] = pdf.length();
        pdf.append("5 0 obj << /Length ").append(contentBytes.length).append(" >> stream\n");
        pdf.append(content).append("\nendstream endobj\n");
        int xref = pdf.length();
        pdf.append("xref\n0 6\n0000000000 65535 f \n");
        for (int i = 1; i <= 5; i++) {
            pdf.append(String.format("%010d 00000 n \n", offsets[i]));
        }
        pdf.append("trailer << /Size 6 /Root 1 0 R >>\nstartxref\n").append(xref).append("\n%%EOF");
        return pdf.toString().getBytes(StandardCharsets.ISO_8859_1);
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }
}
