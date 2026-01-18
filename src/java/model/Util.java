package model;

public class Util {

    public static String generateCode() {

        int number = (int) (Math.random() * 1000000);
        return String.format("%06d", number);

    }

    public static boolean isEmailValid(String email) {
        return email.matches("^[a-zA-Z0-9_!#$%&’*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$");
    }

    public static boolean isPasswordValid(String password) {
        return password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=]).{8,}$");
    }

    public static boolean isCodeValid(String code) {

        return code.matches("^\\d{4,6}$");

    }     
                     
    public static boolean isInteger(String value) {
        return value.matches("^[1-9]\\d*$");
    }

    public static boolean isDouble(String value) {
        return value.matches("^[0-9]*\\.?[0-9]+$");
    }

    public static boolean isMobileValid(String number) {
        return number.matches("^(?:\\+94|0)?7[0-9]{8}$");
    }
}
