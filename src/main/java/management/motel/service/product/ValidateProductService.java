package management.motel.service.product;

import lombok.RequiredArgsConstructor;
import management.motel.entity.Product;
import management.motel.exception.BusinessException;
import management.motel.exception.ResourceNotFoundException;
import management.motel.repository.ProductRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ValidateProductService {

    private final ProductRepository productRepository;

    public Product getActiveById(Long id) {
        return productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
    }

    public void validateNameUnique(String name) {
        if (productRepository.existsByNameIgnoreCaseAndActiveTrue(name)) {
            throw new BusinessException("Product with name '" + name + "' already exists");
        }
    }

    public void validateNameUniqueForUpdate(String currentName, String newName) {
        if (!currentName.equalsIgnoreCase(newName) && productRepository.existsByNameIgnoreCaseAndActiveTrue(newName)) {
            throw new BusinessException("Product with name '" + newName + "' already exists");
        }
    }

    public void validateStock(Product product, Integer requestedQuantity) {
        if (product.getStockQuantity() < requestedQuantity) {
            throw new BusinessException("Insufficient stock for product '" + product.getName() + "'. Available: "
                    + product.getStockQuantity() + ", requested: " + requestedQuantity);
        }
    }
}
