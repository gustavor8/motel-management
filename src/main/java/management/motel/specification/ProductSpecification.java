package management.motel.specification;

import management.motel.dto.request.filter.ProductFilterRequest;
import management.motel.entity.BaseEntity;
import management.motel.entity.Product;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class ProductSpecification {

    public static Specification<Product> hasName(String name) {
        return (root, query, cb) -> {
            if (name == null || name.isBlank()) {
                return cb.conjunction();
            }
            return cb.like(cb.lower(root.get(Product.Fields.name)), "%" + name.toLowerCase() + "%");
        };
    }

    public static Specification<Product> hasDescription(String description) {
        return (root, query, cb) -> {
            if (description == null || description.isBlank()) {
                return cb.conjunction();
            }
            return cb.like(cb.lower(root.get(Product.Fields.description)), "%" + description.toLowerCase() + "%");
        };
    }

    public static Specification<Product> priceGreaterThanOrEqual(BigDecimal minPrice) {
        return (root, query, cb) -> {
            if (minPrice == null) {
                return cb.conjunction();
            }
            return cb.greaterThanOrEqualTo(root.get(Product.Fields.price), minPrice);
        };
    }

    public static Specification<Product> priceLessThanOrEqual(BigDecimal maxPrice) {
        return (root, query, cb) -> {
            if (maxPrice == null) {
                return cb.conjunction();
            }
            return cb.lessThanOrEqualTo(root.get(Product.Fields.price), maxPrice);
        };
    }

    public static Specification<Product> isLowStock(Boolean lowStockOnly) {
        return (root, query, cb) -> {
            if (lowStockOnly == null || !lowStockOnly) {
                return cb.conjunction();
            }
            return cb.lessThanOrEqualTo(root.get(Product.Fields.stockQuantity), root.get(Product.Fields.minimumStock));
        };
    }

    public static Specification<Product> isActive(Boolean active) {
        return (root, query, cb) -> {
            if (active == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(BaseEntity.Fields.active), active);
        };
    }

    public static Specification<Product> withFilter(ProductFilterRequest filter) {
        Specification<Product> spec = (root, query, cb) -> cb.conjunction();
        if (filter == null) {
            return spec;
        }
        return spec
                .and(hasName(filter.getName()))
                .and(hasDescription(filter.getDescription()))
                .and(priceGreaterThanOrEqual(filter.getMinPrice()))
                .and(priceLessThanOrEqual(filter.getMaxPrice()))
                .and(isLowStock(filter.getLowStockOnly()))
                .and(isActive(filter.getActive()));
    }
}
