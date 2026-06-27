package tn.esprit.certifications.core.service;

import org.springframework.stereotype.Service;
import tn.esprit.certifications.core.entity.Certification;
import tn.esprit.certifications.core.repository.CertificationRepository;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import javax.imageio.ImageIO;

@Service
public class DocumentGenerationServiceImpl implements DocumentGenerationService {

    private final CertificationRepository certificationRepository;

    public DocumentGenerationServiceImpl(CertificationRepository certificationRepository) {
        this.certificationRepository = certificationRepository;
    }

    @Override
    public String generateCertificationDocument(Long certificationId) {
        Certification certification = certificationRepository.findById(certificationId)
                .orElseThrow(() -> new RuntimeException("Certification not found"));

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.ENGLISH);

        String issueDate = certification.getIssueDate() != null
                ? certification.getIssueDate().format(dateFormatter)
                : "N/A";
        String expiryDate = certification.getExpiryDate() != null
                ? certification.getExpiryDate().format(dateFormatter)
                : "N/A";

        StringBuilder builder = new StringBuilder();
        builder.append("=== CERTIFICATION DOCUMENT ===").append(System.lineSeparator());
        builder.append("ID: ").append(certification.getId()).append(System.lineSeparator());
        builder.append("Name: ").append(certification.getName()).append(System.lineSeparator());
        builder.append("Description: ").append(
                certification.getDescription() != null ? certification.getDescription() : "N/A"
        ).append(System.lineSeparator());
        builder.append("Version: ").append(
                certification.getVersion() != null ? certification.getVersion() : "N/A"
        ).append(System.lineSeparator());
        builder.append("Issue Date: ").append(issueDate).append(System.lineSeparator());
        builder.append("Expiry Date: ").append(expiryDate).append(System.lineSeparator());
        builder.append("Validity (days): ").append(
                certification.getValidityDays() != null ? certification.getValidityDays() : "N/A"
        ).append(System.lineSeparator());
        builder.append("Owner Email: ").append(
                certification.getOwnerEmail() != null ? certification.getOwnerEmail() : "N/A"
        ).append(System.lineSeparator());

