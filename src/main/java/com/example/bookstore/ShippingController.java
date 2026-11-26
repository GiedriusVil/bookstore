package com.example.bookstore;

import com.example.bookstore.Entities.ShippingOption;
import com.example.bookstore.Repositories.ShippingOptionRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/shipping-options")
public class ShippingController {

    private final ShippingOptionRepository shippingOptions;

    public ShippingController(ShippingOptionRepository shippingOptions) {
        this.shippingOptions = shippingOptions;
    }

    @GetMapping
    public List<ShippingOption> list() {
        return shippingOptions.findAll();
    }
}
