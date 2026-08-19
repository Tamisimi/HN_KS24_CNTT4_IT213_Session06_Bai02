package com.rikkeipay.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TransferRequest(
        @NotNull Long senderAccountId,
        @NotBlank @Size(min = 6, max = 20) String receiverAccountNumber,
        @NotBlank @Pattern(regexp = "VCB|TCB|MB|ACB|VTB|BIDV|TPB|VPB|STB|HDB") String bankCode,
        @NotNull @DecimalMin(value = "10000.01") BigDecimal amount,
        @Size(max = 200) String description
) {}
