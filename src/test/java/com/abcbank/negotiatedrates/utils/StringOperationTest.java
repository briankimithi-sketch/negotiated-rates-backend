package com.abcbank.negotiatedrates.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class StringOperationTest {

    @Test
    void formatPhoneNumber_stripsNonDigitsAndPrefixes254() {
        assertEquals("254720317929", StringOperation.formatPhoneNumber("0720 317 929"));
    }

    @Test
    void formatPhoneNumber_alreadyHas254Prefix() {
        assertEquals("254720317929", StringOperation.formatPhoneNumber("+254720317929"));
    }

    @Test
    void formatPhoneNumber_takesLastNineDigits() {
        assertEquals("254720317929", StringOperation.formatPhoneNumber("254720317929"));
    }

    @Test
    void formatPhoneNumber_tooShort_returnsNull() {
        assertNull(StringOperation.formatPhoneNumber("720317"));
    }

    @Test
    void formatPhoneNumber_null_returnsNull() {
        assertNull(StringOperation.formatPhoneNumber(null));
    }

    @Test
    void changeToSentenceCase_multipleWords() {
        assertEquals("Hello World", StringOperation.changeToSentenceCase("HELLO WORLD"));
    }

    @Test
    void changeToSentenceCase_singleWord() {
        assertEquals("Hello", StringOperation.changeToSentenceCase("hello"));
    }

    @Test
    void changeToSentenceCase_emptyString() {
        assertEquals("", StringOperation.changeToSentenceCase(""));
    }

    @Test
    void changeToSentenceCase_null_returnsNull() {
        assertNull(StringOperation.changeToSentenceCase(null));
    }

    @Test
    void getFirstWord_multipleWords() {
        assertEquals("John", StringOperation.getFirstWord("john doe"));
    }

    @Test
    void getFirstWord_singleWord() {
        assertEquals("John", StringOperation.getFirstWord("john"));
    }

    @Test
    void getFirstWord_null_returnsNull() {
        assertNull(StringOperation.getFirstWord(null));
    }

    @Test
    void isNumeric_validDouble() {
        assertEquals(true, StringOperation.isNumeric("123.45"));
    }

    @Test
    void isNumeric_scientificNotation() {
        assertEquals(true, StringOperation.isNumeric("1e3"));
    }

    @Test
    void isNumeric_nonNumeric() {
        assertEquals(false, StringOperation.isNumeric("abc"));
    }

    @Test
    void isNumeric_empty() {
        assertEquals(false, StringOperation.isNumeric(""));
    }

    @Test
    void isNumeric_null() {
        assertEquals(false, StringOperation.isNumeric(null));
    }
}
