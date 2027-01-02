package com.votenow.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * White-box Unit Test cho ValidationUtils (VN-47).
 * - Bao phủ toàn bộ các hàm tiện ích kiểm tra dữ liệu đầu vào của Backend.
 * - Quy ước gắn nhãn phân loại Test Case:
 *     [N] = Normal   (luồng dữ liệu hợp lệ thông thường)
 *     [A] = Abnormal (dữ liệu null, rỗng, sai định dạng, ném ngoại lệ)
 *     [B] = Boundary (giá trị biên min-1, min, max, max+1)
 * - Xem sơ đồ CFG & phép tính Cyclomatic V(G) trong tests/whitebox/WB-COMMON-VALIDATION.md.
 */
class ValidationUtilsTest {

    // =========================================================================
    // 1. validateRequiredText (+ containsControlChars) — 5 đường đi CFG (V(G)=5)
    // =========================================================================

    @Test
    @DisplayName("[A] validateRequiredText - raw null ném VALIDATION_ERROR")
    void validateRequiredText_nullInput_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validateRequiredText("title", null, 3, 10));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    @Test
    @DisplayName("[B] validateRequiredText - độ dài nhỏ hơn minLen (2 < 3) ném lỗi")
    void validateRequiredText_shorterThanMinLen_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validateRequiredText("title", "ab", 3, 10));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    @Test
    @DisplayName("[B] validateRequiredText - độ dài lớn hơn maxLen (11 > 10) ném lỗi")
    void validateRequiredText_longerThanMaxLen_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validateRequiredText("title", "12345678901", 3, 10));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    @Test
    @DisplayName("[A] validateRequiredText - chứa ký tự điều khiển (\\n) ném lỗi")
    void validateRequiredText_containsControlChar_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validateRequiredText("title", "abc\ndef", 3, 10));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    @Test
    @DisplayName("[N] validateRequiredText - chuỗi hợp lệ được trim và trả về đúng")
    void validateRequiredText_validInput_returnsTrimmed() {
        String result = ValidationUtils.validateRequiredText("title", "  VoteNow  ", 3, 10);
        assertEquals("VoteNow", result);
    }

    // =========================================================================
    // 2. normalizeAndValidateEmail
    // =========================================================================

    @Test
    @DisplayName("[N] normalizeAndValidateEmail - email hợp lệ được trim và chuyển chữ thường")
    void normalizeAndValidateEmail_validMixedCase_returnsTrimmedLowercase() {
        String result = ValidationUtils.normalizeAndValidateEmail("  Quyet.Tran@VoteNow.Local  ");
        assertEquals("quyet.tran@votenow.local", result);
    }

    @Test
    @DisplayName("[A] normalizeAndValidateEmail - email null ném lỗi")
    void normalizeAndValidateEmail_null_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.normalizeAndValidateEmail(null));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    @Test
    @DisplayName("[A] normalizeAndValidateEmail - email rỗng/khoảng trắng ném lỗi")
    void normalizeAndValidateEmail_blank_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.normalizeAndValidateEmail("   "));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    @Test
    @DisplayName("[A] normalizeAndValidateEmail - email sai định dạng ném lỗi")
    void normalizeAndValidateEmail_invalidFormat_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.normalizeAndValidateEmail("invalid-email-no-at"));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    @Test
    @DisplayName("[B] normalizeAndValidateEmail - email vượt quá 254 ký tự ném lỗi")
    void normalizeAndValidateEmail_exceedsMax254_throwsError() {
        String tooLongEmail = "a".repeat(245) + "@example.com"; // 257 ký tự > 254
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.normalizeAndValidateEmail(tooLongEmail));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    // =========================================================================
    // 3. validatePassword (biên 7 / 8 / 64 / 65 và null)
    // =========================================================================

    @Test
    @DisplayName("[A] validatePassword - mật khẩu null ném lỗi")
    void validatePassword_null_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validatePassword("password", null));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    @Test
    @DisplayName("[B] validatePassword - biên dưới 7 ký tự (min-1) ném lỗi")
    void validatePassword_length7_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validatePassword("password", "1234567"));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    @Test
    @DisplayName("[B] validatePassword - biên hợp lệ đúng 8 ký tự (min) thành công")
    void validatePassword_length8_passes() {
        assertDoesNotThrow(() -> ValidationUtils.validatePassword("password", "12345678"));
    }

    @Test
    @DisplayName("[B] validatePassword - biên hợp lệ đúng 64 ký tự (max) thành công")
    void validatePassword_length64_passes() {
        assertDoesNotThrow(() -> ValidationUtils.validatePassword("password", "a".repeat(64)));
    }

    @Test
    @DisplayName("[B] validatePassword - biên trên 65 ký tự (max+1) ném lỗi")
    void validatePassword_length65_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validatePassword("password", "a".repeat(65)));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    // =========================================================================
    // 4. validateOptionalText
    // =========================================================================

    @Test
    @DisplayName("[N] validateOptionalText - null trả về null")
    void validateOptionalText_null_returnsNull() {
        assertNull(ValidationUtils.validateOptionalText("description", null, 50));
    }

    @Test
    @DisplayName("[N] validateOptionalText - chuỗi toàn khoảng trắng trả về null")
    void validateOptionalText_blank_returnsNull() {
        assertNull(ValidationUtils.validateOptionalText("description", "   ", 50));
    }

    @Test
    @DisplayName("[N] validateOptionalText - chuỗi hợp lệ trả về đã trim")
    void validateOptionalText_valid_returnsTrimmed() {
        assertEquals("Mo ta", ValidationUtils.validateOptionalText("description", "  Mo ta  ", 50));
    }

    @Test
    @DisplayName("[B] validateOptionalText - vượt quá maxLen ném lỗi")
    void validateOptionalText_exceedsMaxLen_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validateOptionalText("description", "123456", 5));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    // =========================================================================
    // 5. validateSlug
    // =========================================================================

    @Test
    @DisplayName("[N] validateSlug - slug hợp lệ trả về đúng")
    void validateSlug_valid_returnsTrimmed() {
        assertEquals("ct-awards-2026", ValidationUtils.validateSlug("  ct-awards-2026  "));
    }

    @Test
    @DisplayName("[A] validateSlug - slug null ném lỗi")
    void validateSlug_null_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validateSlug(null));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    @Test
    @DisplayName("[A] validateSlug - slug rỗng ném lỗi")
    void validateSlug_blank_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validateSlug("   "));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    @Test
    @DisplayName("[A] validateSlug - slug chứa chữ hoa hoặc dấu -- ném lỗi")
    void validateSlug_invalidPattern_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validateSlug("Invalid--Slug"));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    @Test
    @DisplayName("[B] validateSlug - slug vượt quá 80 ký tự (81) ném lỗi")
    void validateSlug_exceedsMax80_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validateSlug("a".repeat(81)));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    // =========================================================================
    // 6. validateOptionalHttpsUrl
    // =========================================================================

    @Test
    @DisplayName("[N] validateOptionalHttpsUrl - null hoặc rỗng trả về null")
    void validateOptionalHttpsUrl_nullOrBlank_returnsNull() {
        assertNull(ValidationUtils.validateOptionalHttpsUrl("mediaUrl", null, 200));
        assertNull(ValidationUtils.validateOptionalHttpsUrl("mediaUrl", "   ", 200));
    }

    @Test
    @DisplayName("[N] validateOptionalHttpsUrl - HTTPS URL hợp lệ trả về đã trim")
    void validateOptionalHttpsUrl_validHttps_returnsTrimmed() {
        String url = ValidationUtils.validateOptionalHttpsUrl("mediaUrl", "  https://votenow.local/img.png  ", 200);
        assertEquals("https://votenow.local/img.png", url);
    }

    @Test
    @DisplayName("[B] validateOptionalHttpsUrl - URL vượt quá maxLen ném lỗi")
    void validateOptionalHttpsUrl_exceedsMaxLen_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validateOptionalHttpsUrl("mediaUrl", "https://example.com/very-long-path", 20));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    @Test
    @DisplayName("[A] validateOptionalHttpsUrl - dùng http thay vì https ném lỗi")
    void validateOptionalHttpsUrl_httpScheme_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validateOptionalHttpsUrl("mediaUrl", "http://example.com/a.png", 200));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    @Test
    @DisplayName("[A] validateOptionalHttpsUrl - thiếu host (https://) ném lỗi")
    void validateOptionalHttpsUrl_missingHost_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validateOptionalHttpsUrl("mediaUrl", "https:///no-host", 200));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    @Test
    @DisplayName("[A] validateOptionalHttpsUrl - cú pháp URI lỗi (có khoảng trắng) ném lỗi")
    void validateOptionalHttpsUrl_malformedUri_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validateOptionalHttpsUrl("mediaUrl", "https://bad url/test", 200));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    // =========================================================================
    // 7. parseRequiredUtcTimestamp
    // =========================================================================

    @Test
    @DisplayName("[N] parseRequiredUtcTimestamp - chuỗi ISO 8601 hợp lệ trả về đúng Instant")
    void parseRequiredUtcTimestamp_validIsoUtc_returnsInstant() {
        Instant result = ValidationUtils.parseRequiredUtcTimestamp("startAt", " 2026-12-28T10:00:00Z ");
        assertEquals(Instant.parse("2026-12-28T10:00:00Z"), result);
    }

    @Test
    @DisplayName("[A] parseRequiredUtcTimestamp - null hoặc rỗng ném lỗi")
    void parseRequiredUtcTimestamp_nullOrBlank_throwsError() {
        assertThrows(ApiException.class,
                () -> ValidationUtils.parseRequiredUtcTimestamp("startAt", null));
        assertThrows(ApiException.class,
                () -> ValidationUtils.parseRequiredUtcTimestamp("startAt", "   "));
    }

    @Test
    @DisplayName("[A] parseRequiredUtcTimestamp - thiếu múi giờ (không đúng ISO 8601) ném lỗi")
    void parseRequiredUtcTimestamp_missingTimezone_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.parseRequiredUtcTimestamp("startAt", "2026-12-28 10:00:00"));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    // =========================================================================
    // 8. validatePagination (biên page=0/1 và size=0/1/100/101)
    // =========================================================================

    @Test
    @DisplayName("[N] validatePagination - giá trị hợp lệ (page=1, size=20) thành công")
    void validatePagination_validValues_passes() {
        assertDoesNotThrow(() -> ValidationUtils.validatePagination(1, 20));
    }

    @Test
    @DisplayName("[B] validatePagination - page = 0 (< 1) ném lỗi")
    void validatePagination_pageZero_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validatePagination(0, 20));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    @Test
    @DisplayName("[B] validatePagination - size = 0 (< 1) ném lỗi")
    void validatePagination_sizeZero_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validatePagination(1, 0));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    @Test
    @DisplayName("[B] validatePagination - biên trên hợp lệ size = 100 thành công")
    void validatePagination_size100_passes() {
        assertDoesNotThrow(() -> ValidationUtils.validatePagination(1, 100));
    }

    @Test
    @DisplayName("[B] validatePagination - biên trên size = 101 (> 100) ném lỗi")
    void validatePagination_size101_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validatePagination(1, 101));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    // =========================================================================
    // 9. validateSearchQuery
    // =========================================================================

    @Test
    @DisplayName("[N] validateSearchQuery - null trả về null")
    void validateSearchQuery_null_returnsNull() {
        assertNull(ValidationUtils.validateSearchQuery(null));
    }

    @Test
    @DisplayName("[N] validateSearchQuery - chuỗi rỗng/khoảng trắng trả về null")
    void validateSearchQuery_blank_returnsNull() {
        assertNull(ValidationUtils.validateSearchQuery("   "));
    }

    @Test
    @DisplayName("[N] validateSearchQuery - từ khóa hợp lệ trả về đã trim")
    void validateSearchQuery_valid_returnsTrimmed() {
        assertEquals("voter", ValidationUtils.validateSearchQuery("  voter  "));
    }

    @Test
    @DisplayName("[B] validateSearchQuery - từ khóa vượt quá 100 ký tự (101) ném lỗi")
    void validateSearchQuery_exceedsMax100_throwsError() {
        ApiException ex = assertThrows(ApiException.class,
                () -> ValidationUtils.validateSearchQuery("a".repeat(101)));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }

    // =========================================================================
    // 10. deriveDisplayNameFromEmail
    // =========================================================================

    @Test
    @DisplayName("[N] deriveDisplayNameFromEmail - lấy đúng phần tên trước @")
    void deriveDisplayNameFromEmail_normalEmail_returnsLocalPart() {
        assertEquals("quyet.tran", ValidationUtils.deriveDisplayNameFromEmail("quyet.tran@votenow.local"));
    }

    @Test
    @DisplayName("[B] deriveDisplayNameFromEmail - phần trước @ ngắn hơn 2 ký tự trả về Voter")
    void deriveDisplayNameFromEmail_shortLocalPart_returnsVoter() {
        assertEquals("Voter", ValidationUtils.deriveDisplayNameFromEmail("a@votenow.local"));
    }

    @Test
    @DisplayName("[B] deriveDisplayNameFromEmail - phần trước @ dài hơn 100 ký tự bị cắt còn 100")
    void deriveDisplayNameFromEmail_longLocalPart_truncatesTo100() {
        String email = "a".repeat(120) + "@votenow.local";
        String result = ValidationUtils.deriveDisplayNameFromEmail(email);
        assertEquals(100, result.length());
    }
}
