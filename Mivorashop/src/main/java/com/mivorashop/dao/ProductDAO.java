package com.mivorashop.dao;

import com.mivorashop.entity.Category;
import com.mivorashop.entity.Product;
import com.mivorashop.entity.Tag;
import com.mivorashop.entity.User;
import com.mivorashop.util.HibernateUtil;
import java.math.BigDecimal;
import java.util.List;
import org.hibernate.Hibernate;

public class ProductDAO {

    public Product save(Product product, List<Long> tagIds) {
        return HibernateUtil.executeInTransaction(session -> {
            if (product.getCategory() != null && product.getCategory().getId() != null) {
                product.setCategory(session.get(Category.class, product.getCategory().getId()));
            }
            if (product.getSeller() != null && product.getSeller().getId() != null) {
                product.setSeller(session.get(User.class, product.getSeller().getId()));
            }
            if (tagIds != null) {
                for (Long tagId : tagIds) {
                    Tag tag = session.get(Tag.class, tagId);
                    if (tag != null) {
                        product.addTag(tag);
                    }
                }
            }
            session.persist(product);
            return product;
        });
    }

    public Product findById(Long id) {
        return HibernateUtil.executeReadOnly(session -> session.get(Product.class, id));
    }

    public Product findByIdWithAssociations(Long id) {
        return HibernateUtil.executeReadOnly(session -> {
            Product product = session.get(Product.class, id);
            if (product != null) {
                Hibernate.initialize(product.getCategory());
                Hibernate.initialize(product.getSeller());
                Hibernate.initialize(product.getTags());
            }
            return product;
        });
    }

    public Product findBySku(String sku) {
        return HibernateUtil.executeReadOnly(session ->
                session.createSelectionQuery("SELECT p FROM Product p WHERE p.sku = :sku", Product.class)
                        .setParameter("sku", sku)
                        .uniqueResult()
        );
    }

    public List<Product> findAll() {
        return HibernateUtil.executeReadOnly(session -> {
            List<Product> products = session.createSelectionQuery(
                    "SELECT p FROM Product p ORDER BY p.id ASC", Product.class).list();
            for (Product product : products) {
                Hibernate.initialize(product.getCategory());
                Hibernate.initialize(product.getSeller());
                Hibernate.initialize(product.getTags());
            }
            return products;
        });
    }

    public List<Product> findPaginated(int pageNumber, int pageSize) {
        int offset = Math.max(0, (pageNumber - 1) * pageSize);
        return HibernateUtil.executeReadOnly(session -> {
            List<Product> products = session.createSelectionQuery(
                            "SELECT p FROM Product p ORDER BY p.price DESC", Product.class)
                    .setFirstResult(offset)
                    .setMaxResults(pageSize)
                    .list();
            for (Product product : products) {
                Hibernate.initialize(product.getCategory());
                Hibernate.initialize(product.getSeller());
                Hibernate.initialize(product.getTags());
            }
            return products;
        });
    }

    public List<Product> findByCategoryNamedQuery(String categoryName) {
        return HibernateUtil.executeReadOnly(session -> {
            List<Product> products = session.createNamedQuery("Product.findByCategoryName", Product.class)
                    .setParameter("categoryName", categoryName)
                    .list();
            products.forEach(product -> {
                Hibernate.initialize(product.getCategory());
                Hibernate.initialize(product.getSeller());
                Hibernate.initialize(product.getTags());
            });
            return products;
        });
    }

    public List<Product> findLowStockNamedQuery(int threshold) {
        return HibernateUtil.executeReadOnly(session ->
                session.createNamedQuery("Product.findLowStock", Product.class)
                        .setParameter("threshold", threshold)
                        .list()
        );
    }

    public List<Product> findInPriceRangeNamedQuery(BigDecimal minPrice, BigDecimal maxPrice) {
        return HibernateUtil.executeReadOnly(session -> {
            List<Product> products = session.createNamedQuery("Product.findInPriceRange", Product.class)
                    .setParameter("minPrice", minPrice)
                    .setParameter("maxPrice", maxPrice)
                    .list();
            products.forEach(product -> {
                Hibernate.initialize(product.getCategory());
                Hibernate.initialize(product.getSeller());
                Hibernate.initialize(product.getTags());
            });
            return products;
        });
    }

    public Product updatePriceAndStock(Long id, BigDecimal newPrice, int newStock) {
        return HibernateUtil.executeInTransaction(session -> {
            Product product = session.get(Product.class, id);
            if (product == null) {
                return null;
            }
            product.setPrice(newPrice);
            product.setStock(newStock);
            return product;
        });
    }

    public Product updateProduct(Long id, String name, String description, BigDecimal price,
                                 int stock, Category category, User seller, boolean active,
                                 List<Long> tagIds) {
        return HibernateUtil.executeInTransaction(session -> {
            Product product = session.get(Product.class, id);
            if (product == null) {
                return null;
            }
            product.setProductName(name);
            product.setDescription(description);
            product.setPrice(price);
            product.setStock(stock);
            product.setActive(active);
            if (category != null && category.getId() != null) {
                product.setCategory(session.get(Category.class, category.getId()));
            }
            if (seller != null && seller.getId() != null) {
                product.setSeller(session.get(User.class, seller.getId()));
            }
            if (tagIds != null) {
                product.getTags().clear();
                for (Long tagId : tagIds) {
                    Tag tag = session.get(Tag.class, tagId);
                    if (tag != null) {
                        product.addTag(tag);
                    }
                }
            }
            return product;
        });
    }

    public Product addTags(Long productId, List<Long> tagIds) {
        return HibernateUtil.executeInTransaction(session -> {
            Product product = session.get(Product.class, productId);
            if (product == null) {
                return null;
            }
            for (Long tagId : tagIds) {
                Tag tag = session.get(Tag.class, tagId);
                if (tag != null) {
                    product.addTag(tag);
                }
            }
            return product;
        });
    }

    public int bulkUpdateStockForLowInventory(int threshold, int bonusUnits) {
        return HibernateUtil.executeInTransaction(session ->
                session.createMutationQuery(
                                "UPDATE Product p SET p.stock = p.stock + :bonus WHERE p.stock <= :threshold")
                        .setParameter("bonus", bonusUnits)
                        .setParameter("threshold", threshold)
                        .executeUpdate()
        );
    }

    public int bulkDeleteInactiveProducts() {
        return HibernateUtil.executeInTransaction(session ->
                session.createMutationQuery("DELETE FROM Product p WHERE p.active = false")
                        .executeUpdate()
        );
    }

    public boolean deleteById(Long id) {
        return HibernateUtil.executeInTransaction(session -> {
            Product product = session.get(Product.class, id);
            if (product == null) {
                return false;
            }
            session.remove(product);
            return true;
        });
    }
}
