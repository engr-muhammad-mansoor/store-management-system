package com.example.ams.data.products_data;

import com.example.ams.data.daily_price.DailyPriceHistory;
import com.example.ams.data.daily_price.DailyPriceHistoryRepository;
import com.example.ams.data.daily_price.MaxDiscountHistory;
import com.example.ams.data.daily_price.MaxDiscountHistoryRepository;
import com.example.ams.data.transaction_data.InsufficientStockException;
import com.example.ams.user.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProductItemService {

    @Autowired
    private ProductItemRepository productItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private DailyPriceHistoryRepository dailyPriceHistoryRepository;

    @Autowired
    private MaxDiscountHistoryRepository maxDiscountHistoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserProductItemLinkRepository userProductItemLinkRepository;

    @Autowired
    private UserProductItemReturnHistoryRepository userProductItemReturnHistoryRepository;

    @Transactional(readOnly = true)
    public List<ProductItemDTO> getAllProductItems() {
        List<ProductItem> productItems = productItemRepository.findAll();
        List<ProductItemDTO> productItemDTOList = new ArrayList<>();

        for (ProductItem product : productItems) {
            productItemDTOList.add(new ProductItemDTO().convertToDTO(product));
        }

        return productItemDTOList;
    }

    @Transactional(readOnly = true)
    public ProductItemDTO getProductItemById(Long itemId) {
        ProductItem productItem = productItemRepository.findById(itemId).orElseThrow(() -> new ProductItemNotFoundException("Product item not found for id: " + itemId));

        return new ProductItemDTO().convertToDTO(productItem);
    }

    @Transactional
    public ProductItemDTO createProductItem(ProductItemDTO productItemDTO) {
        try {
            ProductItem newProductItem = productItemDTO.convertToEntity(productItemDTO);
            newProductItem = productItemRepository.save(newProductItem);

            Product product = productRepository.findById(productItemDTO.getProductId()).orElseThrow(() -> new ProductNotFoundException("Product not found for id: " + productItemDTO.getProductId()));
            BigDecimal currentStock = product.getItemsAvailableInStock() != null ? product.getItemsAvailableInStock() : BigDecimal.ZERO;

            product.setItemsAvailableInStock(currentStock.add(BigDecimal.ONE));

            product.addItem(newProductItem);
            productRepository.save(product);

            return productItemDTO.convertToDTO(newProductItem);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create product item: " + e.getMessage());
        }
    }

    @Transactional
    public ProductItemDTO updateProductItem(Long itemId, ProductItemDTO productItemDTO) {
        return productItemRepository.findById(itemId).map(existingItem -> {
            Product product = productRepository.findById(productItemDTO.getProductId()).orElseThrow(() -> new ProductNotFoundException("Product not found for id: " + productItemDTO.getProductId()));

            product.removeItem(existingItem);
            existingItem.setPurity(productItemDTO.getPurity());
            existingItem.setManufacturingDate(productItemDTO.getManufacturingDate());
            existingItem.setExpiryDate(productItemDTO.getExpiryDate());
            existingItem.setDailyPrice(productItemDTO.getDailyPrice());
            existingItem = productItemRepository.save(existingItem);

            product.addItem(existingItem);

            productRepository.save(product);

            return productItemDTO.convertToDTO(existingItem);
        }).orElseThrow(() -> new ProductItemNotFoundException("Product item not found for id: " + itemId));
    }

    @Transactional
    public void deleteProductItem(Long itemId) {
        productItemRepository.findById(itemId).ifPresent(productItem -> {
            Product parentProduct = productRepository.findById(productItem.getProduct().getId()).orElseThrow(() -> new ProductNotFoundException("Product not found for id: " + productItem.getProduct().getId()));

            parentProduct.setItemsAvailableInStock(parentProduct.getItemsAvailableInStock().subtract(BigDecimal.ONE));
            productRepository.save(parentProduct);

            productItemRepository.deleteById(itemId);
        });
    }

    @Transactional
    public void deleteProductItem1(Long itemId) {
        productItemRepository.findById(itemId).ifPresent(productItem -> {
            Product parentProduct = productRepository.findById(productItem.getProduct().getId()).orElseThrow(() -> new ProductNotFoundException("Product not found for id: " + productItem.getProduct().getId()));
            productItemRepository.deleteById(itemId);
        });
    }

    @Transactional(readOnly = true)
    public List<ProductItemDTO> getProductItemByProductIdAndPurity(Long productId, int purity) {
        List<ProductItem> productItemList = productItemRepository.findAllByProductIdAndPurity(productId, purity);
        if (productItemList.isEmpty()) {
            throw new IllegalArgumentException("No product items found for productId: " + productId + " and purity: " + purity);
        }

        List<ProductItemDTO> productItemDTOList = new ArrayList<>();
        for (ProductItem item : productItemList) {
            productItemDTOList.add(new ProductItemDTO().convertToDTO(item));
        }
        return productItemDTOList;
    }

    @Transactional(readOnly = true)
    public List<ProductItemDTO> getProductItemByProductIdAndWeight(Long productId, double weight) {
        List<ProductItem> productItemList = productItemRepository.findAllByProductIdAndWeight(productId, weight);
        if (productItemList.isEmpty()) {
            throw new ProductItemNotFoundException("No product items found for productId: " + productId + " and weight: " + weight);
        }

        List<ProductItemDTO> productItemDTOList = new ArrayList<>();
        for (ProductItem item : productItemList) {
            productItemDTOList.add(new ProductItemDTO().convertToDTO(item));
        }
        return productItemDTOList;
    }

    @jakarta.transaction.Transactional
    public void updateDailyPrice(ProductItemDTO productItemDTO, double newPrice) {
        try {
            List<ProductItem> products = productItemRepository.findAllByPurityAndProductId(productItemDTO.getPurity(), productItemDTO.getProductId());

            if (!products.isEmpty()) {
                for (ProductItem product : products) {
                    double exPrice = product.getDailyPrice();
                    product.setDailyPrice(newPrice);
                    productItemRepository.save(product);

                    if (dailyPriceHistoryRepository != null) {
                        DailyPriceHistory dailyPriceHistory = new DailyPriceHistory(product.getId(), newPrice, exPrice, LocalDateTime.now(), productItemDTO.getCreatedBy());
                        dailyPriceHistoryRepository.save(dailyPriceHistory);
                    } else {
                        // Log or throw an exception indicating that dailyPriceHistoryRepository is not properly initialized
                        throw new IllegalStateException("dailyPriceHistoryRepository is not properly initialized");
                    }
                }
            } else {
                // Log or handle the case where no products are found for the specified purity
                // You might want to throw an exception or log a warning based on your application's requirements.
                throw new IllegalArgumentException("No products found for purity: " + productItemDTO.getPurity());
            }
        } catch (Exception e) {
            // Handle the exception
            throw new IllegalArgumentException("Error updating daily price: " + e.getMessage());
        }
    }


    @jakarta.transaction.Transactional
    public void updateMaxDiscount(ProductItemDTO productItemDTO, int newValue) {
        try {
            List<ProductItem> products = productItemRepository.findAllByPurityAndProductId(productItemDTO.getPurity(), productItemDTO.getProductId());

            if (!products.isEmpty()) {
                for (ProductItem product : products) {
                    int exPrice = product.getMaxDiscount();
                    product.setMaxDiscount(newValue);
                    productItemRepository.save(product);

                    if (dailyPriceHistoryRepository != null) {
                        MaxDiscountHistory maxDiscountHistory = new MaxDiscountHistory(product.getId(), newValue, exPrice, ZonedDateTime.now(), productItemDTO.getCreatedBy());
                        maxDiscountHistoryRepository.save(maxDiscountHistory);
                    } else {
                        // Log or throw an exception indicating that dailyPriceHistoryRepository is not properly initialized
                        throw new IllegalStateException("dailyPriceHistoryRepository is not properly initialized");
                    }
                }
            } else {
                // Log or handle the case where no products are found for the specified purity
                // You might want to throw an exception or log a warning based on your application's requirements.
                throw new IllegalArgumentException("No products found for purity: " + productItemDTO.getPurity());
            }
        } catch (Exception e) {
            // Handle the exception
            throw new IllegalArgumentException("Error updating daily price: " + e.getMessage());
        }
    }

    public void assignProductToSeller(UserProductItemLinkDTO linkDTO) {
        // Retrieve entities from repositories
        Optional<User> userOptional = userRepository.findById(Math.toIntExact(linkDTO.getAssignedBy()));
        Optional<Product> productOptional = productRepository.findById(linkDTO.getProductId());
        Optional<User> sellerOptional = userRepository.findById(Math.toIntExact(linkDTO.getUserId()));
        List<ProductItemDTO> listByPurity = getProductItemByProductIdAndPurity(productOptional.get().getId(), linkDTO.getPurity());

        // Validate product existence
        if (productOptional.isEmpty()) {
            throw new IllegalArgumentException("Product not found");
        }
        if (listByPurity.isEmpty()) {
            throw new IllegalArgumentException("Product-Item not found");
        }
        if (sellerOptional.isEmpty()) {
            throw new UserNotFoundException("Seller not found");
        }

        // Validate available stock
        if (listByPurity.size() < linkDTO.getCount()) {
            throw new InsufficientStockException("Inventory low in stock ");
        }

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            User seller = sellerOptional.get();

            double numberOfItems = linkDTO.getCount();
            double totalWeight = (listByPurity.get(0).getWeight()) * numberOfItems;

            // Process sold item codes and delete product items
            double sold = numberOfItems;
            List<Double> assignItemCodes = new ArrayList<>();
            for (int i = 0; i < sold; i++) {
                assignItemCodes.add(Double.valueOf(listByPurity.get(i).getItemId()));
//                deleteProductItem1(listByPurity.get(i).getItemId());
            }
            if (userProductItemLinkRepository.existsByUserIdAndProductIdAndPurity(seller.getId(), productOptional.get().getId(), linkDTO.getPurity())) {
                UserProductItemLink ext = userProductItemLinkRepository.findByUserIdAndProductIdAndPurity(seller.getId(), productOptional.get().getId(), linkDTO.getPurity());
                ext.setCount(ext.getCount() + linkDTO.getCount());
                ext.setLastModified(ZonedDateTime.now());

//                List<Double> previousItemCodes = ext.getListOfItemCodes();
//                int s1 = previousItemCodes.size();
//                Double n = previousItemCodes.get((int) ext.getCount() - 1);
//                int index = listByPurity.indexOf(n);
//                if (listByPurity.size() < (linkDTO.getCount() + s1)) {
//                    throw new InsufficientStockException("Inventory low in stock ");
//                }
//                List<Double> assignItemCodes1 = new ArrayList<>();
//                for (int i = index; i < sold; i++) {
//                    assignItemCodes1.add(Double.valueOf(listByPurity.get(i).getItemId()));
//                }
//                previousItemCodes.addAll(assignItemCodes1);
//                ext.setListOfItemCodes(previousItemCodes);

                userProductItemLinkRepository.save(ext);
                double w2 = seller.getAssignedWeight();
                seller.setAssignedWeight(w2 + totalWeight);
                userRepository.save(seller);
            } else {
                UserProductItemLink newAssign = new UserProductItemLink("ASSIGN_TO_SELLER", ZonedDateTime.now(), seller.getId(), productOptional.get().getId(), listByPurity.get(0).getPurity(), linkDTO.getCount(), user.getId());
                userProductItemLinkRepository.save(newAssign);
                double w2 = seller.getAssignedWeight();
                seller.setAssignedWeight(w2 + totalWeight);
                seller.setAssignedWeight(totalWeight);
                userRepository.save(seller);
            }
        } else {
            throw new UserNotFoundException("Manager not found");
        }
    }

    public void returnProductsToManager(UserProductItemReturnDTO linkDTO) {
        // Retrieve entities from repositories
        Optional<User> userOptional = userRepository.findById(Math.toIntExact(linkDTO.getReturnTo()));
        Optional<Product> productOptional = productRepository.findById(linkDTO.getProductId());
        List<ProductItemDTO> listByPurity = getProductItemByProductIdAndPurity(productOptional.get().getId(), linkDTO.getPurity());

        Optional<User> sellerOptional = userRepository.findById(Math.toIntExact(linkDTO.getUserId()));

        // Validate product existence
        if (productOptional.isEmpty()) {
            throw new IllegalArgumentException("Product not found");
        }
        if (listByPurity.isEmpty()) {
            throw new IllegalArgumentException("Product-Item not found");
        }
        if (sellerOptional.isEmpty()) {
            throw new UserNotFoundException("Seller not found");
        }
        Optional<Long> availableCount = userProductItemLinkRepository.findCountByUserIdAndProductIdAndPurity(sellerOptional.get().getId(), productOptional.get().getId(),linkDTO.getPurity() );
        // Validate available stock
        if (availableCount.isEmpty()) {
            throw new IllegalArgumentException("No assigned items found");
        }

        if (availableCount.get() < linkDTO.getCount()) {
            throw new InsufficientStockException("Seller does not have enough items");
        }

        // Validate account and user existence
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            User seller = sellerOptional.get();

            double numberOfItems = linkDTO.getCount();
            double totalWeight = (listByPurity.get(0).getWeight()) * numberOfItems;

            List<Double> assignItemCodes = new ArrayList<>();
            for (int i = 0; i < numberOfItems; i++) {
                assignItemCodes.add(Double.valueOf(listByPurity.get(i).getItemId()));
//                deleteProductItem1(listByPurity.get(i).getItemId());
            }
            UserProductItemLink userProductItemLink = userProductItemLinkRepository.findByUserIdAndProductIdAndPurity(seller.getId(), productOptional.get().getId(), linkDTO.getPurity());

            // Process sold item codes and delete product items
//            List<Double> assignItemCodes = userProductItemLink.getListOfItemCodes();
            int countToRemove = (int) linkDTO.getCount();
//            List<Double> updatedItemCodes = new ArrayList<>(assignItemCodes.subList(countToRemove, assignItemCodes.size()));
//            List<Double> returnedItemCodes = new ArrayList<>(assignItemCodes.subList(0, countToRemove - 1));
//            userProductItemLink.setListOfItemCodes(updatedItemCodes);

            long newCount = userProductItemLink.getCount() - countToRemove;
            if (newCount == 0) {
                userProductItemLinkRepository.delete(userProductItemLink);
            } else {
                userProductItemLink.setCount(newCount);
                userProductItemLinkRepository.save(userProductItemLink);
            }
            UserProductItemReturnHistory newAssign = new UserProductItemReturnHistory("RETURN_TO_MANAGER", ZonedDateTime.now(), seller.getId(), productOptional.get().getId(), linkDTO.getPurity(), linkDTO.getCount(), user.getId());
            userProductItemReturnHistoryRepository.save(newAssign);
            double w1 = seller.getAssignedWeight() - totalWeight;
            seller.setAssignedWeight(w1);
            userRepository.save(seller);
        } else {
            throw new UserNotFoundException("Manager not found");
        }
    }

}