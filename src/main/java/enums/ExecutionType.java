package enums;

public enum ExecutionType {
    LOCAL,
    BROWSERSTACK;

    public static ExecutionType fromString(String value) {
        return ExecutionType.valueOf(value.toUpperCase());
    }
}