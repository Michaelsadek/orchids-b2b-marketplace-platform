package com.tradehub.marketplace.controller;

import com.tradehub.marketplace.entity.User;
import com.tradehub.marketplace.security.ResourceAccessEvaluator;
import com.tradehub.marketplace.security.UserDetailsImpl;
import com.tradehub.marketplace.service.ShippingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ShippingControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ShippingService shippingService;

    @MockBean(name = "resourceAccessEvaluator")
    private ResourceAccessEvaluator resourceAccessEvaluator;

    @Test
    @WithMockUser(username = "company_user", roles = { "SHIPPING_COMPANY" })
    public void getShipmentsByCompany_WhenAuthorized_ShouldReturn200() throws Exception {
        // Arrange
        Long companyId = 100L;
        when(resourceAccessEvaluator.canAccessCompanyData(any(), eq(companyId))).thenReturn(true);

        // Act & Assert
        mockMvc.perform(get("/shipping/shipments/company/" + companyId))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "attacker", roles = { "SHIPPING_COMPANY" })
    public void getShipmentsByCompany_WhenUnauthorized_ShouldReturn403() throws Exception {
        // Arrange
        Long targetCompanyId = 999L; // Target company ID that the attacker does not own
        when(resourceAccessEvaluator.canAccessCompanyData(any(), eq(targetCompanyId))).thenReturn(false);

        // Act & Assert
        mockMvc.perform(get("/shipping/shipments/company/" + targetCompanyId))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = { "ADMIN" })
    public void getShipmentsByCompany_WhenAdmin_ShouldReturn200() throws Exception {
        // Arrange - Admin usually bypasses or evaluator returns true for admin
        Long companyId = 100L;
        when(resourceAccessEvaluator.canAccessCompanyData(any(), eq(companyId))).thenReturn(true);

        // Act & Assert
        mockMvc.perform(get("/shipping/shipments/company/" + companyId))
                .andExpect(status().isOk());
    }
}
