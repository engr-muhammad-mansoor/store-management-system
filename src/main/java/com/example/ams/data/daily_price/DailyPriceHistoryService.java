// DailyPriceHistoryService.java
package com.example.ams.data.daily_price;

import com.example.ams.data.products_data.ProductItem;
import com.example.ams.data.products_data.ProductItemRepository;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DailyPriceHistoryService {

    @Autowired
    private DailyPriceHistoryRepository dailyPriceHistoryRepository;

    @Autowired
    private ProductItemRepository productItemRepository;

    public List<DailyPriceHistoryDTO> getAllDailyPriceHistory() throws Exception {
        List<DailyPriceHistory> historyList = dailyPriceHistoryRepository.findAll();
        if (!historyList.isEmpty()) {
            List<DailyPriceHistoryDTO> historyDTOList = new ArrayList<>();
            for (DailyPriceHistory history : historyList) {
                historyDTOList.add(convertToDTO(history));
            }
            return historyDTOList;
        } else {
            throw new Exception("No DailyPriceHistory found");
        }
    }

    public DailyPriceHistoryDTO getDailyPriceHistoryById(Long id) throws Exception {
        DailyPriceHistory history = dailyPriceHistoryRepository.findById(id).orElse(null);
        if (history != null) {
            return convertToDTO(history);
        } else {
            throw new Exception("DailyPriceHistory not found for id: " + id);
        }
    }

    public DailyPriceHistoryDTO createDailyPriceHistory(DailyPriceHistoryDTO historyDTO) {
        try {
            DailyPriceHistory newHistory = dailyPriceHistoryRepository.save(new DailyPriceHistoryDTO().convertToEntity(historyDTO));
            return new DailyPriceHistoryDTO().convertToDTO(newHistory);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create DailyPriceHistory: " + e.getMessage());
        }
    }

    public DailyPriceHistoryDTO updateDailyPriceHistory(Long id, DailyPriceHistoryDTO historyDTO) {
        try {
            return dailyPriceHistoryRepository.findById(id).map(existingHistory -> {
                existingHistory.setProductItemId(historyDTO.getProductItemId());
                existingHistory.setNewPricePerGram(historyDTO.getNewPricePerGram());
                existingHistory.setPreviousPrice(historyDTO.getPreviousPrice());
                existingHistory.setUpdateDateAndTime(historyDTO.getUpdateDateAndTime());
                existingHistory.setUpdatedById(historyDTO.getUpdatedById());

                return historyDTO.convertToDTO(dailyPriceHistoryRepository.save(existingHistory));
            }).orElse(null);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update DailyPriceHistory: " + e.getMessage());
        }
    }

    public void deleteDailyPriceHistory(Long id) {
        try {
            dailyPriceHistoryRepository.deleteById(id);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete DailyPriceHistory: " + e.getMessage());
        }
    }



    public List<DailyPriceHistoryDTO> getDailyPriceHistoryByProductItemId(Long productItemId) {
        List<DailyPriceHistory> dailyPriceHistoryList = dailyPriceHistoryRepository.findAllByProductItemId(productItemId);
        if (dailyPriceHistoryList.isEmpty()) {
            throw new IllegalArgumentException("No record found");
        } else {
            return dailyPriceHistoryList.stream().map(this::convertToDTO).collect(Collectors.toList());
        }
    }

    public List<DailyPriceHistoryDTO> getDailyPriceHistoryByProductIdAndPurity(Long productId, int purity) {
        List<ProductItem> listByPurity = productItemRepository.findAllByPurityAndProductId(purity, productId);
        if (listByPurity.isEmpty()) {

            throw new IllegalArgumentException("No record found");
        } else {
            ProductItem productItem = listByPurity.get(0);
            List<DailyPriceHistory> historyList =  dailyPriceHistoryRepository.findByProductItemId(productItem.getId());

            DailyPriceHistoryDTO dailyPriceHistoryDTO;
            List<DailyPriceHistoryDTO> dailyPriceHistoryDTOList = new ArrayList<>();
            for (DailyPriceHistory h : historyList) {
                dailyPriceHistoryDTO = convertToDTO(h);
                dailyPriceHistoryDTOList.add(dailyPriceHistoryDTO);
            }
            return dailyPriceHistoryDTOList;
        }
    }
    public byte[] exportDailyPriceHistoryToExcel(List<DailyPriceHistoryDTO> historyList) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("DailyPriceHistory");

            // Create header row
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("ID");
            headerRow.createCell(1).setCellValue("New Price");
            headerRow.createCell(2).setCellValue("Old Price");
            headerRow.createCell(3).setCellValue("Date");
            headerRow.createCell(4).setCellValue("Time");
            headerRow.createCell(5).setCellValue("Price Updated By");
            headerRow.createCell(6).setCellValue("Product ID");
            headerRow.createCell(7).setCellValue("Description");
            headerRow.createCell(8).setCellValue("Material");
            headerRow.createCell(9).setCellValue("Purity");
            // Add more headers if needed

            // Create data rows
            int rowNum = 1;
            for (DailyPriceHistoryDTO history : historyList) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(history.getId());
                row.createCell(1).setCellValue(history.getNewPricePerGram());
                row.createCell(2).setCellValue(history.getPreviousPrice());
                row.createCell(3).setCellValue(history.getUpdateDateAndTime().getDayOfMonth() + "-" + history.getUpdateDateAndTime().getMonthValue() + "-" + history.getUpdateDateAndTime().getYear());
                row.createCell(4).setCellValue((history.getUpdateDateAndTime().getHour()) + ":" + history.getUpdateDateAndTime().getMinute());
                row.createCell(5).setCellValue(history.getUpdatedById());
                row.createCell(6).setCellValue(history.getProductId());
                row.createCell(7).setCellValue(history.getDescription());
                row.createCell(8).setCellValue(history.getMaterial());
                row.createCell(9).setCellValue(history.getPurity());
                // Add more data if needed
            }

            // Auto-size columns
            for (int i = 0; i < headerRow.getLastCellNum(); i++) {
                sheet.autoSizeColumn(i);
            }

            // Write the workbook content to a ByteArrayOutputStream
            try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
                workbook.write(outputStream);
                return outputStream.toByteArray();
            }
        }
    }
    public DailyPriceHistoryDTO convertToDTO(DailyPriceHistory dailyPriceHistory) {
        DailyPriceHistoryDTO newDTO = new DailyPriceHistoryDTO();
        newDTO.convertToDTO(dailyPriceHistory);
        ProductItem productItem = productItemRepository.findById(dailyPriceHistory.getProductItemId()).get();
        newDTO.setDescription(productItem.getProduct().getDescription());
        newDTO.setMaterial(productItem.getProduct().getMaterial());
        newDTO.setProductId(productItem.getProduct().getId());
        newDTO.setPurity(productItem.getPurity());
        return newDTO;
    }
}

