package enums;

public enum ExecutionType {
    LOCAL,
    CI,
    BROWSERSTACK;

    public static ExecutionType fromString(String value) {
        return ExecutionType.valueOf(value.toUpperCase());
    }
}