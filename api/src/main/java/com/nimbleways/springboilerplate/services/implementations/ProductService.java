package com.nimbleways.springboilerplate.services.implementations;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository; // <-- tu le vois ici
    private final NotificationService notificationService;

    public void processProduct(Product product) {
        if (product == null || product.getType() == null) {
            throw new IllegalArgumentException("Product or product type is null");
        }

        switch (product.getType()) {
            case NORMAL -> handleNormal(product);
            case SEASONAL -> handleSeasonal(product);
            case EXPIRABLE -> handleExpirable(product);
            default -> throw new IllegalStateException("Unexpected product type: " + product.getType());
        }

        
        productRepository.save(product);
    }

    private void handleNormal(Product product) {
        if (isAvailable(product)) {
            product.decreaseStock();
        } else {
            notifyDelay(product);
        }
    }

    private void handleSeasonal(Product product) {
        LocalDate now = LocalDate.now();
        if (isInSeason(product, now) && isAvailable(product)) {
            product.decreaseStock();
        } else {
            notificationService.sendOutOfStockNotification(product.getName());
            product.setOutOfStock();
        }
    }

    private void handleExpirable(Product product) {
        if (isAvailable(product) && !isExpired(product)) {
            product.decreaseStock();
        } else {
            notificationService.sendExpirationNotification(product.getName(), product.getExpiryDate());
            product.setOutOfStock();
        }
    }

    private void notifyDelay(Product product) {
        notificationService.sendDelayNotification(product.getLeadTime(), product.getName());
    }

  
    private boolean isAvailable(Product product) {
        return product.getAvailable() != null && product.getAvailable() > 0;
    }

    private boolean isExpired(Product product) {
        return product.getExpiryDate() != null && product.getExpiryDate().isBefore(LocalDate.now());
    }

    private boolean isInSeason(Product product, LocalDate now) {
        return product.getSeasonStartDate() != null &&
               product.getSeasonEndDate() != null &&
               now.isAfter(product.getSeasonStartDate()) &&
               now.isBefore(product.getSeasonEndDate());
    }
}