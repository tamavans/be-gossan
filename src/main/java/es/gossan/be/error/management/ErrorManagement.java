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

    public static final String exceptionMessage(IClassErrorEnum classError) {
        return classError.getDescription();
    }

    public static final String exceptionMessage(IClassErrorEnum classError, String field) {

        return String.format(classError.getDescription(), field);
    }

    public static final String exceptionMessage(IClassErrorEnum classError, String field, String value) {

        return String.format(classError.getDescription(), field, value);
    }

    public static final String exceptionCode(ClassIdEnum classId, IClassErrorEnum classError) {
        return String.format("%s%s", classId.getCode(), classError.getCode());
    }
}
