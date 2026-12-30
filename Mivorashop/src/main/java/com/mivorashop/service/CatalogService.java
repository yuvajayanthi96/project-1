package com.mivorashop.service;

import com.mivorashop.dao.CategoryDAO;
import com.mivorashop.dao.ProductDAO;
import com.mivorashop.dao.TagDAO;
import com.mivorashop.entity.Category;
import com.mivorashop.entity.Product;
import com.mivorashop.entity.Tag;
import com.mivorashop.entity.User;
import java.math.BigDecimal;
import java.util.List;

public class CatalogService {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final TagDAO tagDAO = new TagDAO();
    private final ProductDAO productDAO = new ProductDAO();

    public Category createCategory(String name, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name is required");
        }
        Category existing = categoryDAO.findByName(name);
        if (existing != null) {
            return existing;
        }
        return categoryDAO.save(new Category(name.trim(), description));
    }

    public Tag createTag(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Tag name is required");
        }
        Tag existing = tagDAO.findByName(name);
        if (existing != null) {
            return existing;
        }
        return tagDAO.save(new Tag(name.trim()));
    }

    public Product createProduct(String sku, String name, String description,
                                 BigDecimal price, int stock, Category category,
                                 User seller, List<Long> tagIds) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU is required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name is required");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price must be zero or positive");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Stock must be zero or positive");
        }
        if (category == null || category.getId() == null) {
            throw new IllegalArgumentException("A persisted Category is required");
        }
        if (seller == null || seller.getId() == null) {
            throw new IllegalArgumentException("A persisted Seller is required");
        }
        if (new com.mivorashop.dao.ProductDAO().findBySku(sku) != null) {
            throw new IllegalStateException("Duplicate SKU: " + sku);
        }
        Product product = new Product(sku.trim(), name.trim(), description, price, stock, category, seller);
        return productDAO.save(product, tagIds);
    }

    public Product updatePriceAndStock(Long productId, BigDecimal price, int stock) {
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price must be non-negative");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Stock must be non-negative");
        }
        return productDAO.updatePriceAndStock(productId, price, stock);
    }

    public boolean deleteProduct(Long productId) {
        return productDAO.deleteById(productId);
    }

    public Product updateProduct(Long productId, String name, String description, BigDecimal price,
                                 int stock, Category category, User seller, boolean active,
                                 List<Long> tagIds) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Product name is required");
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Price must be non-negative");
        if (stock < 0) throw new IllegalArgumentException("Stock must be non-negative");
        return productDAO.updateProduct(productId, name.trim(), description, price, stock,
                category, seller, active, tagIds);
    }

    public Product addProductTags(Long productId, List<Long> tagIds) {
        return productDAO.addTags(productId, tagIds);
    }

    public Product getProductWithAssociations(Long productId) {
        return productDAO.findByIdWithAssociations(productId);
    }

    public List<Product> listProductsPage(int pageNumber, int pageSize) {
        return productDAO.findPaginated(pageNumber, pageSize);
    }

    public List<Product> findByCategory(String categoryName) {
        return productDAO.findByCategoryNamedQuery(categoryName);
    }

    public List<Product> findLowStock(int threshold) {
        return productDAO.findLowStockNamedQuery(threshold);
    }

    public List<Product> findInPriceRange(BigDecimal min, BigDecimal max) {
        return productDAO.findInPriceRangeNamedQuery(min, max);
    }

    public int restockLowInventory(int threshold, int bonusUnits) {
        if (bonusUnits <= 0) {
            throw new IllegalArgumentException("Bonus units must be positive");
        }
        return productDAO.bulkUpdateStockForLowInventory(threshold, bonusUnits);
    }

    public int purgeInactiveProducts() {
        return productDAO.bulkDeleteInactiveProducts();
    }
}
