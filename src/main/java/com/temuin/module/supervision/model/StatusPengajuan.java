
package com.temuin.module.supervision.model;

public enum StatusPengajuan {

    MENUNGGU("menunggu"),
    DITERIMA("diterima"),
    DITOLAK("ditolak");

    private final String databaseValue;

    StatusPengajuan(String databaseValue) {
        this.databaseValue = databaseValue;
    }

    public String getDatabaseValue() {
        return databaseValue;
    }

    public static StatusPengajuan fromDatabase(String value) {

        if (value == null) {
            throw new IllegalArgumentException(
                "Status pengajuan tidak boleh null."
            );
        }

        String normalized = value.trim().toLowerCase();

        return switch (normalized) {
            case "pending", "menunggu" -> MENUNGGU;
            case "diterima" -> DITERIMA;
            case "ditolak" -> DITOLAK;
            default -> throw new IllegalArgumentException(
                "Status tidak dikenal: " + value
            );
        };
    }
}
