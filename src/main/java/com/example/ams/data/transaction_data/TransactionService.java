package com.example.ams.data.transaction_data;

import com.example.ams.data.accounts_data.Account;
import com.example.ams.data.accounts_data.AccountRepository;
import com.example.ams.data.accounts_data.AccountService;
import com.example.ams.data.deposit_history_data.DepositHistory;
import com.example.ams.data.deposit_history_data.DepositHistoryRepository;
import com.example.ams.data.deposit_history_data.DepositHistoryService;
import com.example.ams.data.movement_history.MovementHistory;
import com.example.ams.data.movement_history.MovementHistoryRepository;
import com.example.ams.data.movement_history.MovementHistoryService;
import com.example.ams.data.products_data.*;
import com.example.ams.data.sales_data.SalesHistory;
import com.example.ams.data.sales_data.SalesHistoryRepository;
import com.example.ams.user.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class TransactionService {

//    @Value("${spring.servlet.multipart.location}")
//    private String tmpFilePath;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private DepositHistoryRepository depositHistoryRepository;


    @Autowired
    private MovementHistoryRepository movementHistoryRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private DepositHistoryService depositHistoryService;

    @Autowired
    private MovementHistoryService movementHistoryService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductItemService productItemService;

    @Autowired
    private SalesHistoryRepository salesHistoryRepository;

    @Autowired
    private ProductItemHistoryRepository productItemHistoryRepository;

    @Autowired
    private PurchaseHistoryRepository purchaseHistoryRepository;

    @Autowired
    private ReserveHistoryRepository reserveHistoryRepository;

    @Autowired
    private ReserveJeweleryRepository reserveJeweleryRepository;

    @Transactional
    public TransactionDTO depositFunds(TransactionDTO transactionDTO) throws Exception {
        Optional<Account> accountOptional = accountRepository.findById(transactionDTO.getAccountId());
        Optional<User> userOptional = userRepository.findById(Math.toIntExact(transactionDTO.getPerformedBy()));

        if (accountOptional.isPresent() && userOptional.isPresent()) {
            Account account = accountOptional.get();
            User user = userOptional.get();

            if (account.getUsers() == null) {
                throw new IllegalAccessException("Account is not associated with any user");
            }

            if (!(account.getUsers().getId() == transactionDTO.getCustomerId())) {
                throw new IllegalArgumentException("CustomerId must match AccountId");
            }

            if (!(account.getTransactionPin().equals(transactionDTO.getTransactionPin()))) {
                throw new IllegalCallerException("Invalid PIN");
            }

            account = accountService.updateBalance(account, transactionDTO.getProcessedAmount());
            DepositHistory deposit = new DepositHistory(ZonedDateTime.now(), transactionDTO.getProcessedAmount(), account.getAvailableBalance(), "DEPOSIT", transactionDTO.getTransactionMethod(), account, user);
            deposit = depositHistoryRepository.save(deposit);

            MovementHistory movement = new MovementHistory(ZonedDateTime.now(), transactionDTO.getProcessedAmount(), account.getAvailableBalance(), transactionDTO.getTransactionType(), transactionDTO.getTransactionMethod(), account, user);
            movement = movementHistoryRepository.save(movement);

            TransactionDTO transactionDTO2 = new TransactionDTO(account.getId(), account.getUsers().getId(), account.getUsers().getFirstName() + " " + account.getUsers().getLastName(), transactionDTO.getProcessedAmount(), account.getAvailableBalance(), "DEPOSIT", deposit.getDepositMethod(), ZonedDateTime.now(), user.getId(), user.getFirstName() + " " + user.getLastName());

            return transactionDTO2;
        } else {
            throw new Exception("Account or User not found");
        }
    }


    @Transactional
    public TransactionDTO withdrawFunds(TransactionDTO transactionDTO) throws Exception {
        Optional<Account> accountOptional = accountRepository.findById(transactionDTO.getAccountId());
        Optional<User> userOptional = userRepository.findById(Math.toIntExact(transactionDTO.getPerformedBy()));

        if (accountOptional.isPresent() && userOptional.isPresent()) {
            Account account = accountOptional.get();
            User user = userOptional.get();

            if (account.getUsers() == null) {
                throw new IllegalAccessException("Account is not associated with any user");
            }

            if (!(account.getUsers().getId() == transactionDTO.getCustomerId())) {
                throw new IllegalArgumentException("CustomerId must match AccountId");
            }

            if (!(account.getTransactionPin().equals(transactionDTO.getTransactionPin()))) {
                throw new IllegalCallerException("Invalid PIN");
            }

            try {
                account = accountService.withDrawBalance(account, transactionDTO.getProcessedAmount());
            } catch (InsufficientResourcesException e) {
                throw new InsufficientResourcesException(e.getMessage());
            }

            MovementHistory movement = new MovementHistory(ZonedDateTime.now(), transactionDTO.getProcessedAmount(), account.getAvailableBalance(), "WITHDRAW", transactionDTO.getTransactionMethod(), account, user);
            movement = movementHistoryRepository.save(movement);

            return new TransactionDTO(account.getId(), account.getUsers().getId(), account.getUsers().getFirstName() + " " + account.getUsers().getLastName(), transactionDTO.getProcessedAmount(), account.getAvailableBalance(), "WITHDRAW", movement.getTransactionMethod(), ZonedDateTime.now(), user.getId(), user.getFirstName() + " " + user.getLastName());
        } else {
            throw new Exception("Account or User not found");
        }
    }

//    public PurchaseDTO purchaseProduct(PurchaseDTO transactionDTO) throws Exception {
//        Optional<Account> accountOptional = accountRepository.findById(transactionDTO.getAccountId());
//        Optional<User> userOptional = userRepository.findById(Math.toIntExact(transactionDTO.getSellerId()));
//        Optional<Product> productOptional = productRepository.findById(transactionDTO.getProductId());
//        if (productOptional.isEmpty()) {
//            throw new IllegalArgumentException("Product not found");
//        }
//
//        List<ProductItemDTO> listByPurity = productItemService.getProductItemByProductIdAndPurity(productOptional.get().getId(), transactionDTO.getPurity());
//
//        if (listByPurity.size() < transactionDTO.getNumberOfItems().intValue()) {
//            throw new InsufficientStockException("Inventory low in stock for purity " + transactionDTO.getPurity());
//        }
//
//        if (accountOptional.isPresent() && userOptional.isPresent()) {
//            Account account = accountOptional.get();
//            User user = userOptional.get();
//
//            if (account.getUsers() == null) {
//                throw new IllegalAccessException("Account is not associated with any user");
//            }
//
//            if (!(account.getUsers().getId() == transactionDTO.getCustomerId())) {
//                throw new IllegalArgumentException("CustomerId must match AccountId");
//            }
//
//            if (!(account.getTransactionPin().equals(transactionDTO.getTransactionPin()))) {
//                throw new IllegalCallerException("Invalid PIN");
//            }
//            double dailyPrice = productOptional.get().getDailyPrice();
//            double weight = listByPurity.get(0).getWeight();
//
//            BigDecimal numberOfItems = transactionDTO.getNumberOfItems();
//            BigDecimal dailyPriceBigDecimal = BigDecimal.valueOf(dailyPrice);
//            BigDecimal weightBigDecimal = BigDecimal.valueOf(weight);
//            double totalWeight = numberOfItems.multiply(weightBigDecimal).doubleValue();
//
//            try {
//                BigDecimal totalAmount = dailyPriceBigDecimal.multiply(weightBigDecimal).multiply(numberOfItems);
//                account = accountService.withDrawBalance(account, totalAmount);
//            } catch (InsufficientResourcesException e) {
//                throw new InsufficientResourcesException(e.getMessage());
//            }
//            double sold = numberOfItems.doubleValue();
//            List<BigDecimal> soldItemCodes = new ArrayList<>();
//             for (int i = 0; i< sold; i++){
//                 soldItemCodes.add(BigDecimal.valueOf(listByPurity.get(i).getItemId()));
//                 productItemService.deleteProductItem(listByPurity.get(i).getItemId());
//             }
//
//            MovementHistory movement = new MovementHistory(ZonedDateTime.now(), transactionDTO.getProcessedAmount(), account.getAvailableBalance(), "PURCHASE", transactionDTO.getTransactionMethod(), account, user);
//            movement = movementHistoryRepository.save(movement);
//
//            SalesHistory salesHistory = new SalesHistory(ZonedDateTime.now(),productOptional.get().getId(),productOptional.get().getDescription(),numberOfItems,account.getUsers().getId(),account.getUsers().getFirstName()+account.getUsers().getLastName(),userOptional.get().getId(),userOptional.get().getFirstName()+userOptional.get().getLastName(),transactionDTO.getTransactionMethod(),soldItemCodes);
//
//            return new PurchaseDTO(account.getId(), account.getUsers().getId(), account.getUsers().getFirstName() + account.getUsers().getLastName(), transactionDTO.getProductId(), transactionDTO.getProductDescription(), transactionDTO.getNumberOfItems(), transactionDTO.getPurity(), totalWeight, transactionDTO.getProcessedAmount(), account.getAvailableBalance(), "PURCHASE", movement.getTransactionMethod(), ZonedDateTime.now(), user.getId(), user.getFirstName() + " " + user.getLastName());
//        } else {
//            throw new Exception("Account or User not found");
//        }
//    }

    public PurchaseDTO purchaseProduct(PurchaseDTO transactionDTO) throws IllegalAccessException {
        // Retrieve entities from repositories
        Optional<Account> accountOptional = accountRepository.findById(transactionDTO.getAccountId());
        Optional<User> userOptional = userRepository.findById(Math.toIntExact(transactionDTO.getSellerId()));
        Optional<Product> productOptional = productRepository.findById(transactionDTO.getProductId());

        // Validate product existence
        if (productOptional.isEmpty()) {
            throw new IllegalArgumentException("Product not found");
        }

        // Validate available stock
        List<ProductItemDTO> listByPurity = productItemService.getProductItemByProductIdAndPurity(productOptional.get().getId(), transactionDTO.getPurity());
        if (listByPurity.size() < transactionDTO.getNumberOfItems()) {
            throw new InsufficientStockException("Inventory low in stock for purity " + transactionDTO.getPurity());
        }

        // Validate account and user existence
        if (accountOptional.isPresent() && userOptional.isPresent()) {
            Account account = accountOptional.get();
            User user = userOptional.get();

            // Validate account association with the user
            if (account.getUsers() == null || account.getUsers().getId() != transactionDTO.getCustomerId()) {
                throw new IllegalAccessException("Account is not associated with the specified user");
            }

            // Validate transaction PIN
            if (!account.getTransactionPin().equals(transactionDTO.getTransactionPin())) {
                throw new IllegalCallerException("Invalid PIN");
            }

            // Calculate the total amount for the purchase
            double dailyPrice = listByPurity.get(0).getDailyPrice();
            // Calculate the total amount for the purchase
            if (transactionDTO.getSellerPrice() == 0) {
                dailyPrice = listByPurity.get(0).getDailyPrice();
            } else if (transactionDTO.getSellerPrice() != 0 && dailyPrice <= transactionDTO.getSellerPrice()) {
                dailyPrice = transactionDTO.getSellerPrice();
            } else if (dailyPrice > transactionDTO.getSellerPrice()) {
                throw new IllegalAccessException("Seller price cannot go below unit price");
            }

            double numberOfItems = transactionDTO.getNumberOfItems();
            double totalWeight = (listByPurity.get(0).getWeight()) * numberOfItems;
            double totalAmount = totalWeight * dailyPrice;
            if (totalWeight > user.getAssignedWeight()) {
                throw new IllegalAccessException("Total weight exceeds the seller's assigned weight");
            }
            int discount = transactionDTO.getApplyDiscount();
            if (discount > 100) {
                throw new IllegalAccessException("Discount cannot be more than 100 %. You cannot sell a product below its initial cost");
            }
            if (transactionDTO.getApplyDiscount() != 0 && account.getUsers().isLoyalCustomer()) {
                discount = 20;
                totalAmount = totalAmount - (((double) discount / 100) * totalAmount);
            } else if (transactionDTO.getApplyDiscount() != 0) {
                totalAmount = totalAmount - (((double) discount / 100) * totalAmount);
            } else if (account.getUsers().isLoyalCustomer()) {
                discount = listByPurity.get(0).getMaxDiscount();
                totalAmount = totalAmount - (((double) discount / 100) * totalAmount);
            }
            // Withdraw balance from the account
            accountService.withDrawBalance(account, BigDecimal.valueOf(totalAmount));

            // Process sold item codes and delete product items
            double sold = numberOfItems;
            List<Double> soldItemCodes = new ArrayList<>();
            for (int i = 0; i < sold; i++) {
                soldItemCodes.add(Double.valueOf(listByPurity.get(i).getItemId()));
                productItemService.deleteProductItem(listByPurity.get(i).getItemId());

                ProductItemHistory productItemHistory = new ProductItemHistory(listByPurity.get(i).getItemId(), productOptional.get().getDescription(), "SALE", numberOfItems, ZonedDateTime.now());
                productItemHistory = productItemHistoryRepository.save(productItemHistory);
            }

            // Save movement history
            MovementHistory movement = movementHistoryRepository.save(new MovementHistory(ZonedDateTime.now(), BigDecimal.valueOf(transactionDTO.getProcessedAmount()), account.getAvailableBalance(), "PURCHASE", transactionDTO.getTransactionMethod(), account, user));

            // Save sales history
            SalesHistory salesHistory = new SalesHistory(ZonedDateTime.now(), productOptional.get().getId(), productOptional.get().getDescription(), numberOfItems, account.getUsers().getId(), account.getUsers().getFirstName() + " " + account.getUsers().getLastName(), user.getId(), user.getFirstName() + " " + user.getLastName(), totalWeight, transactionDTO.getTransactionMethod(), soldItemCodes);
            salesHistoryRepository.save(salesHistory);

            // Save product item history


            // Save purchase history
            PurchaseHistory purchaseHistory = new PurchaseHistory(account.getId(), account.getUsers().getId(), account.getUsers().getFirstName() + account.getUsers().getLastName(), productOptional.get().getId(), productOptional.get().getDescription(), numberOfItems, transactionDTO.getPurity(), totalWeight, totalAmount, account.getAvailableBalance(), "PURCHASE", movement.getTransactionMethod(), ZonedDateTime.now(), user.getId(), user.getFirstName() + " " + user.getLastName(), productOptional.get().getMaterial());
            purchaseHistoryRepository.save(purchaseHistory);

            int newCount = purchaseHistoryRepository.findByCustomerIdOrderByTransactionDateAndTimeDesc(transactionDTO.getCustomerId()).size();

            user.setAssignedWeight(user.getAssignedWeight() - totalWeight);
            userRepository.save(user);

            if (newCount % 20 == 0) {
                User tempUser = account.getUsers();
                tempUser.setLoyalCustomer(true);
                userRepository.save(tempUser);
            }

            // Return the PurchaseDTO
            return new PurchaseDTO(account.getId(), account.getUsers().getId(), account.getUsers().getFirstName() + account.getUsers().getLastName(), transactionDTO.getProductId(), transactionDTO.getProductDescription(), numberOfItems, transactionDTO.getPurity(), totalWeight, totalAmount, account.getAvailableBalance().doubleValue(), "PURCHASE", movement.getTransactionMethod(), ZonedDateTime.now(), user.getId(), user.getFirstName() + " " + user.getLastName(), productOptional.get().getDescription(), listByPurity.get(0).getWeight(), listByPurity.get(0).getDailyPrice(), discount);
        } else {
            throw new AccountNotFoundException("Account or User not found");
        }
    }

    public AddToCartDTO addToCart(AddToCartDTO transactionDTO) throws IllegalAccessException {
        // Retrieve entities from repositories
        Optional<User> userOptional = userRepository.findById(Math.toIntExact(transactionDTO.getSellerId()));
        Optional<Product> productOptional = productRepository.findById(transactionDTO.getProductId());
        Optional<User> customerOptional = userRepository.findById(Math.toIntExact(transactionDTO.getCustomerId()));
        // Validate product existence
        if (productOptional.isEmpty()) {
            throw new IllegalArgumentException("Product not found");
        }

        // Validate available stock
        List<ProductItemDTO> listByPurity = productItemService.getProductItemByProductIdAndPurity(productOptional.get().getId(), transactionDTO.getPurity());
        if (listByPurity.size() < transactionDTO.getNumberOfItems()) {
            throw new InsufficientStockException("Inventory low in stock for purity " + transactionDTO.getPurity());
        }
        if (customerOptional.isEmpty()) {
            throw new IllegalArgumentException("Customer Not found");
        }

        // Validate account and user existence
        if (userOptional.isPresent()) {
            User user = userOptional.get();

            double dailyPrice = listByPurity.get(0).getDailyPrice();
            // Calculate the total amount for the purchase
            if (transactionDTO.getSellerPrice() == 0) {
                dailyPrice = listByPurity.get(0).getDailyPrice();
            } else if (transactionDTO.getSellerPrice() != 0 && dailyPrice <= transactionDTO.getSellerPrice()) {
                dailyPrice = transactionDTO.getSellerPrice();
            } else if (dailyPrice > transactionDTO.getSellerPrice()) {
                throw new IllegalAccessException("Seller price cannot go below unit price");
            }

            double numberOfItems = transactionDTO.getNumberOfItems();
            double totalWeight = (listByPurity.get(0).getWeight()) * numberOfItems;
            double totalAmount = totalWeight * dailyPrice;
            if (totalWeight > user.getAssignedWeight()) {
                throw new IllegalAccessException("Total weight exceeds the seller's assigned weight");
            }
            int discount = transactionDTO.getApplyDiscount();
            if (discount > 100) {
                throw new IllegalAccessException("Discount cannot be more than 100 %. You cannot sell a product below its initial cost");
            }
            if (transactionDTO.getApplyDiscount() != 0 && customerOptional.get().isLoyalCustomer()) {
                discount = 20;
                totalAmount = totalAmount - (((double) discount / 100) * totalAmount);
            } else if (transactionDTO.getApplyDiscount() != 0) {
                totalAmount = totalAmount - (((double) discount / 100) * totalAmount);
            } else if (customerOptional.get().isLoyalCustomer()) {
                discount = listByPurity.get(0).getMaxDiscount();
                totalAmount = totalAmount - (((double) discount / 100) * totalAmount);
            }
            // Withdraw balance from the account

            // Process sold item codes and delete product items
            double sold = numberOfItems;
            List<Double> soldItemCodes = new ArrayList<>();
            for (int i = 0; i < sold; i++) {
                soldItemCodes.add(Double.valueOf(listByPurity.get(i).getItemId()));
//                productItemService.deleteProductItem(listByPurity.get(i).getItemId());

                ProductItemHistory productItemHistory = new ProductItemHistory(listByPurity.get(i).getItemId(), productOptional.get().getDescription(), "SALE", numberOfItems, ZonedDateTime.now());
                productItemHistory = productItemHistoryRepository.save(productItemHistory);
            }

            // Save movement history
            MovementHistory movement = movementHistoryRepository.save(new MovementHistory(ZonedDateTime.now(), BigDecimal.valueOf(transactionDTO.getProcessedAmount()), "ADDED TO CART", user));

            // Save sales history
            SalesHistory salesHistory = new SalesHistory(ZonedDateTime.now(), productOptional.get().getId(), productOptional.get().getDescription(), numberOfItems, customerOptional.get().getId(), customerOptional.get().getFirstName() + " " + customerOptional.get().getLastName(), user.getId(), user.getFirstName() + " " + user.getLastName(), totalWeight, "ADDED TO CART", soldItemCodes);
            salesHistoryRepository.save(salesHistory);

            // Save product item history


            // Save purchase history
            PurchaseHistory purchaseHistory = new PurchaseHistory(customerOptional.get().getId(), customerOptional.get().getFirstName() + customerOptional.get().getLastName(), productOptional.get().getId(), productOptional.get().getDescription(), numberOfItems, transactionDTO.getPurity(), totalWeight, totalAmount, "ADDED TO CART", movement.getTransactionMethod(), ZonedDateTime.now(), user.getId(), user.getFirstName() + " " + user.getLastName(), productOptional.get().getMaterial());
            purchaseHistoryRepository.save(purchaseHistory);

            int newCount = purchaseHistoryRepository.findByCustomerIdOrderByTransactionDateAndTimeDesc(transactionDTO.getCustomerId()).size();

            user.setAssignedWeight(user.getAssignedWeight() - totalWeight);
            userRepository.save(user);


            // Return the PurchaseDTO
            return new AddToCartDTO(customerOptional.get().getId(), customerOptional.get().getFirstName() + " " + customerOptional.get().getLastName(), transactionDTO.getProductId(), transactionDTO.getProductDescription(), numberOfItems, transactionDTO.getPurity(), totalWeight, totalAmount, "ADDED TO CART", movement.getTransactionMethod(), ZonedDateTime.now(), user.getId(), user.getFirstName() + " " + user.getLastName(), productOptional.get().getDescription(), listByPurity.get(0).getWeight(), listByPurity.get(0).getDailyPrice(), discount);
        } else {
            throw new AccountNotFoundException("Seller not found");
        }
    }


    public ReserveProductDTO reserveProduct(ReserveProductDTO transactionDTO) throws IllegalAccessException {
        // Retrieve entities from repositories
        Optional<Account> accountOptional = accountRepository.findById(transactionDTO.getAccountId());
        Optional<User> userOptional = userRepository.findById(Math.toIntExact(transactionDTO.getSellerId()));
        Optional<Product> productOptional = productRepository.findById(transactionDTO.getProductId());

        // Validate product existence
        if (productOptional.isEmpty()) {
            throw new IllegalArgumentException("Product not found");
        }

        // Validate available stock
        List<ProductItemDTO> listByPurity = productItemService.getProductItemByProductIdAndPurity(productOptional.get().getId(), transactionDTO.getPurity());
        if (listByPurity.size() < transactionDTO.getNumberOfItems()) {
            throw new InsufficientStockException("Inventory low in stock for purity " + transactionDTO.getPurity());
        }

        // Validate account and user existence
        if (accountOptional.isPresent() && userOptional.isPresent()) {
            Account account = accountOptional.get();
            User user = userOptional.get();

            // Validate account association with the user
            if (account.getUsers() == null || account.getUsers().getId() != transactionDTO.getCustomerId()) {
                throw new IllegalAccessException("Account is not associated with the specified user");
            }

            // Validate transaction PIN
            if (!account.getTransactionPin().equals(transactionDTO.getTransactionPin())) {
                throw new IllegalCallerException("Invalid PIN");
            }
            double dailyPrice = listByPurity.get(0).getDailyPrice();
            // Calculate the total amount for the purchase
            if (transactionDTO.getSellerPrice() == 0) {
                dailyPrice = listByPurity.get(0).getDailyPrice();
            } else if (transactionDTO.getSellerPrice() != 0 && dailyPrice <= transactionDTO.getSellerPrice()) {
                dailyPrice = transactionDTO.getSellerPrice();
            } else if (dailyPrice > transactionDTO.getSellerPrice()) {
                throw new IllegalAccessException("Seller price cannot go below unit price");
            }
            double numberOfItems = transactionDTO.getNumberOfItems();
            double totalWeight = (listByPurity.get(0).getWeight()) * numberOfItems;
            double totalAmount = totalWeight * dailyPrice;
            double amountPaidNow = transactionDTO.getAmountPaidNow();
            if (totalWeight > user.getAssignedWeight()) {
                throw new IllegalAccessException("Total weight exceeds the seller's assigned weight");
            }
            int discount = transactionDTO.getApplyDiscount();
            if (discount > 100) {
                throw new IllegalAccessException("Discount cannot be more than 100 %. You cannot sell a product below its initial cost");
            }
            if (transactionDTO.getApplyDiscount() != 0 && account.getUsers().isLoyalCustomer()) {
                totalAmount = totalAmount - (((double) discount / 100) * totalAmount);
            } else if (transactionDTO.getApplyDiscount() != 0) {
                totalAmount = totalAmount - (((double) discount / 100) * totalAmount);
            } else if (account.getUsers().isLoyalCustomer()) {
                discount = listByPurity.get(0).getMaxDiscount();
                totalAmount = totalAmount - (((double) discount / 100) * totalAmount);
            }

            double pending = totalAmount - amountPaidNow;

            // Withdraw balance from the account
            accountService.withDrawBalance(account, BigDecimal.valueOf(amountPaidNow));

            // Process sold item codes and delete product items
            double sold = numberOfItems;
            List<Double> soldItemCodes = new ArrayList<>();
            for (int i = 0; i < sold; i++) {
                soldItemCodes.add(Double.valueOf(listByPurity.get(i).getItemId()));
                productItemService.deleteProductItem(listByPurity.get(i).getItemId());

                ProductItemHistory productItemHistory = new ProductItemHistory(listByPurity.get(i).getItemId(), productOptional.get().getDescription(), "RESERVE", numberOfItems, ZonedDateTime.now());
                productItemHistory = productItemHistoryRepository.save(productItemHistory);
            }

            ReserveJewelery reserveJewelery = new ReserveJewelery(transactionDTO.getSellerId(), transactionDTO.getCustomerId(), transactionDTO.getProductId(), transactionDTO.getNumberOfItems(), amountPaidNow, listByPurity.get(0).getPurity(), totalWeight, pending, totalAmount, ZonedDateTime.now(), soldItemCodes);

            // Save movement history
            reserveJewelery = reserveJeweleryRepository.save(reserveJewelery);
            MovementHistory movement = movementHistoryRepository.save(new MovementHistory(ZonedDateTime.now(), BigDecimal.valueOf(transactionDTO.getAmountPaidNow()), account.getAvailableBalance(), "RESERVE", transactionDTO.getTransactionMethod(), account, user));

            // Save sales history
            ReserveHistory reserveHistory = new ReserveHistory(ZonedDateTime.now(), productOptional.get().getId(), productOptional.get().getDescription(), numberOfItems, account.getUsers().getId(), account.getUsers().getFirstName() + " " + account.getUsers().getLastName(), user.getId(), user.getFirstName() + " " + user.getLastName(), transactionDTO.getTransactionMethod(), soldItemCodes);
            reserveHistory = reserveHistoryRepository.save(reserveHistory);

            // Save product item history


            // Save purchase history
            PurchaseHistory purchaseHistory = new PurchaseHistory(account.getId(), account.getUsers().getId(), account.getUsers().getFirstName() + account.getUsers().getLastName(), productOptional.get().getId(), productOptional.get().getDescription(), numberOfItems, transactionDTO.getPurity(), totalWeight, totalAmount, account.getAvailableBalance(), "RESERVE", movement.getTransactionMethod(), ZonedDateTime.now(), user.getId(), user.getFirstName() + " " + user.getLastName(), productOptional.get().getMaterial(), reserveJewelery.getId());
            purchaseHistoryRepository.save(purchaseHistory);

            int newCount = purchaseHistoryRepository.findByCustomerIdOrderByTransactionDateAndTimeDesc(transactionDTO.getCustomerId()).size();

            user.setAssignedWeight(user.getAssignedWeight() - totalWeight);
            userRepository.save(user);

            if (newCount % 20 == 0) {
                User tempUser = account.getUsers();
                tempUser.setLoyalCustomer(true);
                userRepository.save(tempUser);
            }
            SalesHistory salesHistory = new SalesHistory(ZonedDateTime.now(), productOptional.get().getId(), productOptional.get().getDescription(), numberOfItems, account.getUsers().getId(), account.getUsers().getFirstName() + " " + account.getUsers().getLastName(), user.getId(), user.getFirstName() + " " + user.getLastName(), totalWeight, "RESERVE", soldItemCodes);
            salesHistory = salesHistoryRepository.save(salesHistory);
            // Return the PurchaseDTO

            return new ReserveProductDTO(reserveHistory.getId(), accountOptional.get().getId(), accountOptional.get().getUsers().getId(), account.getUsers().getFirstName() + " " + account.getUsers().getLastName(), productOptional.get().getId(), productOptional.get().getDescription(), transactionDTO.getNumberOfItems(), productOptional.get().getDescription(), listByPurity.get(0).getPurity(), listByPurity.get(0).getWeight(), listByPurity.get(0).getDailyPrice(), totalWeight, transactionDTO.getTransactionPin(), amountPaidNow, account.getAvailableBalance(), transactionDTO.getTransactionType(), transactionDTO.getTransactionMethod(), reserveJewelery.getReservationDate(), user.getId(), discount, user.getFirstName() + " " + user.getLastName(), dailyPrice, totalAmount, pending);
        } else {
            throw new AccountNotFoundException("Account or User not found");
        }
    }

    public List<ReserveJeweleryDTO> findReserveJeweleryByCriteria(Long sellerId, Long customerId, Long productId,
                                                                  Double count, Double paidAmount, Integer purity, Double weight,
                                                                  Double pendingAmount, Double totalAmount, ZonedDateTime reservationDate) {
        try {
            List<ReserveJewelery> reserveJeweleries = reserveJeweleryRepository.findAllByCriteria(sellerId, customerId, productId, count, paidAmount, purity, weight, pendingAmount, totalAmount, reservationDate);
            return reserveJeweleries.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new IllegalArgumentException("No Record");
        }
    }

    private ReserveJeweleryDTO convertToDTO(ReserveJewelery reserveJewelery) {
        ReserveJeweleryDTO dto = new ReserveJeweleryDTO();
        dto.convertToDTO(reserveJewelery);
        return dto;
    }

    public void processReservation(ReserveJeweleryTransactionDTO reservationDTO) throws Exception {
        Optional<Account> accountOptional = accountRepository.findById(reservationDTO.getAccountId());
        Optional<User> userOptional = userRepository.findById(Math.toIntExact(reservationDTO.getSellerId()));
        Optional<ReserveJewelery> reserveJewelery = reserveJeweleryRepository.findById(reservationDTO.getReservationId());

        if (accountOptional.isPresent() && userOptional.isPresent()) {
            Account account = accountOptional.get();
            User user = userOptional.get();

            // Validate account association with the user
            if (account.getUsers() == null || account.getUsers().getId() != reservationDTO.getCustomerId()) {
                throw new IllegalAccessException("Account is not associated with the specified user");
            }

            // Validate transaction PIN
            if (!account.getTransactionPin().equals(reservationDTO.getTransactionPin())) {
                throw new IllegalCallerException("Invalid PIN");
            }

            if (!(reserveJewelery.get().getPendingAmount() >= reservationDTO.getAmountToBeProcessed())) {
                throw new IllegalArgumentException("Pending amount is greater than amount to be processed");
            }

            accountService.withDrawBalance(account, BigDecimal.valueOf(reservationDTO.getAmountToBeProcessed()));

            reserveJewelery.get().setPaidAmount(reserveJewelery.get().getTotalAmount());
            reserveJewelery.get().setPendingAmount(0);
            reserveJeweleryRepository.save(reserveJewelery.get());
            PurchaseHistory p = purchaseHistoryRepository.findByReservationId(reservationDTO.getReservationId());
            p.setTransactionType("PURCHASE");
            p.setId(null);
            purchaseHistoryRepository.save(p);
        } else {
            throw new UserNotFoundException("Account or User not found");
        }

    }
}