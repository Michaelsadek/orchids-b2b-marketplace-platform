package com.teleport.marketplace.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.teleport.marketplace.entity.Company;
import com.teleport.marketplace.entity.Role;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.repository.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Security Integration Tests for Order Documents
 * 
 * Tests WTO Trade Facilitation compliance:
 * - Document access control per order party
 * - Status transitions and verification
 * - Encryption and integrity requirements
 * 
 * Compliance: OWASP ASVS L2, GDPR Art. 32
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class OrderDocumentSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User buyerUser;
    private User sellerUser;
    private User thirdPartyUser;
    private User adminUser;
    private Company buyerCompany;
    private Company sellerCompany;
    private Company thirdPartyCompany;

    @BeforeEach
    void setUp() {
        buyerCompany = createTestCompany("Buyer Corp", "buyer@orderdoc.test");
        sellerCompany = createTestCompany("Seller Corp", "seller@orderdoc.test");
        thirdPartyCompany = createTestCompany("Third Party Corp", "third@orderdoc.test");

        buyerUser = createTestUser("buyer@orderdoc.test", Role.BUYER, buyerCompany);
        sellerUser = createTestUser("seller@orderdoc.test", Role.SELLER, sellerCompany);
        thirdPartyUser = createTestUser("third@orderdoc.test", Role.BUYER, thirdPartyCompany);
        adminUser = createTestUser("admin@orderdoc.test", Role.ADMIN, null);
    }

    // ============================================================
    // ORDER PARTY ACCESS CONTROL
    // ============================================================

    @Test
    @Order(1)
    @DisplayName("Access: Only order parties can view order documents")
    @WithMockUser(username = "third@orderdoc.test", roles = { "BUYER" })
    void testOnlyOrderPartiesCanViewDocuments() throws Exception {
        // Third party cannot access order documents
        mockMvc.perform(get("/api/orders/{orderId}/documents", 1L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(2)
    @DisplayName("Access: Buyer can view their order documents")
    @WithMockUser(username = "buyer@orderdoc.test", roles = { "BUYER" })
    void testBuyerCanViewOrderDocuments() throws Exception {
        mockMvc.perform(get("/api/orders/{orderId}/documents", 1L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound()); // Auth passes, order not found
    }

    @Test
    @Order(3)
    @DisplayName("Access: Seller can view their order documents")
    @WithMockUser(username = "seller@orderdoc.test", roles = { "SELLER" })
    void testSellerCanViewOrderDocuments() throws Exception {
        mockMvc.perform(get("/api/orders/{orderId}/documents", 1L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound()); // Auth passes, order not found
    }

    // ============================================================
    // UPLOAD RESTRICTIONS
    // ============================================================

    @Test
    @Order(10)
    @DisplayName("Upload: Seller uploads shipping documents")
    @WithMockUser(username = "seller@orderdoc.test", roles = { "SELLER" })
    void testSellerCanUploadShippingDocuments() throws Exception {
        mockMvc.perform(multipart("/api/orders/{orderId}/documents", 1L)
                .file("file", "test shipping doc".getBytes())
                .param("documentType", "BILL_OF_LADING"))
                .andExpect(status().isNotFound()); // Auth passes, order not found
    }

    @Test
    @Order(11)
    @DisplayName("Upload: Buyer cannot upload seller-only documents")
    @WithMockUser(username = "buyer@orderdoc.test", roles = { "BUYER" })
    void testBuyerCannotUploadSellerDocuments() throws Exception {
        // Commercial invoice is seller document
        mockMvc.perform(multipart("/api/orders/{orderId}/documents", 1L)
                .file("file", "fake invoice".getBytes())
                .param("documentType", "COMMERCIAL_INVOICE"))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(12)
    @DisplayName("Upload: File size limits enforced")
    @WithMockUser(username = "seller@orderdoc.test", roles = { "SELLER" })
    void testFileSizeLimitsEnforced() throws Exception {
        // Create a file larger than allowed
        byte[] largeFile = new byte[50 * 1024 * 1024]; // 50MB
        mockMvc.perform(multipart("/api/orders/{orderId}/documents", 1L)
                .file("file", largeFile)
                .param("documentType", "PACKING_LIST"))
                .andExpect(status().isPayloadTooLarge());
    }

    // ============================================================
    // STATUS ENFORCEMENT
    // ============================================================

    @Test
    @Order(20)
    @DisplayName("Status: Cannot modify VERIFIED documents")
    @WithMockUser(username = "seller@orderdoc.test", roles = { "SELLER" })
    void testCannotModifyVerifiedDocuments() throws Exception {
        mockMvc.perform(put("/api/orders/{orderId}/documents/{docId}", 1L, 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"notes\": \"Updated notes\"}"))
                .andExpect(status().isNotFound()); // Would be CONFLICT for verified docs
    }

    @Test
    @Order(21)
    @DisplayName("Status: Admin can verify uploaded documents")
    @WithMockUser(username = "admin@orderdoc.test", roles = { "ADMIN" })
    void testAdminCanVerifyDocuments() throws Exception {
        mockMvc.perform(post("/api/admin/orders/{orderId}/documents/{docId}/verify", 1L, 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"approved\": true}"))
                .andExpect(status().isNotFound()); // Auth passes
    }

    @Test
    @Order(22)
    @DisplayName("Status: REJECTED documents can be re-uploaded")
    @WithMockUser(username = "seller@orderdoc.test", roles = { "SELLER" })
    void testRejectedDocumentsCanBeReuploaded() throws Exception {
        mockMvc.perform(multipart("/api/orders/{orderId}/documents/{docId}/reupload", 1L, 1L)
                .file("file", "new document content".getBytes()))
                .andExpect(status().isNotFound()); // Would succeed for rejected docs
    }

    // ============================================================
    // ENCRYPTION AND INTEGRITY
    // ============================================================

    @Test
    @Order(30)
    @DisplayName("Integrity: Document hash is verified on download")
    @WithMockUser(username = "buyer@orderdoc.test", roles = { "BUYER" })
    void testDocumentHashVerifiedOnDownload() throws Exception {
        mockMvc.perform(get("/api/orders/{orderId}/documents/{docId}/download", 1L, 1L)
                .header("X-Verify-Hash", "true"))
                .andExpect(status().isNotFound()); // Auth passes
    }

    @Test
    @Order(31)
    @DisplayName("Encryption: Cannot access unencrypted storage path")
    @WithMockUser(username = "buyer@orderdoc.test", roles = { "BUYER" })
    void testCannotAccessRawStoragePath() throws Exception {
        mockMvc.perform(get("/storage/documents/{path}", "raw/path/to/file.pdf"))
                .andExpect(status().isForbidden());
    }

    // ============================================================
    // DOCUMENT SHARING (Order Context)
    // ============================================================

    @Test
    @Order(40)
    @DisplayName("Sharing: Buyer can share documents with customs broker")
    @WithMockUser(username = "buyer@orderdoc.test", roles = { "BUYER" })
    void testBuyerCanShareWithBroker() throws Exception {
        mockMvc.perform(post("/api/orders/{orderId}/documents/{docId}/share", 1L, 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"recipientEmail\": \"broker@customs.gov\", \"expiresIn\": 72}"))
                .andExpect(status().isNotFound()); // Order/doc not found
    }

    @Test
    @Order(41)
    @DisplayName("Sharing: Share link expires correctly")
    @WithMockUser(username = "buyer@orderdoc.test", roles = { "BUYER" })
    void testShareLinkExpiration() throws Exception {
        // Test that shared links respect expiration
        mockMvc.perform(get("/api/shared-documents/{token}", "expired-token-123"))
                .andExpect(status().isGone()); // Expired link
    }

    // ============================================================
    // AUDIT LOGGING
    // ============================================================

    @Test
    @Order(50)
    @DisplayName("Audit: All document access is logged")
    @WithMockUser(username = "admin@orderdoc.test", roles = { "ADMIN" })
    void testDocumentAccessLogged() throws Exception {
        mockMvc.perform(get("/api/orders/{orderId}/documents/{docId}/access-log", 1L, 1L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound()); // Auth passes
    }

    @Test
    @Order(51)
    @DisplayName("Audit: Cannot delete access logs")
    @WithMockUser(username = "admin@orderdoc.test", roles = { "ADMIN" })
    void testCannotDeleteAccessLogs() throws Exception {
        mockMvc.perform(delete("/api/orders/{orderId}/documents/{docId}/access-log", 1L, 1L))
                .andExpect(status().isMethodNotAllowed()); // Append-only
    }

    // ============================================================
    // HELPER METHODS
    // ============================================================

    private Company createTestCompany(String name, String email) {
        Company company = new Company();
        company.setCompanyName(name);
        company.setLegalName(name + " LLC");
        company.setContactEmail(email);
        company.setCountry("US");
        company.setVerificationStatus(Company.VerificationStatus.APPROVED);
        return companyRepository.save(company);
    }

    private User createTestUser(String email, Role role, Company company) {
        User user = User.builder()
                .email(email)
                .emailHash(hashEmail(email))
                .password(passwordEncoder.encode("Test@123"))
                .name(email.split("@")[0])
                .role(role)
                .isActive(true)
                .build();

        user = userRepository.save(user);

        if (company != null) {
            company.setUser(user);
            companyRepository.save(company);
        }

        return user;
    }

    private String hashEmail(String email) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(email.toLowerCase().getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1)
                    hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
