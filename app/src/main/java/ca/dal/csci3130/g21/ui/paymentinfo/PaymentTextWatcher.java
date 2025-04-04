package ca.dal.csci3130.g21.ui.paymentinfo;

import android.text.Editable;
import android.text.TextWatcher;

import java.lang.reflect.Field;

public class PaymentTextWatcher implements TextWatcher {
    private static final int CARD_NUMBER_SYMBOLS = 19;
    private static final int CARD_NUMBER_DIGITS = 16;
    private static final int CARD_NUMBER_DIV = 5;
    private static final int CARD_NUMBER_DIV_POSITION = CARD_NUMBER_DIV - 1;
    private static final char CARD_NUMBER_DIV_SYMBOL = '-';
    private static final int CARD_DATE_SYMBOLS = 5;
    private static final int CARD_DATE_DIGITS = 4;
    private static final int CARD_DATE_DIV = 3;
    private static final int CARD_DATE_DIV_POSITION = CARD_DATE_DIV - 1;
    private static final char CARD_DATE_DIV_SYMBOL = '/';
    private static final int CARD_CVC_SYMBOLS = 3;
    private final ECardField field;

    public PaymentTextWatcher(ECardField field){
        this.field = field;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {

    }

    @Override
    public void afterTextChanged(Editable s) {
        boolean isCorrect;
        if (field == ECardField.CARD_NUMBER){
            isCorrect = s.length() <= CARD_NUMBER_SYMBOLS;
            for (int i = 0; i <= s.length(); i++){
                if (i > 0 && (i + 1) % CARD_NUMBER_DIV == 0) {
                    isCorrect = isCorrect && CARD_NUMBER_DIV_SYMBOL == s.charAt(i);
                } else {
                    isCorrect = isCorrect && Character.isDigit(s.charAt(i));
                }
            }

            s.replace(0, s.length(), buildCorrectString(getDigitArray(s, CARD_NUMBER_DIGITS), CARD_NUMBER_DIV_POSITION, CARD_NUMBER_DIV_SYMBOL));
        } else if (field == ECardField.CARD_DATE) {
            isCorrect = s.length() <= CARD_DATE_SYMBOLS;
            for (int i = 0; i <= s.length(); i++){
                if (i > 0 && (i + 1) % CARD_DATE_DIV == 0) {
                    isCorrect = isCorrect && CARD_DATE_DIV_SYMBOL == s.charAt(i);
                } else {
                    isCorrect = isCorrect && Character.isDigit(s.charAt(i));
                }
            }

            if (isCorrect) {
                s.replace(0, s.length(), buildCorrectString(getDigitArray(s, CARD_DATE_DIGITS), CARD_DATE_DIV_POSITION, CARD_DATE_DIV_SYMBOL));
            }
        }
    }

    private String buildCorrectString(char[] digits, int dividerPosition, char divider) {
        StringBuilder formatted = new StringBuilder();

        for (int i = 0; i < digits.length; ++i) {
            if (digits[i] != 0) {
                formatted.append(digits[i]);
                if (i > 0 && i < (digits.length - 1) && ((i + 1) % dividerPosition) == 0){
                    formatted.append(divider);
                }
            }
        }

        return formatted.toString();
    }

    private char[] getDigitArray(Editable s, int size) {
        char[] digits = new char[size];
        int index = 0;

        for (int i = 0; i < s.length() && index < size; ++i){
            char current = s.charAt(i);
            if (Character.isDigit(current)){
                digits[index] = current;
                index++;
            }
        }

        return digits;
    }
}
