package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.*;
import com.teleport.marketplace.entity.Order.Incoterms;
import com.teleport.marketplace.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Trade Document Generation Service
 * 
 * Auto-generates trade documents for orders.
 * Implements International Trade Centre standards.
 * 
 * Generated Documents:
 * - Proforma Invoice
 * - Commercial Invoice
 * - Packing List
 * - Certificate of Origin (Draft)
 * 
 * Monetization:
 * - Free tier: Drafts only
 * - Pro tier: Final documents included
 * - Pay-per-document option available
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TradeDocumentGenerationService {

    private final OrderRepository orderRepository;
    private final AuditLogService auditLogService;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final String TEMPLATE_VERSION = "1.0.0";

    // ============================================================
    // PROFORMA INVOICE
    // ============================================================

    /**
     * Generate a Proforma Invoice for an order.
     */
    @Transactional(readOnly = true)
    public ProformaInvoiceData generateProformaInvoice(Long orderId, User requestor) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        String documentNumber = generateDocumentNumber("PI", order);

        ProformaInvoiceData invoice = ProformaInvoiceData.builder()
                .documentNumber(documentNumber)
                .issueDate(LocalDate.now())
                .validUntil(LocalDate.now().plusDays(30))
                .orderNumber(order.getOrderNumber())
                .buyer(extractBuyerInfo(order))
                .seller(extractSellerInfo(order))
                .items(extractOrderItems(order))
                .subtotal(order.getTotalAmount())
                .currency(order.getCurrency())
                .incoterms(order.getIncoterms())
                .paymentTerms("100% Escrow before shipment")
                .deliveryTerms(getDeliveryTerms(order.getIncoterms()))
                .notes("This is a proforma invoice and not a demand for payment.")
                .templateVersion(TEMPLATE_VERSION)
                .isDraft(true)
                .build();

        auditLogService.log(
                requestor,
                "PROFORMA_INVOICE_GENERATED",
                "Order",
                orderId,
                "Proforma invoice generated: " + documentNumber,
                null, null);

        log.info("Proforma invoice generated: order={}, doc={}", order.getOrderNumber(), documentNumber);

        return invoice;
    }

    // ============================================================
    // COMMERCIAL INVOICE
    // ============================================================

    /**
     * Generate a Commercial Invoice for an order.
     */
    @Transactional(readOnly = true)
    public CommercialInvoiceData generateCommercialInvoice(Long orderId, User requestor) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        // Validate order has been paid
        if (order.getStatus() == Order.OrderStatus.PENDING_PAYMENT) {
            throw new IllegalStateException("Order must be paid before generating commercial invoice");
        }

        String documentNumber = generateDocumentNumber("CI", order);

        CommercialInvoiceData invoice = CommercialInvoiceData.builder()
                .documentNumber(documentNumber)
                .issueDate(LocalDate.now())
                .orderNumber(order.getOrderNumber())
                .buyer(extractBuyerInfo(order))
                .seller(extractSellerInfo(order))
                .consignee(extractBuyerInfo(order)) // Usually same as buyer
                .shipTo(extractShipToInfo(order))
                .items(extractOrderItems(order))
                .subtotal(order.getTotalAmount())
                .freightCharges(BigDecimal.ZERO) // Would be calculated based on incoterms
                .insuranceCharges(BigDecimal.ZERO)
                .totalAmount(order.getTotalAmount())
                .currency(order.getCurrency())
                .incoterms(order.getIncoterms())
                .countryOfOrigin(extractCountryOfOrigin(order))
                .hsCode(extractHsCode(order))
                .paymentTerms("Escrow secured")
                .bankDetails(extractSellerBankDetails(order))
                .templateVersion(TEMPLATE_VERSION)
                .isDraft(true)
                .build();

        auditLogService.log(
                requestor,
                "COMMERCIAL_INVOICE_GENERATED",
                "Order",
                orderId,
                "Commercial invoice generated: " + documentNumber,
                null, null);

        log.info("Commercial invoice generated: order={}, doc={}", order.getOrderNumber(), documentNumber);

        return invoice;
    }

    // ============================================================
    // PACKING LIST
    // ============================================================

    /**
     * Generate a Packing List for an order.
     */
    @Transactional(readOnly = true)
    public PackingListData generatePackingList(Long orderId, User requestor) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        String documentNumber = generateDocumentNumber("PL", order);

        PackingListData packingList = PackingListData.builder()
                .documentNumber(documentNumber)
                .issueDate(LocalDate.now())
                .orderNumber(order.getOrderNumber())
                .invoiceReference(generateDocumentNumber("CI", order))
                .shipper(extractSellerInfo(order))
                .consignee(extractBuyerInfo(order))
                .packages(extractPackageInfo(order))
                .totalPackages(1) // Would be from actual package data
                .totalGrossWeight(new BigDecimal("0.00"))
                .totalNetWeight(new BigDecimal("0.00"))
                .totalVolume(new BigDecimal("0.00"))
                .weightUnit("KG")
                .volumeUnit("CBM")
                .shippingMarks("As per contract")
                .templateVersion(TEMPLATE_VERSION)
                .isDraft(true)
                .build();

        auditLogService.log(
                requestor,
                "PACKING_LIST_GENERATED",
                "Order",
                orderId,
                "Packing list generated: " + documentNumber,
                null, null);

        log.info("Packing list generated: order={}, doc={}", order.getOrderNumber(), documentNumber);

        return packingList;
    }

    // ============================================================
    // CERTIFICATE OF ORIGIN (DRAFT)
    // ============================================================

    /**
     * Generate a Certificate of Origin draft.
     * Note: Official certificates must be issued by authorized chambers of
     * commerce.
     */
    @Transactional(readOnly = true)
    public CertificateOfOriginData generateCertificateOfOriginDraft(Long orderId, User requestor) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        String documentNumber = generateDocumentNumber("COO", order);

        CertificateOfOriginData coo = CertificateOfOriginData.builder()
                .documentNumber(documentNumber)
                .issueDate(LocalDate.now())
                .orderNumber(order.getOrderNumber())
                .exporter(extractSellerInfo(order))
                .consignee(extractBuyerInfo(order))
                .countryOfOrigin(extractCountryOfOrigin(order))
                .countryOfDestination(extractDestinationCountry(order))
                .meansOfTransport("As per Bill of Lading")
                .items(extractCOOItems(order))
                .declarationText(getCOODeclarationText())
                .templateVersion(TEMPLATE_VERSION)
                .isDraft(true)
                .issuingAuthority("DRAFT - To be certified by Chamber of Commerce")
                .build();

        auditLogService.log(
                requestor,
                "COO_DRAFT_GENERATED",
                "Order",
                orderId,
                "Certificate of Origin draft generated: " + documentNumber,
                null, null);

        log.info("COO draft generated: order={}, doc={}", order.getOrderNumber(), documentNumber);

        return coo;
    }

    // ============================================================
    // HELPER METHODS
    // ============================================================

    private String generateDocumentNumber(String prefix, Order order) {
        return String.format("%s-%s-%s",
                prefix,
                order.getOrderNumber().replace("ORD-", ""),
                DATE_FORMAT.format(LocalDate.now()).replace("-", ""));
    }

    private PartyInfo extractBuyerInfo(Order order) {
        Company company = order.getBuyerCompany();
        User user = order.getBuyer();
        return new PartyInfo(
                company.getCompanyName(),
                company.getAddress(),
                company.getCountry(),
                company.getTaxVatId(),
                user.getName(),
                company.getContactPhone(),
                company.getContactEmail());
    }

    private PartyInfo extractSellerInfo(Order order) {
        Company company = order.getSellerCompany();
        User user = order.getSeller();
        return new PartyInfo(
                company.getCompanyName(),
                company.getAddress(),
                company.getCountry(),
                company.getTaxVatId(),
                user.getName(),
                company.getContactPhone(),
                company.getContactEmail());
    }

    private PartyInfo extractShipToInfo(Order order) {
        // Would come from shipping address on order
        return extractBuyerInfo(order);
    }

    private List<LineItem> extractOrderItems(Order order) {
        // Would come from order line items
        RFQ rfq = order.getRfq();
        return List.of(new LineItem(
                1,
                rfq.getTitle(),
                rfq.getDescription(),
                "", // HS Code
                rfq.getQuantity(),
                rfq.getUnit(),
                order.getTotalAmount().divide(BigDecimal.valueOf(rfq.getQuantity()), 2, java.math.RoundingMode.HALF_UP),
                order.getTotalAmount()));
    }

    private List<PackageInfo> extractPackageInfo(Order order) {
        return List.of(new PackageInfo(
                1,
                "Carton",
                "As per order",
                1,
                new BigDecimal("0.00"),
                new BigDecimal("0.00"),
                "N/A"));
    }

    private List<COOItem> extractCOOItems(Order order) {
        RFQ rfq = order.getRfq();
        return List.of(new COOItem(
                1,
                rfq.getTitle(),
                rfq.getQuantity().toString() + " " + rfq.getUnit(),
                extractCountryOfOrigin(order)));
    }

    private String extractCountryOfOrigin(Order order) {
        return order.getSellerCompany().getCountry();
    }

    private String extractDestinationCountry(Order order) {
        return order.getBuyerCompany().getCountry();
    }

    private String extractHsCode(Order order) {
        return order.getRfq().getProductCategory() != null ? "TBD" : "";
    }

    private String extractSellerBankDetails(Order order) {
        return "Payment via Teleport Escrow - Bank details provided upon request";
    }

    private String getDeliveryTerms(Incoterms incoterms) {
        return incoterms.getDescription() + " - " + incoterms.name();
    }

    private String getCOODeclarationText() {
        return "The undersigned declares that the goods described above originate in the country shown " +
                "and comply with the origin rules in force.";
    }

    // ============================================================
    // DATA RECORDS
    // ============================================================

    public record PartyInfo(
            String companyName,
            String address,
            String country,
            String taxId,
            String contactPerson,
            String phone,
            String email) {
    }

    public record LineItem(
            int lineNumber,
            String description,
            String details,
            String hsCode,
            int quantity,
            String unit,
            BigDecimal unitPrice,
            BigDecimal totalPrice) {
    }

    public record PackageInfo(
            int packageNumber,
            String packageType,
            String contents,
            int quantity,
            BigDecimal grossWeight,
            BigDecimal netWeight,
            String dimensions) {
    }

    public record COOItem(
            int lineNumber,
            String description,
            String quantity,
            String originCountry) {
    }

    @lombok.Builder
    public record ProformaInvoiceData(
            String documentNumber,
            LocalDate issueDate,
            LocalDate validUntil,
            String orderNumber,
            PartyInfo buyer,
            PartyInfo seller,
            List<LineItem> items,
            BigDecimal subtotal,
            String currency,
            Incoterms incoterms,
            String paymentTerms,
            String deliveryTerms,
            String notes,
            String templateVersion,
            boolean isDraft) {
    }

    @lombok.Builder
    public record CommercialInvoiceData(
            String documentNumber,
            LocalDate issueDate,
            String orderNumber,
            PartyInfo buyer,
            PartyInfo seller,
            PartyInfo consignee,
            PartyInfo shipTo,
            List<LineItem> items,
            BigDecimal subtotal,
            BigDecimal freightCharges,
            BigDecimal insuranceCharges,
            BigDecimal totalAmount,
            String currency,
            Incoterms incoterms,
            String countryOfOrigin,
            String hsCode,
            String paymentTerms,
            String bankDetails,
            String templateVersion,
            boolean isDraft) {
    }

    @lombok.Builder
    public record PackingListData(
            String documentNumber,
            LocalDate issueDate,
            String orderNumber,
            String invoiceReference,
            PartyInfo shipper,
            PartyInfo consignee,
            List<PackageInfo> packages,
            int totalPackages,
            BigDecimal totalGrossWeight,
            BigDecimal totalNetWeight,
            BigDecimal totalVolume,
            String weightUnit,
            String volumeUnit,
            String shippingMarks,
            String templateVersion,
            boolean isDraft) {
    }

    @lombok.Builder
    public record CertificateOfOriginData(
            String documentNumber,
            LocalDate issueDate,
            String orderNumber,
            PartyInfo exporter,
            PartyInfo consignee,
            String countryOfOrigin,
            String countryOfDestination,
            String meansOfTransport,
            List<COOItem> items,
            String declarationText,
            String templateVersion,
            boolean isDraft,
            String issuingAuthority) {
    }
}
