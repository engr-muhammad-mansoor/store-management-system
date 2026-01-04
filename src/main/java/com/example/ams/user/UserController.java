package com.example.ams.user;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PatchMapping("/system-users/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest request, Principal connectedUser) {
        try {
            userService.changePassword(request, connectedUser);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/admin/get-all-users/")
    public ResponseEntity<?> getAllUsers() {
        try {
            List<UsersDTO> usersDTOList = userService.getAllUsers();
            return ResponseEntity.status(HttpStatus.OK).body(usersDTOList);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/admin/get-all-customers/")
    public ResponseEntity<?> getAllCustomers() {
        try {
            List<UsersDTO> customersDTOList = userService.getAllCustomers();
            return ResponseEntity.status(HttpStatus.OK).body(customersDTOList);
        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/system-users/find-user/{id}")
    public ResponseEntity<UsersDTO> getUserById(@PathVariable Long id) {
        try {
            Optional<UsersDTO> user = userService.getUserById(id);
            return user.map(value -> ResponseEntity.status(HttpStatus.OK).body(value)).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(new UsersDTO()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new UsersDTO());
        }
    }

    @GetMapping("/system-users/find-customer/{id}")
    public ResponseEntity<UsersDTO> getCustomerById(@PathVariable Long id) {
        try {
            Optional<UsersDTO> user = userService.getCustomerById(id);
            return user.map(value -> ResponseEntity.status(HttpStatus.OK).body(value)).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(new UsersDTO()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new UsersDTO());
        }
    }

    @PostMapping("/system-users/add-customer/")
    public ResponseEntity<?> createCustomer(@RequestBody UsersDTO userDTO) {
        try {
            UsersDTO createdUserDTO = userService.createCustomer(userDTO);
            return new ResponseEntity<>(createdUserDTO, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("Customer already exists with email or mobile number", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/system-users/add-account-customer/{customerId}/{accountId}")
    public ResponseEntity<String> AssociateAccountToCustomer(@PathVariable(name = "customerId") Long customerId, @PathVariable(name = "accountId") Long accountId) {
        try {
            userService.associateAccount(customerId, accountId);
            return new ResponseEntity<>("Account associated successfully", HttpStatus.OK);
        } catch (UserNotFoundException e) {
            return new ResponseEntity<>("Customer not found", HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Error associating account: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/system-users/add-account-user/{userId}/{accountId}")
    public ResponseEntity<String> AssociateAccountToUser(@PathVariable(name = "userId") Long userId, @PathVariable(name = "accountId") Long accountId) {
        try {
            userService.associateAccount(userId, accountId);
            return new ResponseEntity<>("Account associated successfully", HttpStatus.OK);
        } catch (UserNotFoundException e) {
            return new ResponseEntity<>("User not found", HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Error associating account: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @PutMapping("/admin/update-user/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody UsersDTO updatedUserDTO) {
        try {
            UsersDTO newUpdatedUserDTO = userService.updateUser(id, updatedUserDTO);
            return new ResponseEntity<>(newUpdatedUserDTO, HttpStatus.OK);
        } catch (UserNotFoundException e1) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Error updating user: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @PutMapping("/system-users/update-customer/{id}")
    public ResponseEntity<?> updateCustomer(@PathVariable Long id, @RequestBody UsersDTO updatedUserDTO) throws Exception {
        try {
            UsersDTO newUpdatedUserDTO = userService.updateCustomer(id, updatedUserDTO);
            return new ResponseEntity<>(newUpdatedUserDTO, HttpStatus.OK);
        } catch (UserNotFoundException e1) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Error updating customer: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/admin/delete-user/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok("User deleted successfully");
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error deleting user: " + e.getMessage());
        }
    }

    @DeleteMapping("/admin/delete-customer/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable Long id) {
        try {
            userService.deleteCustomer(id);
            return ResponseEntity.ok("Customer deleted successfully");
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error deleting customer: " + e.getMessage());
        }
    }

    @PostMapping("/admin/{email}/upload-user-profile-picture-link")
    public ResponseEntity<String> uploadProfilePicture(@PathVariable String email, @RequestParam("url") String url) {
        try {
            userService.uploadUserProfilePicture(email, url);
            return new ResponseEntity<>("Profile picture uploaded successfully", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to upload profile picture: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/system-users/{email}/upload-customer-profile-picture-link")
    public ResponseEntity<String> uploadProfilePictures(@PathVariable String email, @RequestParam("url") String url) {
        try {
            userService.uploadCustomerProfilePicture(email, url);
            return new ResponseEntity<>("Profile picture uploaded successfully", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to upload profile picture: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/admin/{email}/user-profile-picture-link")
    public ResponseEntity<?> getProfilePicture(@PathVariable String email) {
        try {
            String profilePicture = userService.getProfilePicture(email);

            // Set content type as image
//            HttpHeaders headers = new HttpHeaders();
//            headers.setContentType(MediaType.IMAGE_JPEG);
//
//            // Create a ByteArrayResource from the profile picture bytes
//            ByteArrayResource resource = new ByteArrayResource(profilePicture);

            // Return the response entity with headers and the resource
            return ResponseEntity.ok().body(profilePicture);
        } catch (Exception e) {
            // Handle exceptions, e.g., user not found, no profile picture, etc.
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/system-users/{email}/customer-profile-picture-link")
    public ResponseEntity<?> getProfilePictures(@PathVariable String email) {
        try {
            String profilePicture = userService.getProfilePicture1(email);

            // Set content type as image
//            HttpHeaders headers = new HttpHeaders();
//            headers.setContentType(MediaType.IMAGE_JPEG);
//
//            // Create a ByteArrayResource from the profile picture bytes
//            ByteArrayResource resource = new ByteArrayResource(profilePicture);

            // Return the response entity with headers and the resource
            return ResponseEntity.ok().body(profilePicture);
        } catch (Exception e) {
            // Handle exceptions, e.g., user not found, no profile picture, etc.
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e);
        }
    }

    @PostMapping("/admin/assign-weight/{email}/{weight}")
    public ResponseEntity<?> assignWeight(@PathVariable String email, @PathVariable double weight) {
        try {
            userService.assignWeight(email, weight);
            return ResponseEntity.ok("Weight assigned to User successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e);
        }
    }

    @GetMapping("/admin/calculate-salary/{userId}/{month}")
    public ResponseEntity<?> calculateSalary(@PathVariable("userId") Long userId, @PathVariable("month") int month, @RequestParam("wagePerGram") double wagePerGram) {
        try {
            double salary = userService.calculateSalary(userId, month, wagePerGram);
            return ResponseEntity.ok("Salary for given month : " + salary);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/admin/calculate-salary-by-email/{email}/{month}")
    public ResponseEntity<?> calculateSalaryByEmail(@PathVariable("email") String email, @PathVariable("month") int month, @RequestParam("wagePerGram") double wagePerGram) {
        try {
            double salary = userService.calculateSalaryByEmail(email, month, wagePerGram);
            return ResponseEntity.ok("Salary for given month : " + salary);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
