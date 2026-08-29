package management.motel.service.product;

import lombok.RequiredArgsConstructor;
import management.motel.dto.request.ProductRequest;
import management.motel.dto.request.filter.ProductFilterRequest;
import management.motel.dto.response.ProductResponse;
import management.motel.entity.Product;
import management.motel.mapper.ProductMapper;
import management.motel.repository.ProductRepository;
import management.motel.specification.ProductSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final ValidateProductService validateProductService;

    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(ProductFilterRequest filter, Pageable pageable) {
        Specification<Product> spec = ProductSpecification.withFilter(filter);
        return productRepository.findAll(spec, pageable).map(productMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        Product product = validateProductService.getActiveById(id);
        return productMapper.toResponse(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findLowStockProducts() {
        return productMapper.toResponseList(productRepository.findLowStockProducts());
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        validateProductService.validateNameUnique(request.getName());

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .minimumStock(request.getMinimumStock())
                .active(true)
                .build();

        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = validateProductService.getActiveById(id);
        validateProductService.validateNameUniqueForUpdate(product.getName(), request.getName());

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setMinimumStock(request.getMinimumStock());

        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        Product product = validateProductService.getActiveById(id);
        product.setDeletedAt(LocalDateTime.now());
        productRepository.save(product);
    }
}
