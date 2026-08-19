package com.rikkeipay.dto;

public record TransferResponse(
        String transactionId,
        String status,
        String message
) {
    public static TransferResponse success(String transactionId, String message) {
        return new TransferResponse(transactionId, "SUCCESS", message);
    }

    public static TransferResponse failed(String message) {
        return new TransferResponse(null, "FAILED", message);
    }
}
