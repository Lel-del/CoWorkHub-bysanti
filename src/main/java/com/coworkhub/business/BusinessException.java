package com.coworkhub.business;

public class BusinessException extends RuntimeException {
    public enum Kind { NOT_FOUND, CONFLICT, FORBIDDEN, INVALID }
    private final Kind kind;
    private final String code;

    public BusinessException(Kind kind, String code, String message) {
        super(message);
        this.kind = kind;
        this.code = code;
    }
    public Kind getKind() { return kind; }
    public String getCode() { return code; }
    public static BusinessException missing(String resource) {
        return new BusinessException(Kind.NOT_FOUND, "NOT_FOUND", resource + " no existe");
    }
    public static BusinessException conflict(String code, String message) {
        return new BusinessException(Kind.CONFLICT, code, message);
    }
}
