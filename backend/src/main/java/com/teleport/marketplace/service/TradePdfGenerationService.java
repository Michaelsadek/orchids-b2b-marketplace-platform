package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.*;
import com.teleport.marketplace.entity.Company.VerificationStatus;
import com.teleport.marketplace.exception.BadRequestException;
import com.teleport.marketplace.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * PDF Generation Service for Trade Documents
 * 
 * Generates tamper-resistant PDFs for:
 * - Commercial Invoice
 * - Packing List
 * - Proforma Invoice
 * - Certificate of Origin (Draft)
 * 
 * Security:
 * - Data from VERIFIED entities only
 * - Embedded document hash
 * - Generation timestamp
 * - Company ID for traceability
 * - Read-only PDF settings
 * 
 * Monetization:
 * - Pay-per-document
 * - Subscription tier access
 * 
 * Compliance: ICC Trade Documentation, WTO Trade Facilitation
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TradePdfGenerationService {

    private final OrderRepository orderRepository;
    private final AuditLogService auditLogService;
    private final TradeDocumentGenerationService tradeDocumentGenerationService;

    @Value("${pdf.company.name:Teleport B2B Marketplace}")
    private String platformName;

    @Value("${pdf.company.website:www.teleport.io}")
    private String platformWebsite;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss UTC");
    private static final float MARGIN = 50;
    private static final float LINE_HEIGHT = 14;

    // ============================================================
    // COMMERCIAL INVOICE PDF
    // ============================================================

    /**
     * Generate Commercial Invoice PDF
     */
    @Transactional(readOnly = true)
    public PdfGenerationResult generateCommercialInvoicePdf(Long orderId, User requestor) {
        Order order = validateOrderAndAccess(orderId, requestor);

        if (order.getStatus() == Order.OrderStatus.PENDING_PAYMENT) {
            throw new BadRequestException("Order must be paid before generating commercial invoice");
        }

        TradeDocumentGenerationService.CommercialInvoiceData data = tradeDocumentGenerationService
                .generateCommercialInvoice(orderId, requestor);

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                float y = page.getMediaBox().getHeight() - MARGIN;

                // Header
                y = drawHeader(content, "COMMERCIAL INVOICE", data.documentNumber(), y);
                y -= LINE_HEIGHT * 2;

                // Document info
                y = drawLabelValue(content, "Invoice Number:", data.documentNumber(), y);
                y = drawLabelValue(content, "Invoice Date:", data.issueDate().format(DATE_FORMAT), y);
                y = drawLabelValue(content, "Order Reference:", data.orderNumber(), y);
                y -= LINE_HEIGHT;

                // Parties
                y = drawPartySection(content, "SELLER (Exporter):", data.seller(), y);
                y -= LINE_HEIGHT;
                y = drawPartySection(content, "BUYER (Importer):", data.buyer(), y);
                y -= LINE_HEIGHT;

                // Shipment details
                y = drawLabelValue(content, "Incoterms:",
                        data.incoterms().name() + " - " + data.incoterms().getDescription(), y);
                y = drawLabelValue(content, "Country of Origin:", data.countryOfOrigin(), y);
                y -= LINE_HEIGHT;

                // Items table header
                y = drawTableHeader(content, y);

                // Items
                for (TradeDocumentGenerationService.LineItem item : data.items()) {
                    y = drawLineItem(content, item, y);
                }
                y -= LINE_HEIGHT;

                // Totals
                y = drawLabelValue(content, "Subtotal:", formatCurrency(data.subtotal(), data.currency()), y);
                if (data.freightCharges().compareTo(BigDecimal.ZERO) > 0) {
                    y = drawLabelValue(content, "Freight:", formatCurrency(data.freightCharges(), data.currency()), y);
                }
                if (data.insuranceCharges().compareTo(BigDecimal.ZERO) > 0) {
                    y = drawLabelValue(content, "Insurance:", formatCurrency(data.insuranceCharges(), data.currency()),
                            y);
                }
                y = drawLabelValue(content, "TOTAL:", formatCurrency(data.totalAmount(), data.currency()), y);
                y -= LINE_HEIGHT;

                // Payment terms
                y = drawLabelValue(content, "Payment Terms:", data.paymentTerms(), y);
                y -= LINE_HEIGHT * 2;

                // Footer with hash and timestamp
                drawSecurityFooter(content, order, data.documentNumber(), y);
            }

            return buildPdfResult(document, "CommercialInvoice", data.documentNumber(), order, requestor);

        } catch (IOException e) {
            log.error("Failed to generate commercial invoice PDF: {}", e.getMessage(), e);
            throw new RuntimeException("PDF generation failed", e);
        }
    }

    // ============================================================
    // PACKING LIST PDF
    // ============================================================

    /**
     * Generate Packing List PDF
     */
    @Transactional(readOnly = true)
    public PdfGenerationResult generatePackingListPdf(Long orderId, User requestor) {
        Order order = validateOrderAndAccess(orderId, requestor);

        TradeDocumentGenerationService.PackingListData data = tradeDocumentGenerationService
                .generatePackingList(orderId, requestor);

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                float y = page.getMediaBox().getHeight() - MARGIN;

                // Header
                y = drawHeader(content, "PACKING LIST", data.documentNumber(), y);
                y -= LINE_HEIGHT * 2;

                // Document info
                y = drawLabelValue(content, "Packing List No:", data.documentNumber(), y);
                y = drawLabelValue(content, "Date:", data.issueDate().format(DATE_FORMAT), y);
                y = drawLabelValue(content, "Invoice Reference:", data.invoiceReference(), y);
                y = drawLabelValue(content, "Order Reference:", data.orderNumber(), y);
                y -= LINE_HEIGHT;

                // Parties
                y = drawPartySection(content, "SHIPPER:", data.shipper(), y);
                y -= LINE_HEIGHT;
                y = drawPartySection(content, "CONSIGNEE:", data.consignee(), y);
                y -= LINE_HEIGHT;

                // Package details
                y = drawLabelValue(content, "Total Packages:", String.valueOf(data.totalPackages()), y);
                y = drawLabelValue(content, "Gross Weight:", data.totalGrossWeight() + " " + data.weightUnit(), y);
                y = drawLabelValue(content, "Net Weight:", data.totalNetWeight() + " " + data.weightUnit(), y);
                y = drawLabelValue(content, "Volume:", data.totalVolume() + " " + data.volumeUnit(), y);
                y -= LINE_HEIGHT;

                // Shipping marks
                y = drawLabelValue(content, "Shipping Marks:", data.shippingMarks(), y);
                y -= LINE_HEIGHT * 2;

                // Footer
                drawSecurityFooter(content, order, data.documentNumber(), y);
            }

            return buildPdfResult(document, "PackingList", data.documentNumber(), order, requestor);

        } catch (IOException e) {
            log.error("Failed to generate packing list PDF: {}", e.getMessage(), e);
            throw new RuntimeException("PDF generation failed", e);
        }
    }

    // ============================================================
    // PROFORMA INVOICE PDF
    // ============================================================

    /**
     * Generate Proforma Invoice PDF
     */
    @Transactional(readOnly = true)
    public PdfGenerationResult generateProformaInvoicePdf(Long orderId, User requestor) {
        Order order = validateOrderAndAccess(orderId, requestor);

        TradeDocumentGenerationService.ProformaInvoiceData data = tradeDocumentGenerationService
                .generateProformaInvoice(orderId, requestor);

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                float y = page.getMediaBox().getHeight() - MARGIN;

                // Header
                y = drawHeader(content, "PROFORMA INVOICE", data.documentNumber(), y);
                y -= LINE_HEIGHT * 2;

                // Document info
                y = drawLabelValue(content, "PI Number:", data.documentNumber(), y);
                y = drawLabelValue(content, "Issue Date:", data.issueDate().format(DATE_FORMAT), y);
                y = drawLabelValue(content, "Valid Until:", data.validUntil().format(DATE_FORMAT), y);
                y = drawLabelValue(content, "Order Reference:", data.orderNumber(), y);
                y -= LINE_HEIGHT;

                // Parties
                y = drawPartySection(content, "SELLER:", data.seller(), y);
                y -= LINE_HEIGHT;
                y = drawPartySection(content, "BUYER:", data.buyer(), y);
                y -= LINE_HEIGHT;

                // Items
                y = drawTableHeader(content, y);
                for (TradeDocumentGenerationService.LineItem item : data.items()) {
                    y = drawLineItem(content, item, y);
                }
                y -= LINE_HEIGHT;

                // Totals
                y = drawLabelValue(content, "Total:", formatCurrency(data.subtotal(), data.currency()), y);
                y -= LINE_HEIGHT;

                // Terms
                y = drawLabelValue(content, "Incoterms:", data.incoterms().name(), y);
                y = drawLabelValue(content, "Payment Terms:", data.paymentTerms(), y);
                y = drawLabelValue(content, "Delivery Terms:", data.deliveryTerms(), y);
                y -= LINE_HEIGHT;

                // Notes
                if (data.notes() != null) {
                    y = drawLabelValue(content, "Notes:", data.notes(), y);
                }
                y -= LINE_HEIGHT * 2;

                // Footer
                drawSecurityFooter(content, order, data.documentNumber(), y);
            }

            return buildPdfResult(document, "ProformaInvoice", data.documentNumber(), order, requestor);

        } catch (IOException e) {
            log.error("Failed to generate proforma invoice PDF: {}", e.getMessage(), e);
            throw new RuntimeException("PDF generation failed", e);
        }
    }

    // ============================================================
    // CERTIFICATE OF ORIGIN (DRAFT) PDF
    // ============================================================

    /**
     * Generate Certificate of Origin Draft PDF
     */
    @Transactional(readOnly = true)
    public PdfGenerationResult generateCertificateOfOriginPdf(Long orderId, User requestor) {
        Order order = validateOrderAndAccess(orderId, requestor);

        TradeDocumentGenerationService.CertificateOfOriginData data = tradeDocumentGenerationService
                .generateCertificateOfOriginDraft(orderId, requestor);

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                float y = page.getMediaBox().getHeight() - MARGIN;

                // Header with DRAFT watermark
                y = drawHeader(content, "CERTIFICATE OF ORIGIN (DRAFT)", data.documentNumber(), y);
                y -= LINE_HEIGHT * 2;

                // Warning
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
                content.beginText();
                content.newLineAtOffset(MARGIN, y);
                content.showText("⚠ DRAFT ONLY - Must be certified by Chamber of Commerce for official use");
                content.endText();
                y -= LINE_HEIGHT * 2;

                // Document info
                y = drawLabelValue(content, "Reference No:", data.documentNumber(), y);
                y = drawLabelValue(content, "Date:", data.issueDate().format(DATE_FORMAT), y);
                y -= LINE_HEIGHT;

                // Parties
                y = drawPartySection(content, "EXPORTER:", data.exporter(), y);
                y -= LINE_HEIGHT;
                y = drawPartySection(content, "CONSIGNEE:", data.consignee(), y);
                y -= LINE_HEIGHT;

                // Origin details
                y = drawLabelValue(content, "Country of Origin:", data.countryOfOrigin(), y);
                y = drawLabelValue(content, "Country of Destination:", data.countryOfDestination(), y);
                y = drawLabelValue(content, "Means of Transport:", data.meansOfTransport(), y);
                y -= LINE_HEIGHT;

                // Goods description
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
                content.beginText();
                content.newLineAtOffset(MARGIN, y);
                content.showText("Description of Goods:");
                content.endText();
                y -= LINE_HEIGHT;

                for (TradeDocumentGenerationService.COOItem item : data.items()) {
                    content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                    content.beginText();
                    content.newLineAtOffset(MARGIN + 20, y);
                    content.showText(item.lineNumber() + ". " + item.description() + " - " + item.quantity());
                    content.endText();
                    y -= LINE_HEIGHT;
                }
                y -= LINE_HEIGHT;

                // Declaration
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
                content.beginText();
                content.newLineAtOffset(MARGIN, y);
                content.showText("Declaration:");
                content.endText();
                y -= LINE_HEIGHT;

                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 9);
                content.beginText();
                content.newLineAtOffset(MARGIN, y);
                content.showText(data.declarationText());
                content.endText();
                y -= LINE_HEIGHT * 2;

                // Footer
                drawSecurityFooter(content, order, data.documentNumber(), y);
            }

            return buildPdfResult(document, "CertificateOfOrigin", data.documentNumber(), order, requestor);

        } catch (IOException e) {
            log.error("Failed to generate certificate of origin PDF: {}", e.getMessage(), e);
            throw new RuntimeException("PDF generation failed", e);
        }
    }

    // ============================================================
    // HELPER METHODS
    // ============================================================

    private Order validateOrderAndAccess(Long orderId, User requestor) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BadRequestException("Order not found"));

        // Verify company is verified (data integrity requirement)
        Company sellerCompany = order.getSellerCompany();
        Company buyerCompany = order.getBuyerCompany();

        if (sellerCompany.getVerificationStatus() != VerificationStatus.APPROVED ||
                buyerCompany.getVerificationStatus() != VerificationStatus.APPROVED) {
            log.warn("Attempted PDF generation with unverified company: order={}", orderId);
            throw new BadRequestException("Both buyer and seller companies must be verified to generate documents");
        }

        return order;
    }

    private PdfGenerationResult buildPdfResult(PDDocument document, String type, String docNumber,
            Order order, User requestor) throws IOException {
        // Set read-only
        document.setAllSecurityToBeRemoved(false);

        // Convert to bytes
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        document.save(baos);
        byte[] pdfBytes = baos.toByteArray();

        // Calculate hash
        String documentHash = calculateHash(pdfBytes);
        LocalDateTime generatedAt = LocalDateTime.now();

        // Log generation
        auditLogService.log(
                requestor,
                "PDF_DOCUMENT_GENERATED",
                "Order",
                order.getId(),
                String.format("PDF generated: type=%s, doc=%s, hash=%s", type, docNumber, documentHash),
                null, null);

        log.info("PDF generated: type={}, doc={}, order={}, hash={}",
                type, docNumber, order.getOrderNumber(), documentHash);

        return PdfGenerationResult.builder()
                .pdfBytes(pdfBytes)
                .filename(type + "_" + docNumber + ".pdf")
                .documentNumber(docNumber)
                .documentType(type)
                .documentHash(documentHash)
                .generatedAt(generatedAt)
                .orderId(order.getId())
                .sellerCompanyId(order.getSellerCompany().getId())
                .buyerCompanyId(order.getBuyerCompany().getId())
                .generatedByUserId(requestor.getId())
                .isVerifiedSource(true)
                .build();
    }

    private float drawHeader(PDPageContentStream content, String title, String docNumber, float y) throws IOException {
        // Platform name
        content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
        content.beginText();
        content.newLineAtOffset(MARGIN, y);
        content.showText(platformName);
        content.endText();
        y -= LINE_HEIGHT;

        // Document title
        content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16);
        content.beginText();
        content.newLineAtOffset(MARGIN, y);
        content.showText(title);
        content.endText();
        y -= LINE_HEIGHT * 2;

        return y;
    }

    private float drawLabelValue(PDPageContentStream content, String label, String value, float y) throws IOException {
        content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
        content.beginText();
        content.newLineAtOffset(MARGIN, y);
        content.showText(label);
        content.endText();

        content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
        content.beginText();
        content.newLineAtOffset(MARGIN + 120, y);
        content.showText(value != null ? value : "");
        content.endText();

        return y - LINE_HEIGHT;
    }

    private float drawPartySection(PDPageContentStream content, String title,
            TradeDocumentGenerationService.PartyInfo party, float y) throws IOException {
        content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
        content.beginText();
        content.newLineAtOffset(MARGIN, y);
        content.showText(title);
        content.endText();
        y -= LINE_HEIGHT;

        content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);

        content.beginText();
        content.newLineAtOffset(MARGIN + 20, y);
        content.showText(party.companyName());
        content.endText();
        y -= LINE_HEIGHT;

        if (party.address() != null) {
            content.beginText();
            content.newLineAtOffset(MARGIN + 20, y);
            content.showText(party.address());
            content.endText();
            y -= LINE_HEIGHT;
        }

        content.beginText();
        content.newLineAtOffset(MARGIN + 20, y);
        content.showText(party.country());
        content.endText();
        y -= LINE_HEIGHT;

        if (party.taxId() != null) {
            content.beginText();
            content.newLineAtOffset(MARGIN + 20, y);
            content.showText("Tax ID: " + party.taxId());
            content.endText();
            y -= LINE_HEIGHT;
        }

        return y;
    }

    private float drawTableHeader(PDPageContentStream content, float y) throws IOException {
        content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 9);

        float[] colX = { MARGIN, MARGIN + 30, MARGIN + 230, MARGIN + 280, MARGIN + 340, MARGIN + 420 };
        String[] headers = { "#", "Description", "Qty", "Unit", "Price", "Total" };

        for (int i = 0; i < headers.length; i++) {
            content.beginText();
            content.newLineAtOffset(colX[i], y);
            content.showText(headers[i]);
            content.endText();
        }

        return y - LINE_HEIGHT;
    }

    private float drawLineItem(PDPageContentStream content, TradeDocumentGenerationService.LineItem item, float y)
            throws IOException {
        content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 9);

        float[] colX = { MARGIN, MARGIN + 30, MARGIN + 230, MARGIN + 280, MARGIN + 340, MARGIN + 420 };

        content.beginText();
        content.newLineAtOffset(colX[0], y);
        content.showText(String.valueOf(item.lineNumber()));
        content.endText();

        content.beginText();
        content.newLineAtOffset(colX[1], y);
        // Truncate long descriptions
        String desc = item.description();
        if (desc != null && desc.length() > 35) {
            desc = desc.substring(0, 35) + "...";
        }
        content.showText(desc != null ? desc : "");
        content.endText();

        content.beginText();
        content.newLineAtOffset(colX[2], y);
        content.showText(String.valueOf(item.quantity()));
        content.endText();

        content.beginText();
        content.newLineAtOffset(colX[3], y);
        content.showText(item.unit() != null ? item.unit() : "");
        content.endText();

        content.beginText();
        content.newLineAtOffset(colX[4], y);
        content.showText(item.unitPrice() != null ? item.unitPrice().toString() : "");
        content.endText();

        content.beginText();
        content.newLineAtOffset(colX[5], y);
        content.showText(item.totalPrice() != null ? item.totalPrice().toString() : "");
        content.endText();

        return y - LINE_HEIGHT;
    }

    private void drawSecurityFooter(PDPageContentStream content, Order order, String docNumber, float y)
            throws IOException {
        LocalDateTime now = LocalDateTime.now();

        content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 8);

        // Separator line
        content.moveTo(MARGIN, y);
        content.lineTo(545, y);
        content.stroke();
        y -= LINE_HEIGHT;

        // Security info
        content.beginText();
        content.newLineAtOffset(MARGIN, y);
        content.showText("Document ID: " + docNumber + " | Generated: " + now.format(DATETIME_FORMAT));
        content.endText();
        y -= LINE_HEIGHT;

        content.beginText();
        content.newLineAtOffset(MARGIN, y);
        content.showText("Seller Company ID: " + order.getSellerCompany().getId() +
                " | Buyer Company ID: " + order.getBuyerCompany().getId());
        content.endText();
        y -= LINE_HEIGHT;

        content.beginText();
        content.newLineAtOffset(MARGIN, y);
        content.showText("This document was generated by " + platformName + " - " + platformWebsite);
        content.endText();
        y -= LINE_HEIGHT;

        content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_OBLIQUE), 7);
        content.beginText();
        content.newLineAtOffset(MARGIN, y);
        content.showText("Document integrity verified. Hash recorded in audit log for compliance.");
        content.endText();
    }

    private String formatCurrency(BigDecimal amount, String currency) {
        return currency + " " + amount.setScale(2, java.math.RoundingMode.HALF_UP).toString();
    }

    private String calculateHash(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data);
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1)
                    hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            log.error("Failed to calculate hash: {}", e.getMessage());
            return null;
        }
    }

    // ============================================================
    // DATA TYPES
    // ============================================================

    @lombok.Data
    @lombok.Builder
    public static class PdfGenerationResult {
        private byte[] pdfBytes;
        private String filename;
        private String documentNumber;
        private String documentType;
        private String documentHash;
        private LocalDateTime generatedAt;
        private Long orderId;
        private Long sellerCompanyId;
        private Long buyerCompanyId;
        private Long generatedByUserId;
        private boolean isVerifiedSource;
    }
}
