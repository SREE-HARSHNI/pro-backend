package com.example.demo.controller;

import com.example.demo.dto.OfficerRegistrationRequest;
import com.example.demo.dto.OfficerResponse;
import com.example.demo.dto.LocationVisitRequest;
import com.example.demo.dto.LocationVisitResponse;
import com.example.demo.service.OfficerService;
import com.example.demo.service.OtpService;
import com.example.demo.service.LocationVisitService;
import com.example.demo.util.JwtUtil;
import com.example.demo.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/officers")
@CrossOrigin(origins = {
        "https://hospital-managment-frontned-app.vercel.app/",
        "https://hospital-managment-frontned-app.vercel.app/",
        "http://localhost:3000"
}, methods = {
        RequestMethod.GET,
        RequestMethod.POST,
        RequestMethod.PUT,
        RequestMethod.DELETE,
        RequestMethod.OPTIONS
}, allowedHeaders = "*", allowCredentials = "true")
public class OfficerController {

    @Autowired
    private OfficerService officerService;

    @Autowired
    private OtpService otpService;

    @Autowired
    private LocationVisitService locationVisitService;

    @Autowired
    private JwtUtil jwtUtil;

    public OfficerController() {
        System.out.println("🏗️ OfficerController created!");
    }

    // Test endpoint to verify controller is working
    @GetMapping("/test")
    public ResponseEntity<Map<String, String>> test() {
        System.out.println("🧪 Test endpoint called!");
        Map<String, String> response = new HashMap<>();
        response.put("message", "Officer controller is working!");
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }

