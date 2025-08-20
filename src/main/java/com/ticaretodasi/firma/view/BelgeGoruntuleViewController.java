package com.ticaretodasi.firma.view;

import com.ticaretodasi.firma.model.Belge;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

import java.awt.Desktop;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Base64;

public class BelgeGoruntuleViewController {

    @FXML
    private StackPane contentPane;

    @FXML
    private ImageView imageView;

    public void setBelge(Belge belge) {
        System.out.println("BelgeGoruntuleViewController: setBelge called.");
        if (belge == null) {
            System.out.println("BelgeGoruntuleViewController: Belge object is null.");
            return;
        }
        System.out.println("BelgeGoruntuleViewController: Belge Adi: " + belge.getBelgeAdi());
        System.out.println("BelgeGoruntuleViewController: Belge Turu: " + belge.getBelgeTuru());

        if (belge.getDosyaIcerik() == null) {
            System.out.println("BelgeGoruntuleViewController: Dosya Icerik is null.");
            // Handle null belge or content
            return;
        }
        System.out.println("BelgeGoruntuleViewController: Dosya Icerik boyutu: " + belge.getDosyaIcerik().length + " bytes.");


        String belgeTuru = belge.getBelgeTuru();
        byte[] belgeIcerigi = belge.getDosyaIcerik();

        if (belgeTuru.startsWith("image")) {
            System.out.println("BelgeGoruntuleViewController: Belge turu resim.");
            Image image = new Image(new ByteArrayInputStream(belgeIcerigi));
            imageView.setImage(image);
            imageView.setVisible(true);
        } else if (belgeTuru.equalsIgnoreCase("application/pdf") || belgeTuru.equalsIgnoreCase("pdf") || belgeTuru.equalsIgnoreCase("PDF Belgesi")) {
            System.out.println("BelgeGoruntuleViewController: Belge turu PDF.");
            try {
                File tempPdf = File.createTempFile("temp_pdf_", ".pdf");
                tempPdf.deleteOnExit();
                try (FileOutputStream fos = new FileOutputStream(tempPdf)) {
                    fos.write(belgeIcerigi);
                }
                System.out.println("BelgeGoruntuleViewController: PDF geçici dosyaya yazıldı: " + tempPdf.getAbsolutePath());

                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(tempPdf);
                    System.out.println("BelgeGoruntuleViewController: PDF varsayılan uygulama ile açıldı.");
                } else {
                    System.err.println("BelgeGoruntuleViewController: Masaüstü işlemleri desteklenmiyor. PDF açılamadı.");
                }
                imageView.setVisible(false);
            } catch (IOException e) {
                e.printStackTrace();
                System.err.println("BelgeGoruntuleViewController: PDF yüklenirken hata oluştu: " + e.getMessage());
                // Handle PDF loading error
            }
        } else { // Handle other document types
            System.out.println("BelgeGoruntuleViewController: Desteklenmeyen veya diğer belge turu: " + belgeTuru);
            try {
                // Attempt to get file extension from belge.getDosyaAdi()
                String fileExtension = "";
                if (belge.getDosyaAdi() != null) {
                    int dotIndex = belge.getDosyaAdi().lastIndexOf('.');
                    if (dotIndex > 0 && dotIndex < belge.getDosyaAdi().length() - 1) {
                        fileExtension = "." + belge.getDosyaAdi().substring(dotIndex + 1);
                    }
                }

                File tempFile = File.createTempFile("temp_doc_", fileExtension);
                tempFile.deleteOnExit();
                try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                    fos.write(belgeIcerigi);
                }
                System.out.println("BelgeGoruntuleViewController: Diğer belge geçici dosyaya yazıldı: " + tempFile.getAbsolutePath());

                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(tempFile);
                    System.out.println("BelgeGoruntuleViewController: Diğer belge varsayılan uygulama ile açıldı.");
                } else {
                    System.err.println("BelgeGoruntuleViewController: Masaüstü işlemleri desteklenmiyor. Belge açılamadı.");
                }
                imageView.setVisible(false);
            } catch (IOException e) {
                e.printStackTrace();
                System.err.println("BelgeGoruntuleViewController: Diğer belge yüklenirken hata oluştu: " + e.getMessage());
                // Handle loading error for other document types
            }
        }
    }
}
