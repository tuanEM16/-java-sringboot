package com.example.demo_store.exception;

public class ResourceNotFoundException extends RuntimeException {

    private String resourceName;
    private String fieldName;
    private Object fieldValue;

    // ✅ Constructor 3 tham số (dùng cho ProductServiceImpl, v.v.)
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found with %s : '%s'",
                resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    // ✅ Constructor 1 tham số (để BrandServiceImpl cũ vẫn chạy)
    public ResourceNotFoundException(String message) {
        super(message);
    }

    // getter (optional, dùng nếu cần)
    public String getResourceName() {
        return resourceName;
    }

    public String getFieldName() {
        return fieldName;
    }

    public Object getFieldValue() {
        return fieldValue;
    }
}
