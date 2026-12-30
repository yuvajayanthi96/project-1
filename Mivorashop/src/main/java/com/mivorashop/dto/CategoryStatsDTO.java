package com.mivorashop.dto;

import java.math.BigDecimal;

/**
 * Projection DTO populated directly by HQL constructor expressions:
 *   SELECT new com.mivorashop.dto.CategoryStatsDTO(...)
 */
public class CategoryStatsDTO {

    private final String categoryName;
    private final long productCount;
    private final long totalStock;
    private final double averagePrice;
    private final BigDecimal minPrice;
    private final BigDecimal maxPrice;

    public CategoryStatsDTO(String categoryName,
                            long productCount,
                            long totalStock,
                            double averagePrice,
                            BigDecimal minPrice,
                            BigDecimal maxPrice) {
        this.categoryName = categoryName;
        this.productCount = productCount;
        this.totalStock = totalStock;
        this.averagePrice = averagePrice;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public long getProductCount() {
        return productCount;
    }

    public long getTotalStock() {
        return totalStock;
    }

    public double getAveragePrice() {
        return averagePrice;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    @Override
    public String toString() {
        return String.format(
                "CategoryStatsDTO{category='%s', products=%d, totalStock=%d, avgPrice=%.2f, min=%s, max=%s}",
                categoryName, productCount, totalStock, averagePrice, minPrice, maxPrice
        );
    }
}
