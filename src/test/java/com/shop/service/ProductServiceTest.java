package com.shop.service;

import com.shop.dto.request.ProductRequest;
import com.shop.dto.response.ProductResponse;
import com.shop.entity.Product;
import com.shop.exception.ResourceNotFoundException;
import com.shop.repository.ProductRepository;
import com.shop.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @InjectMocks private ProductServiceImpl productService;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        sampleProduct = Product.builder()
                .id(1L).name("Test Product").description("Desc")
                .price(new BigDecimal("99.99")).stockQuantity(50)
                .category("Electronics").active(true).build();
    }

    @Test
    void getAllProducts_returnsMappedPage() {
        Pageable pageable = PageRequest.of(0, 12);
        Page<Product> page = new PageImpl<>(List.of(sampleProduct), pageable, 1);
        when(productRepository.findByActiveTrue(pageable)).thenReturn(page);

        Page<ProductResponse> result = productService.getAllProducts(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Test Product");
        assertThat(result.getContent().get(0).getPrice()).isEqualByComparingTo("99.99");
    }

    @Test
    void getProductById_found_returnsResponse() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        ProductResponse result = productService.getProductById(1L);
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getCategory()).isEqualTo("Electronics");
    }

    @Test
    void getProductById_notFound_throwsException() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService.getProductById(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createProduct_savesAndReturns() {
        ProductRequest req = new ProductRequest();
        req.setName("New Product"); req.setPrice(new BigDecimal("49.99"));
        req.setStockQuantity(100); req.setCategory("Accessories");

        when(productRepository.save(any(Product.class))).thenReturn(
                Product.builder().id(2L).name("New Product").price(new BigDecimal("49.99"))
                        .stockQuantity(100).category("Accessories").active(true).build());

        ProductResponse result = productService.createProduct(req);
        assertThat(result.getId()).isEqualTo(2L);
        assertThat(result.getName()).isEqualTo("New Product");
        verify(productRepository, times(1)).save(any());
    }

    @Test
    void deleteProduct_setsActiveToFalse() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any())).thenReturn(sampleProduct);

        productService.deleteProduct(1L);

        assertThat(sampleProduct.getActive()).isFalse();
        verify(productRepository).save(sampleProduct);
    }

    @Test
    void updateProduct_updatesFields() {
        ProductRequest req = new ProductRequest();
        req.setName("Updated"); req.setPrice(new BigDecimal("199.99"));
        req.setStockQuantity(10); req.setCategory("Electronics");

        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any())).thenReturn(sampleProduct);

        productService.updateProduct(1L, req);

        assertThat(sampleProduct.getName()).isEqualTo("Updated");
        assertThat(sampleProduct.getPrice()).isEqualByComparingTo("199.99");
    }
}
