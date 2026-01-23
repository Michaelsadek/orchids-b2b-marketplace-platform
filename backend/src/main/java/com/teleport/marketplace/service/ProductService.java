package com.teleport.marketplace.service;

import com.teleport.marketplace.dto.PageResponse;
import com.teleport.marketplace.dto.ProductDTO;
import com.teleport.marketplace.entity.Product;
import com.teleport.marketplace.entity.ProductCategory;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.exception.ResourceNotFoundException;
import com.teleport.marketplace.exception.UnauthorizedException;
import com.teleport.marketplace.repository.ProductCategoryRepository;
import com.teleport.marketplace.repository.ProductRepository;
import com.teleport.marketplace.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@SuppressWarnings("null")
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductCategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public ProductService(ProductRepository productRepository,
            ProductCategoryRepository categoryRepository,
            UserRepository userRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    public PageResponse<ProductDTO> getAllProducts(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> products = productRepository.findByIsActiveTrue(pageable);
        return mapToPageResponse(products);
    }

    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        product.setViewCount(product.getViewCount() + 1);
        productRepository.save(product);

        return mapToDTO(product);
    }

    public PageResponse<ProductDTO> getProductsByCompany(Long companyId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productRepository.findByCompanyId(companyId, pageable);
        return mapToPageResponse(products);
    }

    public PageResponse<ProductDTO> getProductsByCategory(Long categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productRepository.findByCategoryId(categoryId, pageable);
        return mapToPageResponse(products);
    }

    public PageResponse<ProductDTO> searchProducts(ProductDTO.SearchRequest request) {
        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        String sortBy = request.getSortBy() != null ? request.getSortBy() : "createdAt";
        String sortDir = request.getSortDir() != null ? request.getSortDir() : "desc";

        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> products;
        if (request.getQuery() != null && !request.getQuery().isEmpty()) {
            products = productRepository.searchByQuery(request.getQuery(), pageable);
        } else {
            products = productRepository.searchProducts(
                    request.getCategoryId(),
                    request.getCountry(),
                    request.getMinPrice(),
                    request.getMaxPrice(),
                    pageable);
        }

        return mapToPageResponse(products);
    }

    public List<ProductDTO> getFeaturedProducts() {
        return productRepository.findByIsPromotedTrueAndIsActiveTrue().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductDTO createProduct(Long userId, ProductDTO.CreateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (user.getCompany() == null) {
            throw new UnauthorizedException("You must have a company to create products");
        }

        ProductCategory category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
        }

        Product product = Product.builder()
                .company(user.getCompany())
                .title(request.getTitle())
                .description(request.getDescription())
                .category(category)
                .images(request.getImages())
                .videos(request.getVideos())
                .priceMin(request.getPriceMin())
                .priceMax(request.getPriceMax())
                .currency(request.getCurrency() != null ? request.getCurrency() : "USD")
                .moq(request.getMoq())
                .originCountry(request.getOriginCountry())
                .hsCode(request.getHsCode())
                .specifications(request.getSpecifications())
                .isActive(true)
                .isPromoted(false)
                .viewCount(0)
                .build();

        product = productRepository.save(product);
        return mapToDTO(product);
    }

    @Transactional
    public ProductDTO updateProduct(Long id, Long userId, ProductDTO.UpdateRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (user.getCompany() == null || !user.getCompany().getId().equals(product.getCompany().getId())) {
            throw new UnauthorizedException("You are not authorized to update this product");
        }

        if (request.getTitle() != null)
            product.setTitle(request.getTitle());
        if (request.getDescription() != null)
            product.setDescription(request.getDescription());
        if (request.getCategoryId() != null) {
            ProductCategory category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
            product.setCategory(category);
        }
        if (request.getImages() != null)
            product.setImages(request.getImages());
        if (request.getVideos() != null)
            product.setVideos(request.getVideos());
        if (request.getPriceMin() != null)
            product.setPriceMin(request.getPriceMin());
        if (request.getPriceMax() != null)
            product.setPriceMax(request.getPriceMax());
        if (request.getCurrency() != null)
            product.setCurrency(request.getCurrency());
        if (request.getMoq() != null)
            product.setMoq(request.getMoq());
        if (request.getOriginCountry() != null)
            product.setOriginCountry(request.getOriginCountry());
        if (request.getHsCode() != null)
            product.setHsCode(request.getHsCode());
        if (request.getSpecifications() != null)
            product.setSpecifications(request.getSpecifications());
        if (request.getIsActive() != null)
            product.setActive(request.getIsActive());

        product = productRepository.save(product);
        return mapToDTO(product);
    }

    @Transactional
    public void deleteProduct(Long id, Long userId) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (user.getCompany() == null || !user.getCompany().getId().equals(product.getCompany().getId())) {
            throw new UnauthorizedException("You are not authorized to delete this product");
        }

        productRepository.delete(product);
    }

    private ProductDTO mapToDTO(Product product) {
        return ProductDTO.builder()
                .id(product.getId())
                .companyId(product.getCompany().getId())
                .companyName(product.getCompany().getLegalName())
                .title(product.getTitle())
                .description(product.getDescription())
                .categoryId(product.getCategory() != null ? product.getCategory().getId() : null)
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .images(product.getImages())
                .videos(product.getVideos())
                .priceMin(product.getPriceMin())
                .priceMax(product.getPriceMax())
                .currency(product.getCurrency())
                .moq(product.getMoq())
                .originCountry(product.getOriginCountry())
                .hsCode(product.getHsCode())
                .specifications(product.getSpecifications())
                .isPromoted(product.isPromoted())
                .promotedUntil(product.getPromotedUntil())
                .isActive(product.isActive())
                .viewCount(product.getViewCount())
                .createdAt(product.getCreatedAt())
                .build();
    }

    private PageResponse<ProductDTO> mapToPageResponse(Page<Product> page) {
        List<ProductDTO> content = page.getContent().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        return PageResponse.<ProductDTO>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }
}
