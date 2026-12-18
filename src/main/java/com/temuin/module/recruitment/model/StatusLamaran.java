package com.temuin.module.recruitment.model;

public enum StatusLamaran {
    PENDING("Menunggu"),
    DITERIMA("Diterima"),
    DITOLAK("Ditolak");

    private final String dbValue;

    StatusLamaran(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }

    public static StatusLamaran fromString(String value) {
        if (value == null) {
            return PENDING; // Default value if null
        }
        for (StatusLamaran status : values()) {
            if (status.dbValue.equalsIgnoreCase(value.trim())|| status.name().equalsIgnoreCase(value.trim())) {
                return status;
            }
        }
        return PENDING; // Default value if no match found
    }
}
