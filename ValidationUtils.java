package dataaccess;

import java.util.regex.Pattern;
import java.util.List;
import java.util.ArrayList;
import java.util.Collection;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;


public class ValidationUtils {
    

    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^[\\+]?[1-9][0-9]{0,15}$");

    
    private static final Pattern USERNAME_PATTERN = 
        Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    
    private static final Pattern PASSWORD_PATTERN = 
        Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$");
    
    private static final Pattern CARD_NUMBER_PATTERN = 
        Pattern.compile("^[0-9]{13,19}$");
    
    private static final Pattern CVV_PATTERN = 
        Pattern.compile("^[0-9]{3,4}$");
    
    private static final Pattern ZIP_CODE_PATTERN = 
        Pattern.compile("^[0-9]{5}(-[0-9]{4})?$");
    
    private static final Pattern CURRENCY_PATTERN = 
        Pattern.compile("^[0-9]+(\\.[0-9]{1,2})?$");

    public static void validatePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new ValidationException(fieldName + " must be positive, got: " + value);
        }
    }
    
    public static void validatePositive(long value, String fieldName) {
        if (value <= 0) {
            throw new ValidationException(fieldName + " must be positive, got: " + value);
        }
    }
    
    public static void validateNotNegative(double value, String fieldName) {
        if (value < 0) {
            throw new ValidationException(fieldName + " cannot be negative, got: " + value);
        }
    }
    
    public static void validatePositive(double value, String fieldName) {
        if (value <= 0) {
            throw new ValidationException(fieldName + " must be positive, got: " + value);
        }
    }
    
    public static void validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be null or empty");
        }
    }
    
    public static void validateNotNull(Object value, String fieldName) {
        if (value == null) {
            throw new ValidationException(fieldName + " cannot be null");
        }
    }

    public static void validateValidStatus(String status, String fieldName) {
        validateNotEmpty(status, fieldName);
        if (!isValidStatus(status)) {
            throw new ValidationException(fieldName + " must be one of: Active, Frozen, Closed, got: " + status);
        }
    }
    
    public static void validateValidTransactionStatus(String status, String fieldName) {
        validateNotEmpty(status, fieldName);
        if (!isValidTransactionStatus(status)) {
            throw new ValidationException(fieldName + " must be one of: Pending, Completed, Failed, Reversed, got: " + status);
        }
    }
    
    public static void validateValidRole(String role, String fieldName) {
        validateNotEmpty(role, fieldName);
        if (!isValidRole(role)) {
            throw new ValidationException(fieldName + " must be one of: Customer, Employee, Manager, got: " + role);
        }
    }
    
    public static void validateValidAccountType(String accountType, String fieldName) {
        validateNotEmpty(accountType, fieldName);
        if (!isValidAccountType(accountType)) {
            throw new ValidationException(fieldName + " must be one of: Savings, Checking, Business, Student, Senior, got: " + accountType);
        }
    }
    
    public static void validateValidPaymentMethod(String paymentMethod, String fieldName) {
        validateNotEmpty(paymentMethod, fieldName);
        if (!isValidPaymentMethod(paymentMethod)) {
            throw new ValidationException(fieldName + " must be one of: Cash, Card, Transfer, Check, Online, got: " + paymentMethod);
        }
    }

    public static void validateEmail(String email, String fieldName) {
        validateNotEmpty(email, fieldName);
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException(fieldName + " must be a valid email address, got: " + email);
        }
    }
    
    public static void validatePhoneNumber(String phone, String fieldName) {
        validateNotEmpty(phone, fieldName);
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new ValidationException(fieldName + " must be a valid phone number, got: " + phone);
        }
    }
    
    public static void validateUsername(String username, String fieldName) {
        validateNotEmpty(username, fieldName);
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new ValidationException(fieldName + " must be 3-20 characters long and contain only letters, numbers, and underscores, got: " + username);
        }
    }
    
    public static void validatePassword(String password, String fieldName) {
        validateNotEmpty(password, fieldName);
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            throw new ValidationException(fieldName + " must be at least 8 characters long and contain at least one digit, one lowercase letter, one uppercase letter, and one special character");
        }
    }
    
    public static void validateCardNumber(String cardNumber, String fieldName) {
        validateNotEmpty(cardNumber, fieldName);
        String cleanNumber = cardNumber.replaceAll("[^0-9]", "");
        if (!CARD_NUMBER_PATTERN.matcher(cleanNumber).matches()) {
            throw new ValidationException(fieldName + " must be a valid card number (13-19 digits), got: " + cardNumber);
        }
    }
    
    public static void validateCVV(String cvv, String fieldName) {
        validateNotEmpty(cvv, fieldName);
        if (!CVV_PATTERN.matcher(cvv).matches()) {
            throw new ValidationException(fieldName + " must be a valid CVV (3-4 digits), got: " + cvv);
        }
    }
    
    public static void validateZipCode(String zipCode, String fieldName) {
        validateNotEmpty(zipCode, fieldName);
        if (!ZIP_CODE_PATTERN.matcher(zipCode).matches()) {
            throw new ValidationException(fieldName + " must be a valid ZIP code (5 or 9 digits), got: " + zipCode);
        }
    }
    
    public static void validateCurrencyFormat(String amount, String fieldName) {
        validateNotEmpty(amount, fieldName);
        if (!CURRENCY_PATTERN.matcher(amount).matches()) {
            throw new ValidationException(fieldName + " must be a valid currency amount (up to 2 decimal places), got: " + amount);
        }
    }

    public static void validateLength(String value, int minLength, int maxLength, String fieldName) {
        validateNotEmpty(value, fieldName);
        if (value.length() < minLength || value.length() > maxLength) {
            throw new ValidationException(fieldName + " must be between " + minLength + " and " + maxLength + " characters long, got: " + value.length());
        }
    }
    
    public static void validateRange(int value, int min, int max, String fieldName) {
        if (value < min || value > max) {
            throw new ValidationException(fieldName + " must be between " + min + " and " + max + ", got: " + value);
        }
    }
    
    public static void validateRange(double value, double min, double max, String fieldName) {
        if (value < min || value > max) {
            throw new ValidationException(fieldName + " must be between " + min + " and " + max + ", got: " + value);
        }
    }
    
    public static void validateNotEmpty(Collection<?> collection, String fieldName) {
        validateNotNull(collection, fieldName);
        if (collection.isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty");
        }
    }

    public static void validateFutureDate(LocalDate date, String fieldName) {
        validateNotNull(date, fieldName);
        if (date.isBefore(LocalDate.now())) {
            throw new ValidationException(fieldName + " must be in the future, got: " + date);
        }
    }
    
    public static void validatePastDate(LocalDate date, String fieldName) {
        validateNotNull(date, fieldName);
        if (date.isAfter(LocalDate.now())) {
            throw new ValidationException(fieldName + " must be in the past, got: " + date);
        }
    }
    
    public static void validateDateString(String dateString, String fieldName) {
        validateNotEmpty(dateString, fieldName);
        try {
            LocalDate.parse(dateString);
        } catch (DateTimeParseException e) {
            throw new ValidationException(fieldName + " must be a valid date in YYYY-MM-DD format, got: " + dateString);
        }
    }

    public static void validateTransactionAmount(double amount, String fieldName) {
        validateNotNegative(Math.abs(amount), fieldName);
        if (Math.abs(amount) > 1000000) { // $1 million limit
            throw new ValidationException(fieldName + " exceeds maximum transaction limit of $1,000,000, got: " + amount);
        }
        if (Math.abs(amount) < 0.01) { // Minimum 1 cent
            throw new ValidationException(fieldName + " must be at least $0.01, got: " + amount);
        }
    }
    
    public static void validateInterestRate(double rate, String fieldName) {
        validateRange(rate, 0.0, 0.30, fieldName); // 0% to 30%
    }
    
    public static void validateEquals(Object value1, Object value2, String fieldName1, String fieldName2) {
        if (value1 == null && value2 == null) return;
        if (value1 == null || !value1.equals(value2)) {
            throw new ValidationException(fieldName1 + " must equal " + fieldName2 + ", got: " + value1 + " and " + value2);
        }
    }
    
    public static void validateNoDuplicates(List<?> list, String fieldName) {
        validateNotNull(list, fieldName);
        if (list.size() != list.stream().distinct().count()) {
            throw new ValidationException(fieldName + " contains duplicate values");
        }
    }

    
    private static boolean isValidStatus(String status) {
        return "Active".equalsIgnoreCase(status) || 
               "Frozen".equalsIgnoreCase(status) || 
               "Closed".equalsIgnoreCase(status);
    }
    
    private static boolean isValidTransactionStatus(String status) {
        return "Pending".equalsIgnoreCase(status) || 
               "Completed".equalsIgnoreCase(status) || 
               "Failed".equalsIgnoreCase(status) ||
               "Reversed".equalsIgnoreCase(status);
    }
    
    private static boolean isValidRole(String role) {
        return "Customer".equalsIgnoreCase(role) || 
               "Employee".equalsIgnoreCase(role) || 
               "Manager".equalsIgnoreCase(role);
    }
    
    private static boolean isValidAccountType(String accountType) {
        return "Savings".equalsIgnoreCase(accountType) || 
               "Checking".equalsIgnoreCase(accountType) || 
               "Business".equalsIgnoreCase(accountType) ||
               "Student".equalsIgnoreCase(accountType) ||
               "Senior".equalsIgnoreCase(accountType);
    }
    
    private static boolean isValidPaymentMethod(String paymentMethod) {
        return "Cash".equalsIgnoreCase(paymentMethod) || 
               "Card".equalsIgnoreCase(paymentMethod) || 
               "Transfer".equalsIgnoreCase(paymentMethod) ||
               "Check".equalsIgnoreCase(paymentMethod) ||
               "Online".equalsIgnoreCase(paymentMethod);
    }
    
    public static boolean isValidLuhn(String cardNumber) {
        String cleanNumber = cardNumber.replaceAll("[^0-9]", "");
        
        int sum = 0;
        boolean alternate = false;
        for (int i = cleanNumber.length() - 1; i >= 0; i--) {
            int n = Integer.parseInt(cleanNumber.substring(i, i + 1));
            if (alternate) {
                n *= 2;
                if (n > 9) {
                    n = (n % 10) + 1;
                }
            }
            sum += n;
            alternate = !alternate;
        }
        return (sum % 10 == 0);
    }
    
    public static boolean isValidEmail(String email) {
        try {
            validateEmail(email, "Email");
            return true;
        } catch (ValidationException e) {
            return false;
        }
    }
    
    public static ValidationResult validateAll(Runnable... validations) {
        ValidationResult result = new ValidationResult();
        for (Runnable validation : validations) {
            try {
                validation.run();
            } catch (ValidationException e) {
                result.addError(e.getMessage());
            }
        }
        return result;
    }
}

class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
    
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}

class ValidationResult {
    private final List<String> errors = new ArrayList<>();
    
    public void addError(String error) {
        errors.add(error);
    }
    
    public boolean isValid() {
        return errors.isEmpty();
    }
    
    public List<String> getErrors() {
        return new ArrayList<>(errors);
    }
    
    public String getErrorMessage() {
        return String.join("; ", errors);
    }
    
    public void throwIfInvalid() {
        if (!isValid()) {
            throw new ValidationException(getErrorMessage());
        }
    }
}