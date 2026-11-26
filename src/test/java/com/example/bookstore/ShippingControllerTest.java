package com.example.bookstore;

import com.example.bookstore.Entities.ShippingOption;
import com.example.bookstore.Repositories.ShippingOptionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = ShippingController.class, properties = "app.jwt.secret=test-secret-test-secret-test-secret-123")
@Import(SecurityConfig.class)
class ShippingControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ShippingOptionRepository shippingOptions;

    @Test
    void listShippingOptions() throws Exception {
        ShippingOption option = new ShippingOption();
        option.id = 1L;
        option.name = "Standard";
        option.price = new BigDecimal("4.99");
        when(shippingOptions.findAll()).thenReturn(List.of(option));

        mvc.perform(get("/api/shipping-options"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Standard"))
                .andExpect(jsonPath("$[0].price").value(4.99));
    }
}
