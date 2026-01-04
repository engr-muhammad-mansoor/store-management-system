package com.example.ams.data.transaction_data;

import com.example.ams.data.accounts_data.AccountNotFoundException;
import com.example.ams.user.UserNotFoundException;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private PurchaseHistoryRepository purchaseHistoryRepository;

    @PostMapping("/system-user/deposit")
    public ResponseEntity<?> depositFunds(@RequestBody TransactionDTO transactionDTO) {
        try {
            TransactionDTO result = transactionService.depositFunds(transactionDTO);
            return ResponseEntity.status(HttpStatus.OK).body(result);
        } catch (IllegalAccessException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid request: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid request: " + e.getMessage());
        } catch (IllegalCallerException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid PIN: " + e.getMessage());
        } catch (AccountNotFoundException | UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not Found: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal Server Error");
        }
    }

    @PostMapping("/system-user/withdraw")
    public ResponseEntity<?> withdrawFunds(@RequestBody TransactionDTO transactionDTO) {
        try {
            TransactionDTO result = transactionService.withdrawFunds(transactionDTO);
            return ResponseEntity.status(HttpStatus.OK).body(result);
        } catch (IllegalAccessException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid request: " + e.getMessage());
        } catch (InsufficientResourcesException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Insufficient balance: " + e.getMessage());
        } catch (AccountNotFoundException | UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not Found: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal Server Error");
        }
    }


    @PostMapping("/employee/purchase")
    public ResponseEntity<?> purchaseProduct(@RequestBody List<PurchaseDTO> purchaseDTOList) {
        try {
            List<PurchaseDTO> cart = new ArrayList<>();
            for (PurchaseDTO purchaseDTO : purchaseDTOList) {
                PurchaseDTO result = transactionService.purchaseProduct(purchaseDTO);
                cart.add(result);
            }
            return ResponseEntity.status(HttpStatus.OK).body(cart);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Purchase failed: " + e.getMessage());
        } catch (InsufficientStockException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Purchase failed: Insufficient stock ");
        } catch (AccountNotFoundException | UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Purchase failed: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Purchase failed: Insufficient balance ");
        }

    }

    @PostMapping("/employee/reserve")
    public ResponseEntity<?> reserveProduct(@RequestBody List<ReserveProductDTO> purchaseDTOList) {
        try {
            List<ReserveProductDTO> cart = new ArrayList<>();
            for (ReserveProductDTO purchaseDTO : purchaseDTOList) {
                ReserveProductDTO result = transactionService.reserveProduct(purchaseDTO);
                cart.add(result);
            }
            return ResponseEntity.status(HttpStatus.OK).body(cart);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Reserve failed: " + e.getMessage());
        } catch (InsufficientStockException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Reserve failed: Insufficient stock ");
        } catch (AccountNotFoundException | UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Reserve failed: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Reserve failed: Insufficient balance ");
        }

    }


    @GetMapping("/system-user/generate-pdf-transaction")
    public ResponseEntity<byte[]> generatePDF(@RequestBody TransactionDTO transactionDTO) {
        try {
            byte[] pdfContent = generatePDFContentForTransaction(transactionDTO);
            return ResponseEntity.ok().header("Content-Disposition", "attachment; filename=transaction_" + System.currentTimeMillis() + ".pdf").body(pdfContent);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(("Error generating PDF: " + e.getMessage()).getBytes());
        }
    }

    private byte[] generatePDFContentForTransaction(TransactionDTO transactionDTO) throws Exception {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, outputStream);
            document.open();
            document.add(new Paragraph("Transaction Details"));

            // Display corresponding information for different DTO types
            if (transactionDTO instanceof TransactionDTO) {
                document.add(new Paragraph("Account ID: " + transactionDTO.getAccountId()));
                document.add(new Paragraph("Customer ID: " + transactionDTO.getCustomerId()));
                document.add(new Paragraph("Processed Amount: " + transactionDTO.getProcessedAmount()));
                document.add(new Paragraph("Transaction Type: " + transactionDTO.getTransactionType()));
            } else {
                // Handle other DTO types if needed
                throw new IllegalArgumentException("Unsupported DTO type");
            }

            document.close();
            return outputStream.toByteArray();
        } catch (Exception e) {
            // Log or handle the specific exception appropriately
            throw new Exception("Error generating PDF: " + e.getMessage());
        }
    }

    @GetMapping("/employee/receipt-for-last-order")
    public ResponseEntity<byte[]> generatePDFForPurchase(@RequestParam Long buyerId) {
        try {
            List<PurchaseHistory> purchaseHistory = purchaseHistoryRepository.findByCustomerIdAndTransactionTypeIgnoreCaseOrderByTransactionDateAndTimeDesc(buyerId, "ADDED TO CART");
            byte[] pdfContent = generatePDFContentForPurchase(Collections.singletonList(purchaseHistory.get(0)));
            return ResponseEntity.ok().header("Content-Disposition", "attachment; filename=last_order_receipt_" + System.currentTimeMillis() + ".pdf").body(pdfContent);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(("Error generating PDF: " + e.getMessage()).getBytes());
        }
    }

    @GetMapping("/employee/receipt-for-all-purchases")
    public ResponseEntity<byte[]> generatePDFForAllPurchase(@RequestParam Long buyerId) {
        try {
            List<PurchaseHistory> purchaseHistory = purchaseHistoryRepository.findByCustomerIdOrderByTransactionDateAndTimeDesc(buyerId);
            byte[] pdfContent = generatePDFContentForPurchase(purchaseHistory);
            return ResponseEntity.ok().header("Content-Disposition", "attachment; filename=all_purchases_receipt_" + System.currentTimeMillis() + ".pdf").body(pdfContent);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(("Error generating PDF: " + e.getMessage()).getBytes());
        }
    }

    private byte[] generatePDFContentForPurchase(List<PurchaseHistory> purchaseHistory) throws Exception {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A8);
            PdfWriter.getInstance(document, outputStream);
            document.open();

            addRows(document, purchaseHistory);

            document.close();
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new Exception("Error generating PDF: " + e.getMessage());
        }
    }


    private void addTableHeader(PdfPTable table) {
        table.addCell("Id");
        table.addCell("Customer Name");
        table.addCell("Product Name");
        table.addCell("Number of Items");
        table.addCell("Purity");
        table.addCell("Total Weight");
        table.addCell("Processed Amount");
        table.addCell("Available Balance");
        table.addCell("Transaction Method");
        table.addCell("Transaction Date and Time");
    }

    private void addRows(Document document, List<PurchaseHistory> purchaseHistory) throws DocumentException {
        document.setPageSize(PageSize.A5);
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);
        Font subtitleFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
        Font normalFont = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL);

        for (PurchaseHistory purchase : purchaseHistory) {
            // Start a new page for each entry
            document.newPage();

            Paragraph paragraph = new Paragraph();
            paragraph.setFont(normalFont);

            // Title
            Paragraph title = new Paragraph("STORE - PURCHASE - RECEIPT", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            paragraph.add(title);

            // Transaction Information
            paragraph.add(new Paragraph("\nTransaction ID: " + purchase.getId(), subtitleFont));
            paragraph.add(new Paragraph("Customer ID: " + purchase.getCustomerId()));
            paragraph.add(new Paragraph("Customer Name: " + purchase.getCustomerName()));
            paragraph.add(new Paragraph("Product ID: " + purchase.getProductId()));
            paragraph.add(new Paragraph("Product Name: " + purchase.getProductDescription()));
            paragraph.add(new Paragraph("Number of Items: " + purchase.getNumberOfItems()));
            paragraph.add(new Paragraph("Purity: " + purchase.getPurity()));
            paragraph.add(new Paragraph("Material: " + purchase.getMaterial()));
            paragraph.add(new Paragraph("Total Weight: " + purchase.getTotalWeight()));

            // Payment Information
            paragraph.add(new Paragraph("\nPayment Details", subtitleFont));
            paragraph.add(new Paragraph("Ammount to be paid: " + purchase.getProcessedAmount()));

            // Seller Information
            paragraph.add(new Paragraph("\nSalesman Details", subtitleFont));
            paragraph.add(new Paragraph("Salesman ID: " + purchase.getSellerId() + " | Sales Person Name: " + purchase.getSellerName()));

            // Transaction Timestamp
            paragraph.add(new Paragraph("\nReceipt Print Time: " + ZonedDateTime.now(), subtitleFont));

            document.add(paragraph);
        }
    }

    @GetMapping("/employee/reserved-jewelery-detail")
    public List<ReserveJeweleryDTO> findReserveJeweleryByCriteria(
            @RequestParam(required = false) Long sellerId,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Double count,
            @RequestParam(required = false) Double paidAmount,
            @RequestParam(required = false) Integer purity,
            @RequestParam(required = false) Double weight,
            @RequestParam(required = false) Double pendingAmount,
            @RequestParam(required = false) Double totalAmount,
            @RequestParam(required = false) ZonedDateTime reservationDate) {
        try {
            return transactionService.findReserveJeweleryByCriteria(
                    sellerId, customerId, productId, count, paidAmount, purity, weight,
                    pendingAmount, totalAmount, reservationDate);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e);
        }
    }

    @PostMapping("/employee/reservation-clearance")
    public ResponseEntity<String> processReservation(@RequestBody ReserveJeweleryTransactionDTO reservationDTO) {
        try {
            transactionService.processReservation(reservationDTO);
            return ResponseEntity.ok("Reserved Jewelery processed successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (IllegalAccessException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred");
        }
    }

    @PostMapping("/employee/add-to-cart")
    public ResponseEntity<?> addToCart(@RequestBody List<AddToCartDTO> purchaseDTOList) {
        try {
            List<AddToCartDTO> cart = new ArrayList<>();
            for (AddToCartDTO purchaseDTO : purchaseDTOList) {
                AddToCartDTO result = transactionService.addToCart(purchaseDTO);
                cart.add(result);
            }
            return ResponseEntity.status(HttpStatus.OK).body(cart);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Purchase failed: " + e.getMessage());
        } catch (AccountNotFoundException | UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Purchase failed: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Purchase failed: Insufficient balance ");
        }

    }

    @PostMapping("/employee/clear-the-cart")
    public ResponseEntity<?> clearTheCart(@RequestBody ClearTheCartDTO clearTheCartDTO) {
        try {
            List<PurchaseDTO> cart = new ArrayList<>();
            List<Long> transactionIds = clearTheCartDTO.getTransactionIds();
            for (Long id : transactionIds) {

                PurchaseHistory ph = purchaseHistoryRepository.findById(id).get();
                PurchaseDTO purchaseDTO = new PurchaseDTO(clearTheCartDTO.getAccountId(),
                        clearTheCartDTO.getTransactionPin(),
                        ph.getCustomerId(),
                        ph.getCustomerName(),
                        ph.getProductId(),
                        ph.getProductDescription(),
                        ph.getNumberOfItems(),
                        ph.getPurity(),
                        ph.getTotalWeight(),
                        ph.getProcessedAmount(),
                        0,
                        ph.getTransactionType(),
                        ph.getTransactionMethod(),
                        ph.getTransactionDateAndTime(),
                        ph.getSellerId(),
                        ph.getSellerName(),
                        ph.getProductDescription(),
                        ph.getTotalWeight(),
                        ph.getProcessedAmount());
                PurchaseDTO finalPurchaseDTO = transactionService.purchaseProduct(purchaseDTO);
                cart.add(finalPurchaseDTO);
            }
            return ResponseEntity.status(HttpStatus.OK).body(cart);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Purchase failed: " + e.getMessage());
        } catch (AccountNotFoundException | UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Purchase failed: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Purchase failed: Insufficient balance ");
        }

    }
}