package es.gossan.be.error.management;

public class ErrorManagement {

    private ErrorManagement() {
    }

    public static final String exceptionMessage(String error) {
        return error;
    }

    public static final String exceptionMessage(String error, String field) {

        return String.format(error, field);
    }

    public static final String exceptionMessage(String error, String field, String value) {

        return String.format(error, field, value);
    }
}
