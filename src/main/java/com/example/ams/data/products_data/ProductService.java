package com.example.ams.data.products_data;

import com.example.ams.data.daily_price.DailyPriceHistoryRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductItemService productItemService;

    @Autowired
    private DailyPriceHistoryRepository dailyPriceHistoryRepository;


    public List<ProductDTO> getAllProducts() throws Exception {
        List<Product> products = productRepository.findAll();
        if (!products.isEmpty()) {
            List<ProductDTO> productDTOList = new ArrayList<>();

            for (Product product : products) {
                ProductDTO newProductDTO = new ProductDTO();
                newProductDTO = newProductDTO.convertToDTO(product);
                productDTOList.add(newProductDTO);
            }
            return productDTOList;
        } else {
            throw new IllegalArgumentException("No products found");
        }
    }


    public ProductDTO getProductById(Long productId) throws Exception {
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null) {
            ProductDTO productDTO = new ProductDTO();
            productDTO = productDTO.convertToDTO(product);
            return productDTO;
        } else {
            throw new IllegalArgumentException("Product not found for id: " + productId);
        }
    }

    public ProductDTO createProduct(ProductDTO productDTO) {
        try {
            if (productRepository.existsByBrandAndMaterialAndTypeAndDescriptionAndCategoryAndModel(productDTO.getBrand(),productDTO.getMaterial(),productDTO.getType(),productDTO.getDescription(),productDTO.getCategory(),productDTO.getModel())) {
                throw new IllegalArgumentException("Product with specifications already exists");
            }
            Product newProduct = productDTO.convertToEntity(productDTO);
            newProduct = productRepository.save(newProduct);

            // Handle associated ProductItems
            if (productDTO.getItems() != null) {
                for (ProductItemDTO itemDTO : productDTO.getItems()) {
                    itemDTO.setProductId(newProduct.getId());
                    ProductItemDTO createdItem = productItemService.createProductItem(itemDTO);
                    newProduct.addItem(createdItem.convertToEntity(createdItem));
                }
            }
            productDTO = productDTO.convertToDTO(newProduct);
            return productDTO;
        }
        catch (IllegalArgumentException e){
            throw new IllegalArgumentException("Product with specifications already exists");
        }
        catch (Exception e) {
            throw new RuntimeException("Failed to create product: " + e.getMessage());
        }
    }

    public ProductDTO updateProduct(Long productId, ProductDTO productDTO) throws Exception {
        try {
            if (productRepository.existsByDescriptionAndIdNot(productDTO.getDescription(), productId)) {
                throw new IllegalArgumentException("Product with description already exists");
            }
            return productRepository.findById(productId).map(existingProduct -> {
                existingProduct.setDescription(productDTO.getDescription());
//                existingProduct.setDailyPrice(productDTO.getDailyPrice());
                existingProduct.setMaterial(productDTO.getMaterial());
                existingProduct.setImageURL(productDTO.getImageURL());
                existingProduct.setItemsAvailableInStock(productDTO.getItemsAvailableInStock());

                // Handle associated ProductItems
                if (productDTO.getItems() != null && !productDTO.getItems().isEmpty()) {
                    existingProduct.getItems().clear();
                    for (ProductItemDTO itemDTO : productDTO.getItems()) {
                        ProductItemDTO updatedItem = productItemService.updateProductItem(itemDTO.getItemId(), itemDTO);
                        existingProduct.addItem(updatedItem.convertToEntity(updatedItem));
                    }
                }

                return productDTO.convertToDTO(productRepository.save(existingProduct));
            }).orElse(null);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update product: " + e.getMessage());
        }
    }

    public void deleteProduct(Long productId) {
        try {

            // Implement logic to delete a product by ID
            productRepository.findById(productId).ifPresent(product -> {
                // Delete associated ProductItems
                for (ProductItem item : product.getItems()) {
                    productItemService.deleteProductItem(item.getId());
                }

                // Delete the product itself
                productRepository.deleteById(productId);
            });
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete product: " + e.getMessage());
        }
    }

    public List<ProductDTO> getProductByDescription(String productDescription) {
        List<Product> products = productRepository.findAllByDescription(productDescription);

        if (products != null && !products.isEmpty()) {
            List<ProductDTO> productDTOList = new ArrayList<>();

            for (Product product : products) {
                ProductDTO productDTO = new ProductDTO();
                productDTO = productDTO.convertToDTO(product);
                productDTOList.add(productDTO);
            }

            return productDTOList;
        } else {
            throw new IllegalArgumentException("Product not found for: " + productDescription);
        }
    }


    public List<ProductDTO> getProductByMaterial(String productMaterial) {
        List<Product> products = productRepository.findAllByMaterial(productMaterial);

        if (products != null && !products.isEmpty()) {
            List<ProductDTO> productDTOList = new ArrayList<>();

            for (Product product : products) {
                ProductDTO productDTO = new ProductDTO();
                productDTO = productDTO.convertToDTO(product);
                productDTOList.add(productDTO);
            }

            return productDTOList;
        } else {
            throw new IllegalArgumentException("Product not found for: " + productMaterial);
        }
    }



//    @Transactional
//    public void updateDailyPrice(ProductDTO productDTO, double newPrice) {
//        try {
//            Product product = productRepository.findById(productDTO.getId()).orElse(null);
//            if (product != null) {
//                if (dailyPriceHistoryRepository != null) {
//                    double exPrice = product.getDailyPrice();
//                    product.setDailyPrice(newPrice);
//                    productRepository.save(product);
//
//                    DailyPriceHistory dailyPriceHistory = new DailyPriceHistory(product.getId(), newPrice, exPrice, ZonedDateTime.now(), productDTO.getCreatedBy());
//                    dailyPriceHistoryRepository.save(dailyPriceHistory);
//                } else {
//                    // Log or throw an exception indicating that dailyPriceHistoryRepository is not properly initialized
//                    throw new IllegalStateException("dailyPriceHistoryRepository is not properly initialized");
//                }
//            } else {
//                // Handle the case where the product is not found
//                throw new IllegalArgumentException("Product not found");
//            }
//        } catch (Exception e) {
//            // Handle the exception
//            throw new IllegalArgumentException("Error updating daily price: " + e.getMessage());
//        }
//    }
public List<ProductDTO> filterProducts(String brand, String model, String category, String type, String description, String material) {
    List<Product> products = productRepository.findAllByOptionalCriteria(brand, model, category, type, description, material);

    if (!products.isEmpty()) {
        List<ProductDTO> productDTOList = new ArrayList<>();

        for (Product product : products) {
            ProductDTO newProductDTO = new ProductDTO();
            newProductDTO = newProductDTO.convertToDTO(product);
            productDTOList.add(newProductDTO);
        }
        return productDTOList;
    } else {
        throw new IllegalArgumentException("No products found");
    }
}
}