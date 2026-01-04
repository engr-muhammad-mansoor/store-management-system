package com.example.ams.data.sales_data;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SalesHistoryService {

    @Autowired
    private SalesHistoryRepository salesHistoryRepository;

    public List<SalesHistoryDTO> getAllSalesHistory() throws Exception {
        List<SalesHistory> salesHistoryList = salesHistoryRepository.findAll();
        if (!salesHistoryList.isEmpty()) {
            List<SalesHistoryDTO> listDTO = new ArrayList<>();
            for (SalesHistory history : salesHistoryList) {
                listDTO.add(convertToDTO(history));
            }
            return listDTO;
        } else {
            throw new Exception("No sales history found");
        }
    }

    public SalesHistoryDTO getSalesHistoryById(long salesHistoryId) throws Exception {
        SalesHistory salesHistory = salesHistoryRepository.findById(salesHistoryId).orElse(null);
        if (salesHistory != null) {
            return convertToDTO(salesHistory);
        } else {
            throw new Exception("Sales history not found for id: " + salesHistoryId);
        }
    }

    public SalesHistoryDTO createSalesHistory(SalesHistoryDTO salesHistoryDTO) {
        if (salesHistoryRepository.existsById(salesHistoryDTO.getId())) {
            throw new IllegalArgumentException("Sales history with ID " + salesHistoryDTO.getId() + " already exists");
        }
        SalesHistory newSalesHistory = salesHistoryDTO.convertToEntity(salesHistoryDTO);
        newSalesHistory = salesHistoryRepository.save(newSalesHistory);
        return convertToDTO(newSalesHistory);
    }

    public SalesHistoryDTO updateSalesHistory(long salesHistoryId, SalesHistoryDTO salesHistoryDTO) throws Exception {
        return salesHistoryRepository.findById(salesHistoryId).map(existingSalesHistory -> {
            existingSalesHistory.setDateAndTime(salesHistoryDTO.getDateTime());
            existingSalesHistory.setProductId(salesHistoryDTO.getProductId());
            existingSalesHistory.setProductDescription(salesHistoryDTO.getProductDescription());
            existingSalesHistory.setItemsSold(salesHistoryDTO.getItemsSold());
            existingSalesHistory.setBuyerId(salesHistoryDTO.getBuyerId());
            existingSalesHistory.setBuyerDescription(salesHistoryDTO.getBuyerDescription());
            existingSalesHistory.setSellerId(salesHistoryDTO.getSellerId());
            existingSalesHistory.setSellerDescription(salesHistoryDTO.getSellerDescription());
            existingSalesHistory.setPaymentMode(salesHistoryDTO.getPaymentMode());

            return new SalesHistoryDTO().convertToDTO(salesHistoryRepository.save(existingSalesHistory));
        }).orElseThrow(() -> new Exception("Sales history not found for id: " + salesHistoryId));
    }

    public void deleteSalesHistory(long salesHistoryId) throws Exception {
        if (salesHistoryRepository.existsById(salesHistoryId)) {
            salesHistoryRepository.deleteById(salesHistoryId);
        } else {
            throw new Exception("Sales history not found for id: " + salesHistoryId);
        }
    }

    public List<SalesHistoryDTO> getSalesHistoryByProductId(long productId) throws Exception {
        List<SalesHistory> salesHistory = salesHistoryRepository.findAllByProductId(productId);
        if (!salesHistory.isEmpty()) {
            List<SalesHistoryDTO> listDTO = new ArrayList<>();
            for (SalesHistory history : salesHistory) {
                listDTO.add(convertToDTO(history));
            }
            return listDTO;
        } else {
            throw new Exception("No record found");
        }
    }

    public List<SalesHistoryDTO> getSalesHistoryByItemCode(long itemCode) {
        List<SalesHistory> salesHistoryList = salesHistoryRepository.findByItemCode(itemCode);
        return salesHistoryList.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    private SalesHistoryDTO convertToDTO(SalesHistory salesHistory) {
        return new SalesHistoryDTO().convertToDTO(salesHistory);
    }
}
