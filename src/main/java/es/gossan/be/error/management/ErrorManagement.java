package es.gossan.be.error.management;

public class ErrorManagement {

    private ErrorManagement() {
    }

    public static final String exceptionMessage(String error) {
        return error;
    }

    public static final String exceptionMessage(String error, String param) {

        return String.format(error, param);
    }
}
