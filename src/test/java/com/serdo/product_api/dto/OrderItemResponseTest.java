package com.serdo.product_api.dto;

import com.serdo.product_api.model.OrderItem;
import com.serdo.product_api.model.Product;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrderItemResponseTest {

    @Test
    void from_satirToplaminiHesaplar() {
        // Arrange (hazırla)
        Product product = new Product();
        product.setName("Mouse");

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(3);
        item.setUnitPrice(500);

        // Act (çalıştır)
        OrderItemResponse response = OrderItemResponse.from(item);

        // Assert (kontrol et)
        assertThat(response.lineTotal()).isEqualTo(1500);
        assertThat(response.productName()).isEqualTo("Mouse");
    }
}
