package com.example.ams.data.products_data;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductItemHistoryService {

    @Autowired
    private ProductItemHistoryRepository productItemHistoryRepository;

    @Autowired
    private ProductItemRepository productItemRepository;

    public ProductItemHistoryDTO getProductItemHistoryById(Long historyId) {
        return productItemHistoryRepository.findById(historyId)
                .map(history -> new ProductItemHistoryDTO().convertToDTO(history))
                .orElseThrow(() -> new IllegalArgumentException("Product item history not found for id: " + historyId));
    }

    public List<ProductItemHistoryDTO> getProductItemHistoryByProductItemId(Long productItemId) {
        List<ProductItemHistory> historyList = productItemHistoryRepository.findByProductItemId(productItemId);
        return new ProductItemHistoryDTO().convertToDTOList(historyList);
    }

    public ProductItemHistoryDTO createProductItemHistory(ProductItemHistoryDTO historyDTO) {
        validateProductItemExists(historyDTO.getProductItemId());
        ProductItemHistory newHistory = productItemHistoryRepository.save(historyDTO.convertToEntity(historyDTO));
        return new ProductItemHistoryDTO().convertToDTO(newHistory);
    }

    public ProductItemHistoryDTO updateProductItemHistory(Long historyId, ProductItemHistoryDTO historyDTO) {
        validateProductItemHistoryExists(historyId);
        validateProductItemExists(historyDTO.getProductItemId());

        return productItemHistoryRepository.findById(historyId)
                .map(existingHistory -> {
                    existingHistory.setAction(historyDTO.getActionPerformed());
                    existingHistory.setActionDate(historyDTO.getActionDate());
                    existingHistory.setNumberOfItems(historyDTO.getNumberOfItems());
                    return new ProductItemHistoryDTO().convertToDTO(productItemHistoryRepository.save(existingHistory));
                })
                .orElseThrow(() -> new IllegalArgumentException("Product item history not found for id: " + historyId));
    }

    public void deleteProductItemHistory(Long historyId) {
        validateProductItemHistoryExists(historyId);
        productItemHistoryRepository.deleteById(historyId);
    }

    private void validateProductItemExists(Long productItemId) {
        if (!productItemRepository.existsById(productItemId)) {
            throw new IllegalArgumentException("Product item not found for id: " + productItemId);
        }
    }

    private void validateProductItemHistoryExists(Long historyId) {
        if (!productItemHistoryRepository.existsById(historyId)) {
            throw new IllegalArgumentException("Product item history not found for id: " + historyId);
        }
    }
}
