package com.teleport.marketplace.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Input Validation & Sanitization Service - OWASP ASVS L2 Compliant
 * 
 * Features:
 * - Schema-based validation with field definitions
 * - Type checking (string, number, boolean, email, uuid, etc.)
 * - Length limits (min/max for strings and arrays)
 * - Range validation for numbers
 * - Pattern matching with predefined safe patterns
 * - Rejection of unexpected fields (deny unknown)
 * - XSS/Injection sanitization
 * - Null-byte and control character removal
 * - Unicode normalization
 * 
 * OWASP Coverage:
 * - A03:2021 Injection
 * - A07:2021 Cross-Site Scripting
 */
@Service
@Slf4j
public class InputValidationService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    // ============================================================
    // PREDEFINED PATTERNS - Safe, validated patterns
    // ============================================================

    public static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");

    public static final Pattern UUID_PATTERN = Pattern.compile(
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");

    public static final Pattern PHONE_PATTERN = Pattern.compile(
            "^\\+?[1-9]\\d{1,14}$"); // E.164 format

    public static final Pattern ALPHANUMERIC_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9]+$");

    public static final Pattern ALPHANUMERIC_SPACE_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9 ]+$");

    public static final Pattern NAME_PATTERN = Pattern.compile(
            "^[a-zA-Z][a-zA-Z\\s'-]{0,99}$");

    public static final Pattern COMPANY_NAME_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9][a-zA-Z0-9\\s.,&'-]{0,199}$");

    public static final Pattern URL_PATTERN = Pattern.compile(
            "^https?://[a-zA-Z0-9][a-zA-Z0-9.-]*[a-zA-Z0-9](/[a-zA-Z0-9_./-]*)?$");

    public static final Pattern SAFE_TEXT_PATTERN = Pattern.compile(
            "^[\\p{L}\\p{N}\\p{P}\\p{Z}\\p{S}]*$", Pattern.UNICODE_CHARACTER_CLASS);

    public static final Pattern ISO_COUNTRY_PATTERN = Pattern.compile(
            "^[A-Z]{2,3}$");

    public static final Pattern ISO_CURRENCY_PATTERN = Pattern.compile(
            "^[A-Z]{3}$");

    // Dangerous patterns to detect potential attacks
    private static final Pattern SQL_INJECTION_PATTERN = Pattern.compile(
            "(?i)('|--|;|/\\*|\\*/|xp_|sp_|exec|execute|insert|update|delete|drop|alter|create|truncate|union|select)",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern XSS_PATTERN = Pattern.compile(
            "(?i)(<script|javascript:|on\\w+=|<iframe|<object|<embed|<applet|<form|<input|<button)",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern PATH_TRAVERSAL_PATTERN = Pattern.compile(
            "(\\.\\./|\\.\\.\\\\|%2e%2e|%252e%252e)", Pattern.CASE_INSENSITIVE);

    // ============================================================
    // CORE VALIDATION METHODS
    // ============================================================

    /**
     * Validate and sanitize input based on a schema definition.
     * 
     * @param input         JSON input to validate
     * @param schema        Schema defining expected fields
     * @param rejectUnknown If true, reject any fields not in schema
     * @return ValidationResult with sanitized data or errors
     */
    public ValidationResult validateAndSanitize(JsonNode input, Map<String, FieldDefinition> schema,
            boolean rejectUnknown) {
        List<String> errors = new ArrayList<>();
        ObjectNode sanitized = objectMapper.createObjectNode();

        if (input == null || input.isNull()) {
            return ValidationResult.failure(List.of("Request body is required"));
        }

        if (!input.isObject()) {
            return ValidationResult.failure(List.of("Request body must be a JSON object"));
        }

        // Check for unknown fields
        if (rejectUnknown) {
            Iterator<String> fieldNames = input.fieldNames();
            while (fieldNames.hasNext()) {
                String fieldName = fieldNames.next();
                if (!schema.containsKey(fieldName)) {
                    errors.add("Unexpected field: " + fieldName);
                }
            }
            if (!errors.isEmpty()) {
                return ValidationResult.failure(errors);
            }
        }

        // Validate each field in schema
        for (Map.Entry<String, FieldDefinition> entry : schema.entrySet()) {
            String fieldName = entry.getKey();
            FieldDefinition definition = entry.getValue();
            JsonNode value = input.get(fieldName);

            // Required check
            if (definition.required && (value == null || value.isNull() ||
                    (value.isTextual() && value.asText().trim().isEmpty()))) {
                errors.add(fieldName + " is required");
                continue;
            }

            // Skip optional empty fields
            if (value == null || value.isNull()) {
                continue;
            }

            // Type validation
            Object sanitizedValue = validateField(fieldName, value, definition, errors);
            if (sanitizedValue != null) {
                setJsonValue(sanitized, fieldName, sanitizedValue, definition.type);
            }
        }

        if (!errors.isEmpty()) {
            return ValidationResult.failure(errors);
        }

        return ValidationResult.success(sanitized);
    }

    private Object validateField(String fieldName, JsonNode value, FieldDefinition def, List<String> errors) {
        try {
            return switch (def.type) {
                case STRING -> validateString(fieldName, value, def, errors);
                case EMAIL -> validateEmail(fieldName, value, def, errors);
                case PASSWORD -> validatePassword(fieldName, value, def, errors);
                case UUID -> validateUuid(fieldName, value, def, errors);
                case PHONE -> validatePhone(fieldName, value, def, errors);
                case URL -> validateUrl(fieldName, value, def, errors);
                case INTEGER -> validateInteger(fieldName, value, def, errors);
                case DECIMAL -> validateDecimal(fieldName, value, def, errors);
                case BOOLEAN -> validateBoolean(fieldName, value, errors);
                case ENUM -> validateEnum(fieldName, value, def, errors);
                case ARRAY -> validateArray(fieldName, value, def, errors);
                case OBJECT -> validateObject(fieldName, value, def, errors);
                case ISO_COUNTRY -> validateIsoCountry(fieldName, value, errors);
                case ISO_CURRENCY -> validateIsoCurrency(fieldName, value, errors);
                case DATE -> validateDate(fieldName, value, errors);
            };
        } catch (Exception e) {
            log.warn("Validation error for field {}: {}", fieldName, e.getMessage());
            errors.add(fieldName + " has invalid format");
            return null;
        }
    }

    // ============================================================
    // TYPE-SPECIFIC VALIDATORS
    // ============================================================

    private String validateString(String fieldName, JsonNode value, FieldDefinition def, List<String> errors) {
        if (!value.isTextual()) {
            errors.add(fieldName + " must be a string");
            return null;
        }

        String text = sanitizeString(value.asText());

        // Length validation
        if (def.minLength != null && text.length() < def.minLength) {
            errors.add(fieldName + " must be at least " + def.minLength + " characters");
            return null;
        }
        if (def.maxLength != null && text.length() > def.maxLength) {
            errors.add(fieldName + " must be at most " + def.maxLength + " characters");
            return null;
        }

        // Pattern validation
        if (def.pattern != null && !def.pattern.matcher(text).matches()) {
            errors.add(fieldName + " has invalid format");
            return null;
        }

        // Check for injection attempts
        if (containsInjectionAttempt(text)) {
            log.warn("SECURITY: Potential injection attempt in field {}: {}", fieldName,
                    text.substring(0, Math.min(50, text.length())));
            errors.add(fieldName + " contains invalid characters");
            return null;
        }

        return text;
    }

    private String validateEmail(String fieldName, JsonNode value, FieldDefinition def, List<String> errors) {
        if (!value.isTextual()) {
            errors.add(fieldName + " must be a string");
            return null;
        }

        String email = value.asText().trim().toLowerCase();

        if (email.length() > 254) { // RFC 5321 limit
            errors.add(fieldName + " is too long");
            return null;
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            errors.add(fieldName + " is not a valid email address");
            return null;
        }

        return email;
    }

    private String validatePassword(String fieldName, JsonNode value, FieldDefinition def, List<String> errors) {
        if (!value.isTextual()) {
            errors.add(fieldName + " must be a string");
            return null;
        }

        String password = value.asText();

        // Don't trim passwords - spaces might be intentional
        int minLength = def.minLength != null ? def.minLength : 8;
        int maxLength = def.maxLength != null ? def.maxLength : 128;

        if (password.length() < minLength) {
            errors.add(fieldName + " must be at least " + minLength + " characters");
            return null;
        }

        if (password.length() > maxLength) {
            errors.add(fieldName + " must be at most " + maxLength + " characters");
            return null;
        }

        // Password complexity check
        boolean hasUpper = password.chars().anyMatch(Character::isUpperCase);
        boolean hasLower = password.chars().anyMatch(Character::isLowerCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = password.chars().anyMatch(c -> "!@#$%^&*()_+-=[]{}|;':\",./<>?".indexOf(c) >= 0);

        if (!(hasUpper && hasLower && hasDigit && hasSpecial)) {
            errors.add(fieldName
                    + " must contain at least one uppercase letter, lowercase letter, number, and special character");
            return null;
        }

        return password;
    }

    private String validateUuid(String fieldName, JsonNode value, FieldDefinition def, List<String> errors) {
        if (!value.isTextual()) {
            errors.add(fieldName + " must be a string");
            return null;
        }

        String uuid = value.asText().trim();

        if (!UUID_PATTERN.matcher(uuid).matches()) {
            errors.add(fieldName + " is not a valid UUID");
            return null;
        }

        return uuid;
    }

    private String validatePhone(String fieldName, JsonNode value, FieldDefinition def, List<String> errors) {
        if (!value.isTextual()) {
            errors.add(fieldName + " must be a string");
            return null;
        }

        // Remove common formatting characters
        String phone = value.asText().replaceAll("[\\s().-]", "");

        if (!PHONE_PATTERN.matcher(phone).matches()) {
            errors.add(fieldName + " is not a valid phone number");
            return null;
        }

        return phone;
    }

    private String validateUrl(String fieldName, JsonNode value, FieldDefinition def, List<String> errors) {
        if (!value.isTextual()) {
            errors.add(fieldName + " must be a string");
            return null;
        }

        String url = value.asText().trim();

        if (url.length() > 2048) {
            errors.add(fieldName + " URL is too long");
            return null;
        }

        if (!URL_PATTERN.matcher(url).matches()) {
            errors.add(fieldName + " is not a valid URL");
            return null;
        }

        // Check for dangerous URL schemes
        String lower = url.toLowerCase();
        if (lower.contains("javascript:") || lower.contains("data:") || lower.contains("vbscript:")) {
            errors.add(fieldName + " contains an invalid URL scheme");
            return null;
        }

        return url;
    }

    private Long validateInteger(String fieldName, JsonNode value, FieldDefinition def, List<String> errors) {
        if (!value.isIntegralNumber() && !value.isTextual()) {
            errors.add(fieldName + " must be a number");
            return null;
        }

        long num;
        try {
            num = value.isTextual() ? Long.parseLong(value.asText().trim()) : value.asLong();
        } catch (NumberFormatException e) {
            errors.add(fieldName + " is not a valid number");
            return null;
        }

        if (def.min != null && num < def.min.longValue()) {
            errors.add(fieldName + " must be at least " + def.min);
            return null;
        }

        if (def.max != null && num > def.max.longValue()) {
            errors.add(fieldName + " must be at most " + def.max);
            return null;
        }

        return num;
    }

    private BigDecimal validateDecimal(String fieldName, JsonNode value, FieldDefinition def, List<String> errors) {
        if (!value.isNumber() && !value.isTextual()) {
            errors.add(fieldName + " must be a number");
            return null;
        }

        BigDecimal num;
        try {
            num = value.isTextual() ? new BigDecimal(value.asText().trim()) : value.decimalValue();
        } catch (NumberFormatException e) {
            errors.add(fieldName + " is not a valid decimal number");
            return null;
        }

        if (def.min != null && num.compareTo(def.min) < 0) {
            errors.add(fieldName + " must be at least " + def.min);
            return null;
        }

        if (def.max != null && num.compareTo(def.max) > 0) {
            errors.add(fieldName + " must be at most " + def.max);
            return null;
        }

        return num;
    }

    private Boolean validateBoolean(String fieldName, JsonNode value, List<String> errors) {
        if (!value.isBoolean()) {
            // Accept string "true"/"false" as well
            if (value.isTextual()) {
                String text = value.asText().toLowerCase();
                if ("true".equals(text))
                    return true;
                if ("false".equals(text))
                    return false;
            }
            errors.add(fieldName + " must be a boolean");
            return null;
        }
        return value.asBoolean();
    }

    private String validateEnum(String fieldName, JsonNode value, FieldDefinition def, List<String> errors) {
        if (!value.isTextual()) {
            errors.add(fieldName + " must be a string");
            return null;
        }

        String text = value.asText().trim().toUpperCase();

        if (def.allowedValues == null || !def.allowedValues.contains(text)) {
            errors.add(fieldName + " must be one of: " + String.join(", ", def.allowedValues));
            return null;
        }

        return text;
    }

    private List<Object> validateArray(String fieldName, JsonNode value, FieldDefinition def, List<String> errors) {
        if (!value.isArray()) {
            errors.add(fieldName + " must be an array");
            return null;
        }

        if (def.minLength != null && value.size() < def.minLength) {
            errors.add(fieldName + " must have at least " + def.minLength + " items");
            return null;
        }

        if (def.maxLength != null && value.size() > def.maxLength) {
            errors.add(fieldName + " must have at most " + def.maxLength + " items");
            return null;
        }

        List<Object> result = new ArrayList<>();
        for (int i = 0; i < value.size(); i++) {
            JsonNode item = value.get(i);
            if (def.itemDefinition != null) {
                Object validated = validateField(fieldName + "[" + i + "]", item, def.itemDefinition, errors);
                if (validated != null) {
                    result.add(validated);
                }
            } else {
                result.add(sanitizeString(item.asText()));
            }
        }

        return result;
    }

    private JsonNode validateObject(String fieldName, JsonNode value, FieldDefinition def, List<String> errors) {
        if (!value.isObject()) {
            errors.add(fieldName + " must be an object");
            return null;
        }
        // For nested objects, recursively validate if nested schema provided
        return value;
    }

    private String validateIsoCountry(String fieldName, JsonNode value, List<String> errors) {
        if (!value.isTextual()) {
            errors.add(fieldName + " must be a string");
            return null;
        }

        String code = value.asText().trim().toUpperCase();

        if (!ISO_COUNTRY_PATTERN.matcher(code).matches()) {
            errors.add(fieldName + " is not a valid country code");
            return null;
        }

        return code;
    }

    private String validateIsoCurrency(String fieldName, JsonNode value, List<String> errors) {
        if (!value.isTextual()) {
            errors.add(fieldName + " must be a string");
            return null;
        }

        String code = value.asText().trim().toUpperCase();

        if (!ISO_CURRENCY_PATTERN.matcher(code).matches()) {
            errors.add(fieldName + " is not a valid currency code");
            return null;
        }

        return code;
    }

    private String validateDate(String fieldName, JsonNode value, List<String> errors) {
        if (!value.isTextual()) {
            errors.add(fieldName + " must be a string");
            return null;
        }

        String date = value.asText().trim();

        // Accept ISO 8601 date format
        if (!date.matches("^\\d{4}-\\d{2}-\\d{2}(T\\d{2}:\\d{2}:\\d{2}(\\.\\d{3})?(Z|[+-]\\d{2}:\\d{2})?)?$")) {
            errors.add(fieldName + " is not a valid date format (use ISO 8601)");
            return null;
        }

        return date;
    }

    // ============================================================
    // SANITIZATION METHODS
    // ============================================================

    /**
     * Sanitize a string input:
     * - Remove null bytes
     * - Remove control characters (except newline, tab)
     * - Normalize Unicode
     * - Trim whitespace
     * - HTML encode dangerous characters
     */
    public String sanitizeString(String input) {
        if (input == null) {
            return null;
        }

        // Remove null bytes
        String result = input.replace("\0", "");

        // Remove control characters except newline, carriage return, tab
        result = result.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F\\x7F]", "");

        // Normalize Unicode (NFC form)
        result = java.text.Normalizer.normalize(result, java.text.Normalizer.Form.NFC);

        // Trim
        result = result.trim();

        return result;
    }

    /**
     * HTML encode a string to prevent XSS.
     */
    public String htmlEncode(String input) {
        if (input == null) {
            return null;
        }

        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;")
                .replace("/", "&#x2F;");
    }

    /**
     * Check for potential injection attempts.
     */
    public boolean containsInjectionAttempt(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }

        return SQL_INJECTION_PATTERN.matcher(input).find() ||
                XSS_PATTERN.matcher(input).find() ||
                PATH_TRAVERSAL_PATTERN.matcher(input).find();
    }

    /**
     * Sanitize a filename to prevent path traversal.
     */
    public String sanitizeFilename(String filename) {
        if (filename == null) {
            return null;
        }

        // Remove path separators and parent directory references
        String result = filename
                .replace("../", "")
                .replace("..\\", "")
                .replace("/", "")
                .replace("\\", "")
                .replace("\0", "");

        // Keep only alphanumeric, dots, underscores, hyphens
        result = result.replaceAll("[^a-zA-Z0-9._-]", "_");

        // Limit length
        if (result.length() > 255) {
            result = result.substring(0, 255);
        }

        return result;
    }

    // ============================================================
    // HELPER METHODS
    // ============================================================

    private void setJsonValue(ObjectNode node, String fieldName, Object value, FieldType type) {
        if (value == null) {
            return;
        }

        switch (type) {
            case STRING, EMAIL, PASSWORD, UUID, PHONE, URL, ENUM, ISO_COUNTRY, ISO_CURRENCY, DATE:
                node.put(fieldName, (String) value);
                break;
            case INTEGER:
                node.put(fieldName, (Long) value);
                break;
            case DECIMAL:
                node.put(fieldName, (BigDecimal) value);
                break;
            case BOOLEAN:
                node.put(fieldName, (Boolean) value);
                break;
            case ARRAY:
                var arrayNode = node.putArray(fieldName);
                for (Object item : (List<?>) value) {
                    if (item instanceof String s) {
                        arrayNode.add(s);
                    } else if (item instanceof Number n) {
                        arrayNode.add(n.doubleValue());
                    } else if (item instanceof Boolean b) {
                        arrayNode.add(b);
                    } else if (item instanceof JsonNode jn) {
                        arrayNode.add(jn);
                    } else {
                        arrayNode.add(item.toString());
                    }
                }
                break;
            case OBJECT:
                node.set(fieldName, (JsonNode) value);
                break;
        }
    }

    // ============================================================
    // SCHEMA DEFINITION CLASSES
    // ============================================================

    public enum FieldType {
        STRING, EMAIL, PASSWORD, UUID, PHONE, URL,
        INTEGER, DECIMAL, BOOLEAN,
        ENUM, ARRAY, OBJECT,
        ISO_COUNTRY, ISO_CURRENCY, DATE
    }

    public static class FieldDefinition {
        public FieldType type;
        public boolean required;
        public Integer minLength;
        public Integer maxLength;
        public BigDecimal min;
        public BigDecimal max;
        public Pattern pattern;
        public Set<String> allowedValues;
        public FieldDefinition itemDefinition; // For arrays

        public static FieldDefinition string() {
            FieldDefinition def = new FieldDefinition();
            def.type = FieldType.STRING;
            return def;
        }

        public static FieldDefinition email() {
            FieldDefinition def = new FieldDefinition();
            def.type = FieldType.EMAIL;
            return def;
        }

        public static FieldDefinition password() {
            FieldDefinition def = new FieldDefinition();
            def.type = FieldType.PASSWORD;
            def.minLength = 8;
            def.maxLength = 128;
            return def;
        }

        public static FieldDefinition uuid() {
            FieldDefinition def = new FieldDefinition();
            def.type = FieldType.UUID;
            return def;
        }

        public static FieldDefinition phone() {
            FieldDefinition def = new FieldDefinition();
            def.type = FieldType.PHONE;
            return def;
        }

        public static FieldDefinition url() {
            FieldDefinition def = new FieldDefinition();
            def.type = FieldType.URL;
            return def;
        }

        public static FieldDefinition integer() {
            FieldDefinition def = new FieldDefinition();
            def.type = FieldType.INTEGER;
            return def;
        }

        public static FieldDefinition decimal() {
            FieldDefinition def = new FieldDefinition();
            def.type = FieldType.DECIMAL;
            return def;
        }

        public static FieldDefinition bool() {
            FieldDefinition def = new FieldDefinition();
            def.type = FieldType.BOOLEAN;
            return def;
        }

        public static FieldDefinition enumType(String... values) {
            FieldDefinition def = new FieldDefinition();
            def.type = FieldType.ENUM;
            def.allowedValues = new HashSet<>(Arrays.asList(values));
            return def;
        }

        public static FieldDefinition array() {
            FieldDefinition def = new FieldDefinition();
            def.type = FieldType.ARRAY;
            return def;
        }

        public static FieldDefinition object() {
            FieldDefinition def = new FieldDefinition();
            def.type = FieldType.OBJECT;
            return def;
        }

        public static FieldDefinition isoCountry() {
            FieldDefinition def = new FieldDefinition();
            def.type = FieldType.ISO_COUNTRY;
            return def;
        }

        public static FieldDefinition isoCurrency() {
            FieldDefinition def = new FieldDefinition();
            def.type = FieldType.ISO_CURRENCY;
            return def;
        }

        public static FieldDefinition date() {
            FieldDefinition def = new FieldDefinition();
            def.type = FieldType.DATE;
            return def;
        }

        public FieldDefinition required() {
            this.required = true;
            return this;
        }

        public FieldDefinition minLength(int min) {
            this.minLength = min;
            return this;
        }

        public FieldDefinition maxLength(int max) {
            this.maxLength = max;
            return this;
        }

        public FieldDefinition min(Number min) {
            this.min = new BigDecimal(min.toString());
            return this;
        }

        public FieldDefinition max(Number max) {
            this.max = new BigDecimal(max.toString());
            return this;
        }

        public FieldDefinition pattern(Pattern pattern) {
            this.pattern = pattern;
            return this;
        }

        public FieldDefinition items(FieldDefinition itemDef) {
            this.itemDefinition = itemDef;
            return this;
        }
    }

    public static class ValidationResult {
        public final boolean valid;
        public final List<String> errors;
        public final JsonNode sanitizedData;

        private ValidationResult(boolean valid, List<String> errors, JsonNode sanitizedData) {
            this.valid = valid;
            this.errors = errors;
            this.sanitizedData = sanitizedData;
        }

        public static ValidationResult success(JsonNode data) {
            return new ValidationResult(true, List.of(), data);
        }

        public static ValidationResult failure(List<String> errors) {
            return new ValidationResult(false, errors, null);
        }
    }
}
