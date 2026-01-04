package com.example.ams.user;

import com.example.ams.data.accounts_data.Account;
import com.example.ams.data.accounts_data.AccountRepository;
import com.example.ams.data.sales_data.SalesHistory;
import com.example.ams.data.sales_data.SalesHistoryRepository;
import com.example.ams.token.Token;
import com.example.ams.token.TokenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {


    @Autowired
    TokenRepository tokenRepository;
    @Autowired
    UserProfileImageRepository userProfileImageRepository;
    @Autowired
    private UserRepository usersRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private SalesHistoryRepository salesHistoryRepository;

    public void changePassword(ChangePasswordRequest request, Principal connectedUser) {

        var user = (User) ((UsernamePasswordAuthenticationToken) connectedUser).getPrincipal();

        // check if the current password is correct
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalStateException("Wrong password");
        }
        // check if the two new passwords are the same
        if (!request.getNewPassword().equals(request.getConfirmationPassword())) {
            throw new IllegalStateException("Password are not the same");
        }

        // update the password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));

        // save the new password
        usersRepository.save(user);
    }


    public List<UsersDTO> getAllUsers() {
        List<User> userList = usersRepository.findAll();
        if (userList.isEmpty()) {
            throw new UserNotFoundException("No User Exists");
        }

        List<UsersDTO> usersDTOList = new ArrayList<>(); // Initialize the list

        for (User user : userList) {
            UsersDTO userDTO = new UsersDTO(); // Create a new instance for each user
            usersDTOList.add(userDTO.convertToDTO(user));
        }

        return usersDTOList;
    }


    public Optional<UsersDTO> getUserById(Long id) {
        Optional<User> user = usersRepository.findById(Math.toIntExact(id));
        if (user.isEmpty() || user.get().getRole() == (Role.CUSTOMER)) {
            throw new UserNotFoundException("User not found");
        }
        UsersDTO userDTO = new UsersDTO();
        userDTO = userDTO.convertToDTO(user.get());

        return Optional.ofNullable(userDTO);
    }

    public UsersDTO createUser(UsersDTO userDTO, Optional<MultipartFile> file) throws Exception {
        if (usersRepository.existsByEmail(userDTO.getEmail()) || usersRepository.existsByContactNumber(userDTO.getContactNumber())) {
            throw new Exception("UserExists");
        } else {
            User newUser = userDTO.convertToEntity(userDTO);
            newUser.setCreationDate(ZonedDateTime.now());
            newUser.setPassword(passwordEncoder.encode(userDTO.getPassword()));
            String roleString = userDTO.getRole();

            if (roleString.equalsIgnoreCase("CUSTOMER")) {
                newUser.setRole(Role.CUSTOMER);
            } else {
                // Handle the case where an invalid role is provided
                throw new IllegalArgumentException("Invalid role: " + roleString);
            }

            Optional<Account> userAccount = accountRepository.findById(userDTO.getAccountId());

            newUser.setUserAccount(userAccount.get());
            newUser.setModificationDate(ZonedDateTime.now());
            newUser = usersRepository.save(newUser);


            return userDTO.convertToDTO(newUser);
        }
    }

    public UsersDTO updateUser(Long id, UsersDTO updatedUserDTO) throws Exception {
        User user = null;
        user = usersRepository.findById(Math.toIntExact(id)).get();
        if (user != null) {
            if (usersRepository.existsByEmailOrContactNumberAndIdNot(updatedUserDTO.getEmail(), updatedUserDTO.getContactNumber(), updatedUserDTO.getId())) {
                throw new Exception("User Exists with credentials");
            }
            if (user.getRole() == (Role.CUSTOMER)) {
                throw new Exception("User Not found");
            }
            User newUpdatedUser = updatedUserDTO.convertToEntity(updatedUserDTO);

            String roleString = updatedUserDTO.getRole();

            if (roleString.equalsIgnoreCase("ADMIN")) {
                newUpdatedUser.setRole(Role.ADMIN);
            } else if (roleString.equalsIgnoreCase("SYSTEM_USER")) {
                newUpdatedUser.setRole(Role.SYSTEM_USER);
            } else if (roleString.equalsIgnoreCase("WORKER")) {
                newUpdatedUser.setRole(Role.WORKER);
            } else if (roleString.equalsIgnoreCase("SIMPLE_EMPLOYEE")) {
                newUpdatedUser.setRole(Role.SIMPLE_EMPLOYEE);
            } else if (roleString.equalsIgnoreCase("CUSTOMER")) {
                newUpdatedUser.setRole(Role.CUSTOMER);
            } else {
                // Handle the case where an invalid role is provided
                newUpdatedUser.setRole(null);
            }
            User userAccount = user;

            newUpdatedUser.setUserAccount(null);
            newUpdatedUser.setPassword(user.getPassword());
            newUpdatedUser.setCreationDate(user.getCreationDate());
            newUpdatedUser.setModificationDate(ZonedDateTime.now());
            newUpdatedUser = usersRepository.save(newUpdatedUser);


            return updatedUserDTO.convertToDTO(newUpdatedUser);

        } else {
            throw new UserNotFoundException("User with id " + id + " not found.");
        }
    }

    public void deleteUser(Long id) throws Exception {
        Optional<User> user = usersRepository.findById(Math.toIntExact(id));
        if (user.isPresent()) {
            if (!usersRepository.existsByUserAccountIsNotNullAndId(user.get().getId())) {

                List<Token> tokens = tokenRepository.findByUserId(id);
                tokenRepository.deleteAll(tokens);
                usersRepository.deleteById(Math.toIntExact(id));
            } else throw new Exception("User has an associated account");
        } else throw new UserNotFoundException("User with id " + id + " not found.");
    }


    @Transactional
    public void associateAccount(Long userId, Long accountId) throws Exception {
        Optional<User> userOptional = usersRepository.findById(Math.toIntExact(userId));

        if (userOptional.isEmpty()) {
            throw new UserNotFoundException("User not found");
        }

        User user = userOptional.get();

        if (user.getUserAccount() != null) {
            throw new Exception("User already has an associated account");
        }

        Optional<Account> accountOptional = accountRepository.findById(accountId);

        if (accountOptional.isEmpty()) {
            throw new AccountNotFoundException("Account not found");
        }

        Account account = accountOptional.get();

        if (account.getUsers() != null) {
            throw new Exception("Account is already associated with a user");
        }

        // Associate the account with the user
        account.setUsers(user);
        user.setUserAccount(account);

        // Save both user and account in a transaction
        try {
            usersRepository.save(user);
            accountRepository.save(account);
        } catch (Exception e) {
            // Handle any exception that might occur during the save operation
            throw new RuntimeException("Error associating account: " + e.getMessage());
        }
    }


    public List<UsersDTO> getAllCustomers() {
        List<User> userList = usersRepository.findAll();
        if (userList.isEmpty()) {
            throw new UserNotFoundException("No Data Exists");
        }

        List<UsersDTO> customersDTOList = userList.stream().filter(user -> user.getRole() == Role.CUSTOMER).map(user -> new UsersDTO().convertToDTO(user)).collect(Collectors.toList());

        if (customersDTOList.isEmpty()) {
            throw new UserNotFoundException("No Customer Exists");
        }

        return customersDTOList;
    }


    public Optional<UsersDTO> getCustomerById(Long id) {
        Optional<User> userOptional = usersRepository.findById(Math.toIntExact(id));

        if (userOptional.isEmpty()) {
            throw new UserNotFoundException("User not found");
        }

        User user = userOptional.get();

        // Check if the user has the role of a customer
        if (user.getRole() != Role.CUSTOMER) {
            throw new UserNotFoundException("User is not a Customer");
        }

        UsersDTO userDTO = new UsersDTO().convertToDTO(user);

        return Optional.ofNullable(userDTO);
    }

    public UsersDTO createCustomer(UsersDTO userDTO) throws Exception {
        // Check if the email or contact number already exists
        if (usersRepository.existsByEmail(userDTO.getEmail()) || usersRepository.existsByContactNumber(userDTO.getContactNumber())) {
            throw new Exception("UserExists");
        }

        // Convert DTO to Entity
        User newUser = userDTO.convertToEntity(userDTO);

        // Set creation and modification dates
        newUser.setCreationDate(ZonedDateTime.now());
        newUser.setModificationDate(null);

        // Encode password
        newUser.setPassword(passwordEncoder.encode(userDTO.getPassword()));

        // Set user role based on the provided role string
        String roleString = userDTO.getRole();
        if (roleString.equalsIgnoreCase("CUSTOMER")) {
            newUser.setRole(Role.CUSTOMER);
        } else {
            // Handle the case where an invalid role is provided
            throw new IllegalArgumentException("Invalid role: " + roleString);
        }
        Account userAccountOptional = null;


        newUser.setUserAccount(userAccountOptional);

        // Save the new user
        newUser = usersRepository.save(newUser);

        // Convert the saved user entity back to DTO and return
        return new UsersDTO().convertToDTO(newUser);
    }

    public UsersDTO updateCustomer(Long id, UsersDTO updatedUserDTO) throws Exception {
        User user = null;
        user = usersRepository.findById(Math.toIntExact(id)).get();
        if (user != null) {
            if (usersRepository.existsByEmailOrContactNumberAndIdNot(updatedUserDTO.getEmail(), updatedUserDTO.getContactNumber(), updatedUserDTO.getId())) {
                throw new Exception("User Exists with credentials");
            }
            if (!(user.getRole() == (Role.CUSTOMER))) {
                throw new Exception("User Not found");
            }
            User newUpdatedUser = updatedUserDTO.convertToEntity(updatedUserDTO);

            String roleString = updatedUserDTO.getRole();

            newUpdatedUser.setRole(Role.CUSTOMER);

            User userAccount = user;

            newUpdatedUser.setUserAccount(null);
            newUpdatedUser.setPassword(user.getPassword());
            newUpdatedUser.setCreationDate(user.getCreationDate());
            newUpdatedUser.setModificationDate(ZonedDateTime.now());
            newUpdatedUser = usersRepository.save(newUpdatedUser);


            return updatedUserDTO.convertToDTO(newUpdatedUser);

        } else {
            throw new UserNotFoundException("User with id " + id + " not found.");
        }
    }

    public void deleteCustomer(Long id) throws Exception {
        Optional<User> userOptional = usersRepository.findById(Math.toIntExact(id));

        if (userOptional.isPresent()) {
            User user = userOptional.get();

            // Check if the user has the role "CUSTOMER"
            if (user.getRole() == Role.CUSTOMER) {
                // Check if the user has an associated account
                if (!usersRepository.existsByUserAccountIsNotNullAndId(user.getId())) {
                    List<Token> tokens = tokenRepository.findByUserId(id);
                    tokenRepository.deleteAll(tokens);
                    usersRepository.deleteById(Math.toIntExact(id));
                } else {
                    // Throw an exception if the user has an associated account
                    throw new Exception("User with id " + id + " has an associated account");
                }
            } else {
                // Throw an exception if the user doesn't have the expected role
                throw new IllegalArgumentException("User with id " + id + " does not have the role 'CUSTOMER'");
            }
        } else {
            throw new UserNotFoundException("Customer with id " + id + " not found.");
        }
    }

    @Transactional
    public void uploadUserProfilePicture(String email, String url) throws Exception {
        User user = usersRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        if (!url.isEmpty()) {
            String profilePicture = url;

            user.setImageURL(profilePicture);
            usersRepository.save(user);

        } else throw new Exception("No Profile picture found");
    }

    @Transactional
    public void uploadCustomerProfilePicture(String email, String url) throws Exception {
        User user = usersRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));


        // Check if the user has the role of a customer
        if (user.getRole() != Role.CUSTOMER) {
            throw new UserNotFoundException("User is not a Customer");
        }
        if (!url.isEmpty()) {
            String profilePicture = url;

//            UserProfileImage userProfileImage = new UserProfileImage();
//            userProfileImage.setImageData(profilePicture);
//            userProfileImage.setUser(user);
//
//            userProfileImageRepository.save(userProfileImage);
            user.setImageURL(url);
            usersRepository.save(user);

        } else throw new Exception("No Profile picture found");
    }


    public String getProfilePicture(String email) throws Exception {
        User user = usersRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        String profilePicture = user.getImageURL();

//        UserProfileImage userProfileImage = userProfileImageRepository.findByUser(user)
//                .orElseThrow(() -> new Exception("Profile picture not found for user with email: " + email));
//        // Assuming your User entity has a 'profilePicture' field of type byte[]
//        byte[] profilePicture = userProfileImage.getImageData();

        if (profilePicture == null || profilePicture.length() == 0) {
            // Handle cases where there is no profile picture available
            throw new Exception("Profile picture not found for user with email: " + email);
        }
        return profilePicture;
    }

    public String getProfilePicture1(String email) throws Exception {
        User user = usersRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        if (user == null) {
            throw new UserNotFoundException("Customer not found");
        }

        if (user.getRole() != Role.CUSTOMER) {
            throw new UserNotFoundException("User is not a Customer");
        }
        String profilePicture1 = user.getImageURL();

//        UserProfileImage userProfileImage = userProfileImageRepository.findByUser(user)
//                .orElseThrow(() -> new Exception("Profile picture not found for user with email: " + email));
//        // Assuming your User entity has a 'profilePicture' field of type byte[]
//        byte[] profilePicture = userProfileImage.getImageData();

        if (profilePicture1 == null || profilePicture1.length() == 0) {
            // Handle cases where there is no profile picture available
            throw new Exception("Profile picture not found for user with email: " + email);
        }
        return profilePicture1;
    }

    public void assignWeight(String email, double weight) throws Exception {
        Optional<User> userOptional = usersRepository.findByEmail(email);

        if (userOptional.isPresent()) {
            if (userOptional.get().getRole() == Role.CUSTOMER) {
                throw new UserNotFoundException("User is not an employee");
            }
            if(userOptional.get().getAssignedWeight() > 0){
                double newWeight = userOptional.get().getAssignedWeight() + weight;
                userOptional.get().setAssignedWeight(newWeight);
                usersRepository.save(userOptional.get());
            }
            else{
            userOptional.get().setAssignedWeight(weight);
            usersRepository.save(userOptional.get());}
        } else {
            throw new Exception("User with email " + email + "not found");
        }
    }

    public double calculateSalary(Long userId, int month, double pricePerGram) throws Exception {
        // Check if user ID is valid
        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Invalid Month");
        }
        Optional<User> employee = usersRepository.findById(Math.toIntExact(userId));

        if (employee.isEmpty()) {
            throw new Exception("Employee not found");
        }
        if (employee.get().getRole() == Role.CUSTOMER) {
            throw new Exception("User is not an employee");
        }

        List<SalesHistory> employeeRecords = salesHistoryRepository.findAllBySellerId(userId);
        if (employeeRecords.isEmpty()) {
            throw new Exception("No sales history found for the employee");
        }

        // Calculate the sum of weights for the given month
        double totalWeightForMonth = 0.0;
        for (SalesHistory record : employeeRecords) {
            if (record.getDateAndTime().getMonthValue() == month) {
                totalWeightForMonth += record.getTotalWeightSold();
            }
        }

        // Check if any sales were recorded for the specified month
        if (totalWeightForMonth == 0.0) {
            throw new Exception("No sales recorded for the specified month");
        }

        // Calculate the salary
        double salary = totalWeightForMonth * pricePerGram;
        return salary;
    }

    public double calculateSalaryByEmail(String email, int month, double wagePerGram) throws Exception {
        // Check if user ID is valid
        if (email.isBlank()) {
            throw new IllegalArgumentException("Invalid email ID");
        }
        if (month < 1 || month > 12) {

            throw new IllegalArgumentException("Invalid Month");
        }

        Optional<User> employee = usersRepository.findByEmail(email);

        if (employee.isEmpty()) {
            throw new Exception("Employee not found");
        }
        if (employee.get().getRole() == Role.CUSTOMER) {
            throw new Exception("User is not an employee");
        }

        List<SalesHistory> employeeRecords = salesHistoryRepository.findAllBySellerId(employee.get().getId());
        if (employeeRecords.isEmpty()) {
            throw new Exception("No sales history found for the employee");
        }

        // Calculate the sum of weights for the given month
        double totalWeightForMonth = 0.0;
        for (SalesHistory record : employeeRecords) {
            if (record.getDateAndTime().getMonthValue() == month) {
                totalWeightForMonth += record.getTotalWeightSold();
            }
        }

        // Check if any sales were recorded for the specified month
        if (totalWeightForMonth == 0.0) {
            throw new Exception("No sales recorded for the specified month");
        }

        // Calculate the salary
        double salary = totalWeightForMonth * wagePerGram;
        return salary;
    }
}
