package com.serdo.product_api.controller;

import com.serdo.product_api.config.SecurityConfig;
import com.serdo.product_api.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import(SecurityConfig.class)
class ProductControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @MockitoBean
    ProductService productService;

    @Test
    @WithMockUser(username = "ali", roles = "USER")
    void delete_userIse_403Doner() throws Exception {
        mockMvc.perform(delete("/products/3"))
                .andExpect(status().isForbidden());

        verify(productService, never()).delete(any());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void delete_adminIse_204Doner() throws Exception {
        mockMvc.perform(delete("/products/3"))
                .andExpect(status().isNoContent());

        verify(productService).delete(3L);
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void createAll_gecersizUrun_400Doner() throws Exception {
        mockMvc.perform(post("/products/bulk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                [{"name":"","price":-5,"stock":1,"categoryId":1}]
                                """))
                .andExpect(status().isBadRequest());

        verify(productService, never()).createAll(any());
    }
}
