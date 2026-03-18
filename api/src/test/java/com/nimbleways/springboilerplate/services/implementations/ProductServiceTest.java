package com.nimbleways.springboilerplate.services.implementations;

package com.nimbleways.springboilerplate.services;

import static org.mockito.Mockito.*;
import java.time.LocalDate;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.services.implementations.ProductService;

import org.mockito.*;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private ProductService productService;

    private Product normalProduct;
    private Product seasonalProduct;
    private Product seasonalOutOfSeasonProduct;
    private Product expirableProduct;
    private Product expiredProduct;

    @BeforeMethod
    public void setup() {
        MockitoAnnotations.openMocks(this);

        
        normalProduct = Product.builder()
                .name("NormalProduct")
                .type(ProductType.NORMAL)
                .leadTime(3)
                .available(5)
                .build();

      
        seasonalProduct = Product.builder()
                .name("SeasonalProduct")
                .type(ProductType.SEASONAL)
                .available(2)
                .seasonStartDate(LocalDate.now().minusDays(1))
                .seasonEndDate(LocalDate.now().plusDays(1))
                .build();

       
        seasonalOutOfSeasonProduct = Product.builder()
                .name("SeasonalOutOfSeason")
                .type(ProductType.SEASONAL)
                .available(2)
                .seasonStartDate(LocalDate.now().plusDays(1))
                .seasonEndDate(LocalDate.now().plusDays(2))
                .build();

       
        expirableProduct = Product.builder()
                .name("ExpirableProduct")
                .type(ProductType.EXPIRABLE)
                .available(1)
                .expiryDate(LocalDate.now().plusDays(1))
                .build();

        
        expiredProduct = Product.builder()
                .name("ExpiredProduct")
                .type(ProductType.EXPIRABLE)
                .available(1)
                .expiryDate(LocalDate.now().minusDays(1))
                .build();
    }

   
    @Test
    public void testProcessNormalProductAvailable() {
        productService.processProduct(normalProduct);
        assert normalProduct.getAvailable() == 4;
        verify(productRepository).save(normalProduct);
        verifyNoInteractions(notificationService);
    }

    @Test
    public void testProcessNormalProductOutOfStock() {
        Product outOfStock = Product.builder()
                .name("NormalOutOfStock")
                .type(ProductType.NORMAL)
                .leadTime(3)
                .available(0)
                .build();

        productService.processProduct(outOfStock);
        verify(notificationService).sendDelayNotification(3, "NormalOutOfStock");
        verify(productRepository).save(outOfStock);
    }


    @Test
    public void testProcessSeasonalProductInSeason() {
        productService.processProduct(seasonalProduct);
        assert seasonalProduct.getAvailable() == 1;
        verify(productRepository).save(seasonalProduct);
        verifyNoInteractions(notificationService);
    }

    @Test
    public void testProcessSeasonalProductOutOfSeason() {
        productService.processProduct(seasonalOutOfSeasonProduct);
        assert seasonalOutOfSeasonProduct.getAvailable() == 0;
        verify(notificationService).sendOutOfStockNotification("SeasonalOutOfSeason");
        verify(productRepository).save(seasonalOutOfSeasonProduct);
    }

   
    @Test
    public void testProcessExpirableProductAvailable() {
        productService.processProduct(expirableProduct);
        assert expirableProduct.getAvailable() == 0;
        verify(productRepository).save(expirableProduct);
        verifyNoInteractions(notificationService);
    }

    @Test
    public void testProcessExpirableProductExpired() {
        productService.processProduct(expiredProduct);
        assert expiredProduct.getAvailable() == 0;
        verify(notificationService).sendExpirationNotification("ExpiredProduct", expiredProduct.getExpiryDate());
        verify(productRepository).save(expiredProduct);
    }
}