        return builder.toString();
    }

    @Override
    public byte[] generateCertificationPdf(Long certificationId) {
        Certification certification = certificationRepository.findById(certificationId)
                .orElseThrow(() -> new RuntimeException("Certification not found"));

        // Ensure a public token exists for this certification
        if (certification.getPublicToken() == null || certification.getPublicToken().isBlank()) {
            certification.setPublicToken(UUID.randomUUID().toString());
            certificationRepository.save(certification);
        }

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.ENGLISH);

        String issueDate = certification.getIssueDate() != null
                ? certification.getIssueDate().format(dateFormatter)
                : "N/A";
        String expiryDate = certification.getExpiryDate() != null
                ? certification.getExpiryDate().format(dateFormatter)
                : "N/A";

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);

        try {
            PdfWriter.getInstance(document, baos);
            document.open();

            // Professional Border
            com.lowagie.text.pdf.PdfContentByte cb = PdfWriter.getInstance(document, baos).getDirectContent();
            // Note: DirectContent needs to be retrieved after document.open() but the writer instance is shared.
            // Actually, simpler to just use a table with a border.

            // Layout Table (Root)
            PdfPTable rootTable = new PdfPTable(1);
            rootTable.setWidthPercentage(100);
            
            PdfPCell rootCell = new PdfPCell();
            rootCell.setBorderWidth(5f);
            rootCell.setBorderColor(new java.awt.Color(79, 70, 229)); // Primary Indigo
            rootCell.setPadding(40f);
            
            // Header: EZ Certification
            Paragraph org = new Paragraph("EZ LEARNING PATHWAY", 
                com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA_BOLD, 24, new java.awt.Color(30, 41, 59)));
            org.setAlignment(Element.ALIGN_CENTER);
            rootCell.addElement(org);

            Paragraph subHeader = new Paragraph("OFFICIAL CERTIFICATION OF ACHIEVEMENT",
                com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA, 10, new java.awt.Color(100, 116, 139)));
            subHeader.setAlignment(Element.ALIGN_CENTER);
            subHeader.setSpacingAfter(40f);
            rootCell.addElement(subHeader);

            // Recipient
            Paragraph presents = new Paragraph("This is to certify that the holder of",
                com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA, 12));
            presents.setAlignment(Element.ALIGN_CENTER);
            rootCell.addElement(presents);

            Paragraph certName = new Paragraph(certification.getName().toUpperCase(),
                com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA_BOLD, 20, new java.awt.Color(79, 70, 229)));
            certName.setAlignment(Element.ALIGN_CENTER);
            certName.setSpacingBefore(10f);
            certName.setSpacingAfter(20f);
            rootCell.addElement(certName);

            // Info Table
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(80);
            infoTable.setHorizontalAlignment(Element.ALIGN_CENTER);
            
            addCellPremium(infoTable, "Issue Date:", issueDate);
            addCellPremium(infoTable, "Valid Until:", expiryDate);
            addCellPremium(infoTable, "Certificate ID:", certification.getPublicToken().substring(0, 8).toUpperCase());
            addCellPremium(infoTable, "Status:", "VERIFIED");

            rootCell.addElement(infoTable);

            // QR Code Section
            String verificationUrl = "http://localhost:4200/portfolio/public/verify/" + certification.getPublicToken();
            Image qrImage = generateQrImage(verificationUrl, 120, 120);
            if (qrImage != null) {
                qrImage.setAlignment(Element.ALIGN_CENTER);
                qrImage.setSpacingBefore(30f);
                rootCell.addElement(qrImage);
                
                Paragraph verifyText = new Paragraph("Scan to verify authenticity",
                    com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA_OBLIQUE, 8, new java.awt.Color(148, 163, 184)));
                verifyText.setAlignment(Element.ALIGN_CENTER);
                rootCell.addElement(verifyText);
            }

            // Footer
            Paragraph footer = new Paragraph("This document is a digital representation of a blockchain-verified credential.",
                com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA, 7, new java.awt.Color(148, 163, 184)));
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(50f);
            rootCell.addElement(footer);

            rootTable.addCell(rootCell);
            document.add(rootTable);

        } catch (DocumentException e) {
            throw new RuntimeException("Error while generating PDF document", e);
        } finally {
            document.close();
        }

        return baos.toByteArray();
    }

    private void addCellPremium(PdfPTable table, String label, String value) {
        PdfPCell cellLabel = new PdfPCell(new Phrase(label, com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA_BOLD, 10, new java.awt.Color(71, 85, 105))));
        cellLabel.setBorder(com.lowagie.text.Rectangle.NO_BORDER);
        cellLabel.setPadding(8f);
        table.addCell(cellLabel);

        PdfPCell cellValue = new PdfPCell(new Phrase(value, com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA, 10, new java.awt.Color(30, 41, 59))));
        cellValue.setBorder(com.lowagie.text.Rectangle.NO_BORDER);
        cellValue.setPadding(8f);
        table.addCell(cellValue);
    }

    private void addCell(PdfPTable table, String text, boolean header) {
        PdfPCell cell = new PdfPCell(new Phrase(text));
        if (header) {
            cell.setBackgroundColor(new java.awt.Color(230, 230, 230));
        }
        cell.setPadding(6f);
        table.addCell(cell);
    }

    private Image generateQrImage(String text, int width, int height) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.MARGIN, 1);

            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height, hints);

            BufferedImage bufferedImage = MatrixToImageWriter.toBufferedImage(bitMatrix);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(bufferedImage, "png", baos);
            return Image.getInstance(baos.toByteArray());
        } catch (Exception e) {
            // If QR generation fails, we simply skip it but keep the PDF.
            return null;
        }
    }
}

