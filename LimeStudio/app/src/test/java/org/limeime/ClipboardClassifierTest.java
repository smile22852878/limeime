package org.limeime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.limeime.clipboard.ClipboardClassifier;

public class ClipboardClassifierTest {

    @Test
    public void detectsPhoneNumbers() {
        assertEquals(ClipboardClassifier.PHONE, ClipboardClassifier.category("0912345678"));
        assertEquals(ClipboardClassifier.PHONE, ClipboardClassifier.category("0912-345-678"));
        assertEquals(ClipboardClassifier.PHONE, ClipboardClassifier.category("(02) 2345-6789"));
        assertEquals(ClipboardClassifier.PHONE, ClipboardClassifier.category("+886 912 345 678"));
    }

    @Test
    public void detectsUrls() {
        assertEquals(ClipboardClassifier.URL, ClipboardClassifier.category("https://example.com/a?b=1"));
        assertEquals(ClipboardClassifier.URL, ClipboardClassifier.category("http://x.tw"));
        assertEquals(ClipboardClassifier.URL, ClipboardClassifier.category("www.google.com"));
    }

    @Test
    public void detectsEmail() {
        assertEquals(ClipboardClassifier.EMAIL, ClipboardClassifier.category("abc.def@gmail.com"));
        assertEquals(ClipboardClassifier.EMAIL, ClipboardClassifier.category(" me@x.com.tw "));
    }

    @Test
    public void otherTextIsOther() {
        assertEquals(ClipboardClassifier.OTHER, ClipboardClassifier.category("妙妙，生日快樂"));
        assertEquals(ClipboardClassifier.OTHER, ClipboardClassifier.category("6pf8"));
        assertEquals(ClipboardClassifier.OTHER, ClipboardClassifier.category("請打 0912345678 給我"));
        assertEquals(ClipboardClassifier.OTHER, ClipboardClassifier.category("123"));
        assertEquals(ClipboardClassifier.OTHER, ClipboardClassifier.category(null));
    }

    @Test
    public void verificationCodesAreNotRecorded() {
        assertTrue(ClipboardClassifier.isVerificationCode("1234"));
        assertTrue(ClipboardClassifier.isVerificationCode(" 834921 "));
        assertTrue(ClipboardClassifier.isVerificationCode("您的驗證碼為 834921，請於 5 分鐘內輸入"));
        assertTrue(ClipboardClassifier.isVerificationCode("Your verification code is 55688123"));
        assertTrue(ClipboardClassifier.isVerificationCode("OTP: 4821"));
        assertTrue(ClipboardClassifier.isVerificationCode("認證碼：123456"));
    }

    @Test
    public void normalTextIsNotVerificationCode() {
        assertFalse(ClipboardClassifier.isVerificationCode("55688"));      // 只有數字時，驗證碼通常是 4 或 6 碼
        assertFalse(ClipboardClassifier.isVerificationCode("0912345678")); // 電話
        assertFalse(ClipboardClassifier.isVerificationCode("123"));
        assertFalse(ClipboardClassifier.isVerificationCode("驗證碼收不到怎麼辦"));
        assertFalse(ClipboardClassifier.isVerificationCode("週五下午13:30 開會"));
        assertFalse(ClipboardClassifier.isVerificationCode(null));
    }
}