    // Test OTP endpoint
    @PostMapping("/test-otp")
    public ResponseEntity<Map<String, Object>> testOtp(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();

        System.out.println("🧪 Testing OTP service...");

        try {
            String mobileNumber = request.get("mobileNumber");

            if (mobileNumber == null || mobileNumber.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Mobile number is required");
                return ResponseEntity.badRequest().body(response);
            }

            // Generate test OTP
            String testOtp = otpService.generateOtp();
            System.out.println("🔢 Generated test OTP: " + testOtp);

            // Send OTP
            boolean sent = otpService.sendOtp(mobileNumber, testOtp);

            response.put("success", sent);
            response.put("message", sent ? "Test OTP sent successfully" : "Failed to send test OTP");
            response.put("testOtp", testOtp); // Include OTP in response for testing

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("❌ Error in testOtp: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error testing OTP service: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> registerOfficer(@RequestBody OfficerRegistrationRequest request) {
        Map<String, Object> response = new HashMap<>();

        System.out.println("🚀 OfficerController.registerOfficer called!");
        System.out.println("📝 Request received: " + request.toString());

        try {
            // Validate input
            if (request.getFullName() == null || request.getFullName().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Full name is required");
                return ResponseEntity.badRequest().body(response);
            }

            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Email is required");
                return ResponseEntity.badRequest().body(response);
            }

            if (request.getMobileNumber() == null || request.getMobileNumber().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Mobile number is required");
                return ResponseEntity.badRequest().body(response);
            }

            if (request.getLocations() == null || request.getLocations().isEmpty()) {
                response.put("success", false);
                response.put("message", "At least one location is required");
                return ResponseEntity.badRequest().body(response);
            }

            OfficerResponse officer = officerService.registerOfficer(request);

            response.put("success", true);
            response.put("message", "Officer registered successfully");
            response.put("officer", officer);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "An error occurred while registering officer");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAllOfficers() {
        Map<String, Object> response = new HashMap<>();

        try {
            List<OfficerResponse> officers = officerService.getAllActiveOfficers();

            response.put("success", true);
            response.put("officers", officers);
            response.put("count", officers.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "An error occurred while fetching officers");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getOfficerById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            Optional<OfficerResponse> officer = officerService.getOfficerById(id);

            if (officer.isPresent()) {
                response.put("success", true);
                response.put("officer", officer.get());
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Officer not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "An error occurred while fetching officer");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/location/{location}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getOfficersByLocation(@PathVariable String location) {
        Map<String, Object> response = new HashMap<>();

        try {
            List<OfficerResponse> officers = officerService.getOfficersByLocation(location);

            response.put("success", true);
            response.put("officers", officers);
            response.put("location", location);
            response.put("count", officers.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "An error occurred while fetching officers by location");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /*
     * @PutMapping("/{id}")
     * 
     * @PreAuthorize("hasRole('ADMIN')")
     * public ResponseEntity<Map<String, Object>> updateOfficer(@PathVariable Long
     * id,
     * 
     * @RequestBody OfficerRegistrationRequest request) {
     * Map<String, Object> response = new HashMap<>();
     * 
     * try {
     * OfficerResponse officer = officerService.updateOfficer(id, request);
     * 
     * response.put("success", true);
     * response.put("message", "Officer updated successfully");
     * response.put("officer", officer);
     * 
     * return ResponseEntity.ok(response);
     * 
     * } catch (RuntimeException e) {
     * response.put("success", false);
     * response.put("message", e.getMessage());
     * return ResponseEntity.badRequest().body(response);
     * } catch (Exception e) {
     * response.put("success", false);
     * response.put("message", "An error occurred while updating officer");
     * return
     * ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
     * }
     * }
     */

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> deactivateOfficer(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            officerService.deactivateOfficer(id);

            response.put("success", true);
            response.put("message", "Officer deactivated successfully");

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "An error occurred while deactivating officer");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> activateOfficer(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            officerService.activateOfficer(id);

            response.put("success", true);
            response.put("message", "Officer activated successfully");

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "An error occurred while activating officer");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // Officer Login Endpoints
    @PostMapping("/login/check-mobile")
    public ResponseEntity<Map<String, Object>> checkMobile(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();

        System.out.println("📱 OfficerController.checkMobile called!");
        System.out.println("📦 Request body: " + request);

        try {
            String mobileNumber = request.get("mobileNumber");
            System.out.println("📱 Mobile number received: " + mobileNumber);

            if (mobileNumber == null || mobileNumber.trim().isEmpty()) {
                System.out.println("❌ Mobile number is null or empty");
                response.put("success", false);
                response.put("message", "Mobile number is required");
                return ResponseEntity.badRequest().body(response);
            }

            System.out.println("🔍 Checking if officer exists...");
            boolean exists = officerService.checkOfficerExists(mobileNumber);
            System.out.println("🔍 Officer exists: " + exists);

            if (!exists) {
                System.out.println("❌ No officer found with mobile: " + mobileNumber);
                response.put("success", false);
                response.put("message", "No officer found with this mobile number");
                return ResponseEntity.badRequest().body(response);
            }

            // Check if password is set
            System.out.println("🔐 Checking if password is set...");
            boolean passwordSet = officerService.isPasswordSet(mobileNumber);
            System.out.println("🔐 Password set: " + passwordSet);

            response.put("success", true);
            response.put("passwordSet", passwordSet);

            if (passwordSet) {
                response.put("message", "Please enter your password to login");
                response.put("nextStep", "password");
            } else {
                response.put("message", "Please set your password for first-time login");
                response.put("nextStep", "setPassword");
            }

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            System.err.println("Error in checkMobile: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "An error occurred while processing your request");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/login/set-password")
    public ResponseEntity<Map<String, Object>> setPassword(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();

        System.out.println("🔐 OfficerController.setPassword called!");
        System.out.println("📦 Request body: " + request);

        try {
            String mobileNumber = request.get("mobileNumber");
            String password = request.get("password");
            String retypePassword = request.get("retypePassword");

            System.out.println("📱 Mobile: " + mobileNumber);

            if (mobileNumber == null || mobileNumber.trim().isEmpty()) {
                System.out.println("❌ Mobile number is missing");
                response.put("success", false);
                response.put("message", "Mobile number is required");
                return ResponseEntity.badRequest().body(response);
            }

            if (password == null || password.trim().isEmpty()) {
                System.out.println("❌ Password is missing");
                response.put("success", false);
                response.put("message", "Password is required");
                return ResponseEntity.badRequest().body(response);
            }

            if (retypePassword == null || retypePassword.trim().isEmpty()) {
                System.out.println("❌ Retype password is missing");
                response.put("success", false);
                response.put("message", "Please retype your password");
                return ResponseEntity.badRequest().body(response);
            }

            System.out.println("🔍 Setting password...");
            boolean passwordSet = officerService.setOfficerPassword(mobileNumber, password, retypePassword);
            System.out.println("✅ Password set successfully!");

            response.put("success", true);
            response.put("message", "Password set successfully! You can now login.");

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            System.err.println("Error in setPassword: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "An error occurred while setting password");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/login/verify-password")
    public ResponseEntity<Map<String, Object>> verifyPassword(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();

        System.out.println("🔓 OfficerController.verifyPassword called!");
        System.out.println("📦 Request body: " + request);

        try {
            String mobileNumber = request.get("mobileNumber");
            String password = request.get("password");

            System.out.println("📱 Mobile: " + mobileNumber);

            if (mobileNumber == null || mobileNumber.trim().isEmpty()) {
                System.out.println("❌ Mobile number is missing");
                response.put("success", false);
                response.put("message", "Mobile number is required");
                return ResponseEntity.badRequest().body(response);
            }

            if (password == null || password.trim().isEmpty()) {
                System.out.println("❌ Password is missing");
                response.put("success", false);
                response.put("message", "Password is required");
                return ResponseEntity.badRequest().body(response);
            }

            System.out.println("🔍 Verifying password...");
            OfficerResponse officer = officerService.loginWithPassword(mobileNumber, password);
            System.out.println("✅ Login successful!");
            System.out.println("👮‍♂️ Officer details: " + officer);

            // Generate JWT token
            String token = jwtUtil.generateOfficerToken(mobileNumber, officer.getId());
            System.out.println("🔑 Generated JWT token for officer: " + officer.getId());

            response.put("success", true);
            response.put("message", "Login successful");
            response.put("officer", officer);
            response.put("token", token);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            System.err.println("Error in verifyPassword: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "An error occurred while verifying password");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // Check Fast2SMS Wallet Balance
    @PostMapping("/check-wallet")
    public ResponseEntity<Map<String, Object>> checkWallet() {
        Map<String, Object> response = new HashMap<>();

        System.out.println("💰 Checking Fast2SMS wallet balance...");

        try {
            // Use the OtpService method instead of creating RestTemplate here
            boolean walletCheck = otpService.checkWalletBalance();
            String apiKeyStatus = otpService.getApiKeyStatus();

            response.put("success", walletCheck);
            response.put("apiKeyStatus", apiKeyStatus);
            response.put("message", walletCheck ? "Wallet check completed successfully" : "Wallet check failed");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("❌ Error checking wallet: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error checking wallet: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // Check SMS Delivery Status
    @PostMapping("/check-sms-delivery")
    public ResponseEntity<Map<String, Object>> checkSmsDelivery() {
        Map<String, Object> response = new HashMap<>();
        try {
            System.out.println("📊 === SMS DELIVERY CHECK REQUEST ===");

            String deliveryStatus = otpService.checkSmsDeliveryStatus();

            response.put("success", true);
            response.put("deliveryStatus", deliveryStatus);
            response.put("message", "SMS delivery check completed");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("❌ SMS delivery check error: " + e.getMessage());
            response.put("success", false);
            response.put("message", "SMS delivery check failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // Test Real SMS
    @PostMapping("/test-real-sms")
    public ResponseEntity<Map<String, Object>> testRealSms(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String mobileNumber = request.get("mobileNumber");
            System.out.println("🧪 === REAL SMS TEST REQUEST ===");
            System.out.println("Mobile: " + mobileNumber);

            if (mobileNumber == null || mobileNumber.isEmpty()) {
                response.put("success", false);
                response.put("message", "Mobile number is required");
                return ResponseEntity.badRequest().body(response);
            }

            boolean testResult = otpService.testSmsWithRealNumber(mobileNumber);

            response.put("success", testResult);
            response.put("message", testResult ? "Test SMS sent successfully! Check your phone."
                    : "Test SMS failed - check console logs");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("❌ Real SMS test error: " + e.getMessage());
            response.put("success", false);
            response.put("message", "Test failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // ==================== LOCATION VISIT ENDPOINTS ====================

    // Get officer's assigned locations with status
    @GetMapping("/{officerId}/locations")
    public ResponseEntity<Map<String, Object>> getOfficerLocations(@PathVariable Long officerId) {
        Map<String, Object> response = new HashMap<>();

        try {
            System.out.println("📍 Getting locations for officer: " + officerId);

            List<LocationVisitService.LocationStatus> locationStatus = locationVisitService
                    .getOfficerLocationStatus(officerId);

            response.put("success", true);
            response.put("locations", locationStatus);
            response.put("message", "Locations retrieved successfully");

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            System.err.println("❌ Error getting officer locations: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "An error occurred while fetching locations");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // Save location visit form
    @PostMapping("/visits")
    public ResponseEntity<Map<String, Object>> saveLocationVisit(@RequestBody LocationVisitRequest request) {
        Map<String, Object> response = new HashMap<>();

        try {
            System.out.println("💾 === FORM SUBMISSION DEBUG ===");
            System.out.println("📋 Request: " + request);
            System.out.println("📋 Form Data: " + request.getFormData());
            System.out.println("📍 Location: " + request.getLocation());
            System.out.println("📄 Form Type: " + request.getFormType());
            System.out.println("👮‍♂️ Officer ID: " + request.getOfficerId());

            LocationVisitResponse visit = locationVisitService.saveLocationVisit(request);

            response.put("success", true);
            response.put("visitId", visit.getId());
            response.put("message", "Form saved successfully");
            response.put("data", visit);

            System.out.println("✅ Form submission successful! Visit ID: " + visit.getId());
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            System.err.println("❌ Runtime error: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            System.err.println("❌ Error saving location visit: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "An error occurred while saving the form: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // Submit location visit form
    @PostMapping("/visits/{visitId}/submit")
    public ResponseEntity<Map<String, Object>> submitLocationVisit(@PathVariable Long visitId) {
        Map<String, Object> response = new HashMap<>();

        try {
            System.out.println("📤 Submitting location visit: " + visitId);

            LocationVisitResponse visit = locationVisitService.submitLocationVisit(visitId);

            response.put("success", true);
            response.put("visit", visit);
            response.put("message", "Form submitted successfully");

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            System.err.println("❌ Error submitting location visit: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "An error occurred while submitting the form");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // Get officer's visits
    @GetMapping("/{officerId}/visits")
    public ResponseEntity<Map<String, Object>> getOfficerVisits(@PathVariable Long officerId) {
        Map<String, Object> response = new HashMap<>();

        try {
            System.out.println("📋 Getting visits for officer: " + officerId);

            List<LocationVisitResponse> visits = locationVisitService.getVisitsByOfficer(officerId);

            response.put("success", true);
            response.put("visits", visits);
            response.put("count", visits.size());
            response.put("message", "Visits retrieved successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("❌ Error getting officer visits: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "An error occurred while fetching visits");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // Get visits by location
    @GetMapping("/{officerId}/visits/location/{location}")
    public ResponseEntity<Map<String, Object>> getVisitsByLocation(@PathVariable Long officerId,
            @PathVariable String location) {
        Map<String, Object> response = new HashMap<>();

        try {
            System.out.println("📋 Getting visits for officer: " + officerId + ", location: " + location);

            List<LocationVisitResponse> visits = locationVisitService.getVisitsByOfficerAndLocation(officerId,
                    location);

            response.put("success", true);
            response.put("visits", visits);
            response.put("location", location);
            response.put("count", visits.size());
            response.put("message", "Visits retrieved successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("❌ Error getting visits by location: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "An error occurred while fetching visits");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // Update visit form data
    @PutMapping("/visits/{visitId}")
    public ResponseEntity<Map<String, Object>> updateVisitFormData(@PathVariable Long visitId,
            @RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            String formData = request.get("formData");
            System.out.println("✏️ Updating form data for visit: " + visitId);

            LocationVisitResponse visit = locationVisitService.updateVisitFormData(visitId, formData);

            response.put("success", true);
            response.put("visit", visit);
            response.put("message", "Form updated successfully");

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            System.err.println("❌ Error updating visit form data: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "An error occurred while updating the form");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // Delete visit
    @DeleteMapping("/visits/{visitId}")
    public ResponseEntity<Map<String, Object>> deleteVisit(@PathVariable Long visitId) {
        Map<String, Object> response = new HashMap<>();

        try {
            System.out.println("🗑️ Deleting visit: " + visitId);

            locationVisitService.deleteVisit(visitId);

            response.put("success", true);
            response.put("message", "Form deleted successfully");

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            System.err.println("❌ Error deleting visit: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "An error occurred while deleting the form");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get all SASA KPI assessments - Debug endpoint
     */
    @GetMapping("/sasa-kpis/debug")
    public ResponseEntity<Map<String, Object>> getAllSasaKpisDebug() {
        Map<String, Object> response = new HashMap<>();

        try {
            System.out.println("📋 Getting all SASA KPI assessments for debugging");

            List<com.example.demo.entity.SasaKpi> sasaKpis = locationVisitService.getAllSasaKpis();

            response.put("success", true);
            response.put("data", sasaKpis);
            response.put("count", sasaKpis.size());
            response.put("message", "Found " + sasaKpis.size() + " SASA KPI assessments");

            System.out.println("✅ Found " + sasaKpis.size() + " SASA KPI assessments");

            if (sasaKpis.size() > 0) {
                for (com.example.demo.entity.SasaKpi assessment : sasaKpis) {
                    System.out.println("📋 SASA KPI Assessment ID: " + assessment.getId() +
                            " - Location: " + assessment.getLocation() +
                            " - Sequence: " + assessment.getSubmissionSequence() +
                            " - Compliance: " + assessment.getCompliancePercentage() + "%" +
                            " - Submitted: " + assessment.getSubmittedAt());
                }
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("❌ Error getting SASA KPI assessments: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "An error occurred while getting SASA KPI assessments: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get all ESI Med-9 forms - Debug endpoint
     */
    @GetMapping("/esi-med9/debug")
    public ResponseEntity<Map<String, Object>> getAllEsiMed9Debug() {
        Map<String, Object> response = new HashMap<>();

        try {
            System.out.println("🏥 Getting all ESI Med-9 forms for debugging");

            List<com.example.demo.entity.EsiMed9> esiMed9Forms = locationVisitService.getAllEsiMed9Forms();

            response.put("success", true);
            response.put("data", esiMed9Forms);
            response.put("count", esiMed9Forms.size());
            response.put("message", "Found " + esiMed9Forms.size() + " ESI Med-9 forms");

            System.out.println("✅ Found " + esiMed9Forms.size() + " ESI Med-9 forms");

            if (esiMed9Forms.size() > 0) {
                for (com.example.demo.entity.EsiMed9 form : esiMed9Forms) {
                    System.out.println("🏥 ESI Med-9 Form ID: " + form.getId() +
                            " - Institution: " + form.getInstitutionName() +
                            " - Location: " + form.getLocation() +
                            " - Month: " + form.getMonth() +
                            " - Total Patients: " + form.getTotalPatients() +
                            " - Submitted: " + form.getSubmittedAt());
                }
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("❌ Error getting ESI Med-9 forms: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "An error occurred while getting ESI Med-9 forms: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get all KPI reports - Debug endpoint
     */
    @GetMapping("/kpi-reports/debug")
    public ResponseEntity<Map<String, Object>> getAllKpiReportsDebug() {
        Map<String, Object> response = new HashMap<>();

        try {
            System.out.println("📊 Getting all KPI reports for debugging");

            List<com.example.demo.entity.KpiReport> kpiReports = locationVisitService.getAllKpiReports();

            response.put("success", true);
            response.put("data", kpiReports);
            response.put("count", kpiReports.size());
            response.put("message", "Found " + kpiReports.size() + " KPI reports");

            System.out.println("✅ Found " + kpiReports.size() + " KPI reports");

            if (kpiReports.size() > 0) {
                for (com.example.demo.entity.KpiReport report : kpiReports) {
                    System.out.println("📊 KPI Report ID: " + report.getId() +
                            " - Location: " + report.getLocation() +
                            " - Sequence: " + report.getSubmissionSequence() +
                            " - Submitted: " + report.getSubmittedAt());
                }
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("❌ Error getting KPI reports: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "An error occurred while getting KPI reports: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get all KPI reports
     */
    @GetMapping("/kpi-reports")
    public ResponseEntity<Map<String, Object>> getAllKpiReports() {
        Map<String, Object> response = new HashMap<>();

        try {
            System.out.println("📊 Getting all KPI reports");

            List<com.example.demo.entity.KpiReport> kpiReports = locationVisitService.getAllKpiReports();

            response.put("success", true);
            response.put("data", kpiReports);
            response.put("count", kpiReports.size());

            System.out.println("✅ Found " + kpiReports.size() + " KPI reports");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("❌ Error getting KPI reports: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "An error occurred while getting KPI reports");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
