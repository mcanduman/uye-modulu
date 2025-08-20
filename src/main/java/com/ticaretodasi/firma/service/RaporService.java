package com.ticaretodasi.firma.service;

import com.ticaretodasi.firma.model.Belge;
import com.ticaretodasi.firma.model.Egitim;
import com.ticaretodasi.firma.model.Firma;
import com.ticaretodasi.firma.model.Bilgi;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

public class RaporService {

    public byte[] generateExcelReport(Firma firma, List<Egitim> egitimler, List<Bilgi> bilgiler, List<Belge> belgeler) throws IOException {
        Workbook workbook = new XSSFWorkbook();

        // Firma Bilgileri Sayfası
        Sheet firmaSheet = workbook.createSheet("Firma Bilgileri");
        createFirmaSheet(firmaSheet, firma);

        // Eğitimler Sayfası
        Sheet egitimSheet = workbook.createSheet("Alınan Eğitimler");
        createEgitimSheet(egitimSheet, egitimler);

        // Diğer Bilgiler Sayfası
        Sheet bilgiSheet = workbook.createSheet("Diğer Bilgiler");
        createBilgiSheet(bilgiSheet, bilgiler);

        // Belgeler Sayfası
        Sheet belgeSheet = workbook.createSheet("Alınan Belgeler");
        createBelgeSheet(belgeSheet, belgeler);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        return outputStream.toByteArray();
    }

    public String generateTxtReport(Firma firma, List<Egitim> egitimler, List<Bilgi> bilgiler, List<Belge> belgeler) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("         FIRMA RAPORU\n");
        sb.append("========================================\n\n");

        // Firma Bilgileri
        sb.append("--- Firma Bilgileri ---\n");
        sb.append("Firma Adı: ").append(firma.getFirmaAdi()).append("\n");
        sb.append("Sektör: ").append(firma.getSektor()).append("\n");
        sb.append("Üye No: ").append(firma.getUyeNo()).append("\n");
        sb.append("Firma No: ").append(firma.getFirmaNo()).append("\n");
        sb.append("Mersis No: ").append(firma.getMersisNo()).append("\n");
        sb.append("Vergi No: ").append(firma.getVergiNo()).append("\n");
        sb.append("Adres: ").append(firma.getAdres()).append("\n\n");

        // Eğitimler
        sb.append("--- Alınan Eğitimler ---\n");
        if (egitimler.isEmpty()) {
            sb.append("Kayıtlı eğitim bulunmamaktadır.\n");
        } else {
            for (Egitim egitim : egitimler) {
                sb.append("Eğitim Adı: ").append(egitim.getEgitimAdi()).append(", Tarih: ").append(egitim.getEgitimTarihi()).append(", Eğitmen: ").append(egitim.getEgitmen()).append("\n");
            }
        }
        sb.append("\n");

        // Diğer Bilgiler
        sb.append("--- Diğer Bilgiler ---\n");
        if (bilgiler.isEmpty()) {
            sb.append("Kayıtlı diğer bilgi bulunmamaktadır.\n");
        } else {
            for (Bilgi bilgi : bilgiler) {
                sb.append("Bilgi Türü: ").append(bilgi.getBilgiTuru()).append(", İçerik: ").append(bilgi.getBilgiIcerigi()).append("\n");
            }
        }
        sb.append("\n");

        // Belgeler
        sb.append("--- Alınan Belgeler ---\n");
        if (belgeler.isEmpty()) {
            sb.append("Kayıtlı belge bulunmamaktadır.\n");
        } else {
            for (Belge belge : belgeler) {
                sb.append("Belge Adı: ").append(belge.getBelgeAdi()).append(", Türü: ").append(belge.getBelgeTuru()).append(", Tarih: ").append(belge.getVerilisTarihi()).append("\n");
            }
        }

        return sb.toString();
    }

    private void createFirmaSheet(Sheet sheet, Firma firma) {
        String[] headers = {"Alan", "Değer"};
        Object[][] data = {
                {"Firma Adı", firma.getFirmaAdi()},
                {"Sektör", firma.getSektor()},
                {"Üye No", firma.getUyeNo()},
                {"Firma No", firma.getFirmaNo()},
                {"Mersis No", firma.getMersisNo()},
                {"Vergi No", firma.getVergiNo()},
                {"Adres", firma.getAdres()},
                {"Kuruluş Tarihi", firma.getCreationDate()}
        };
        createSheetContent(sheet, headers, data);
    }

    private void createEgitimSheet(Sheet sheet, List<Egitim> egitimler) {
        String[] headers = {"Eğitim Adı", "Tarih", "Eğitmen"};
        Object[][] data = new Object[egitimler.size()][3];
        for (int i = 0; i < egitimler.size(); i++) {
            Egitim e = egitimler.get(i);
            data[i] = new Object[]{e.getEgitimAdi(), e.getEgitimTarihi().toString(), e.getEgitmen()};
        }
        createSheetContent(sheet, headers, data);
    }

    private void createBilgiSheet(Sheet sheet, List<Bilgi> bilgiler) {
        String[] headers = {"Bilgi Türü", "İçerik"};
        Object[][] data = new Object[bilgiler.size()][2];
        for (int i = 0; i < bilgiler.size(); i++) {
            Bilgi b = bilgiler.get(i);
            data[i] = new Object[]{b.getBilgiTuru(), b.getBilgiIcerigi()};
        }
        createSheetContent(sheet, headers, data);
    }

    private void createBelgeSheet(Sheet sheet, List<Belge> belgeler) {
        String[] headers = {"Belge Adı", "Türü", "Veriliş Tarihi"};
        Object[][] data = new Object[belgeler.size()][3];
        for (int i = 0; i < belgeler.size(); i++) {
            Belge b = belgeler.get(i);
            data[i] = new Object[]{b.getBelgeAdi(), b.getBelgeTuru(), b.getVerilisTarihi().toString()};
        }
        createSheetContent(sheet, headers, data);
    }

    private void createSheetContent(Sheet sheet, String[] headers, Object[][] data) {
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }

        int rowNum = 1;
        for (Object[] rowData : data) {
            Row row = sheet.createRow(rowNum++);
            for (int i = 0; i < rowData.length; i++) {
                Cell cell = row.createCell(i);
                if (rowData[i] instanceof String) {
                    cell.setCellValue((String) rowData[i]);
                } else if (rowData[i] instanceof Integer) {
                    cell.setCellValue((Integer) rowData[i]);
                }
            }
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
}
