package com.rikkeipay.config;

import com.rikkeipay.dto.TransferRequest;
import com.rikkeipay.dto.TransferResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Đăng ký Spring AI Tool (Function Bean) cho nghiệp vụ chuyển khoản RikkeiPay.
 *
 * Bean name = bankTransferTool
 * Spring AI sẽ expose Function này cho LLM qua Function Calling.
 */
@Configuration
public class BankTransferToolConfig {

    private static final Logger log = LoggerFactory.getLogger(BankTransferToolConfig.class);

    /** Số dư giả lập theo senderAccountId (Core Banking mock) */
    private final Map<Long, BigDecimal> mockBalances = new ConcurrentHashMap<>();

    public BankTransferToolConfig() {
        mockBalances.put(1001L, new BigDecimal("5000000"));
        mockBalances.put(1002L, new BigDecimal("50000"));
        mockBalances.put(1003L, new BigDecimal("0"));
    }

    @Bean
    @Description("""
            Thực hiện chuyển khoản ngân hàng từ tài khoản nguồn sang tài khoản đích.
            Sử dụng tool này khi khách hàng yêu cầu chuyển tiền, chuyển khoản, thanh toán cho người khác.
            
            Tham số đầu vào (TransferRequest):
            - senderAccountId: ID tài khoản nguồn của người dùng đang đăng nhập (bắt buộc)
            - receiverAccountNumber: Số tài khoản người nhận, 6-20 ký tự (bắt buộc)
            - bankCode: Mã ngân hàng nhận, ví dụ VCB, TCB, MB, ACB, BIDV (bắt buộc)
            - amount: Số tiền chuyển khoản, phải lớn hơn 10.000 VND, kiểu số (bắt buộc)
            - description: Nội dung chuyển khoản, tối đa 200 ký tự (tùy chọn)
            
            Kết quả (TransferResponse):
            - status = SUCCESS kèm transactionId nếu giao dịch thành công
            - status = FAILED kèm message nếu số dư không đủ hoặc dữ liệu không hợp lệ
            """)
    public Function<TransferRequest, TransferResponse> bankTransferTool() {
        return request -> {
            log.info("bankTransferTool được gọi | sender={} | receiver={} | bank={} | amount={}",
                    request.senderAccountId(),
                    request.receiverAccountNumber(),
                    request.bankCode(),
                    request.amount());

            if (request.senderAccountId() == null
                    || request.receiverAccountNumber() == null
                    || request.receiverAccountNumber().isBlank()
                    || request.bankCode() == null
                    || request.amount() == null) {
                return TransferResponse.failed("Thiếu thông tin bắt buộc để thực hiện chuyển khoản.");
            }

            if (request.amount().compareTo(new BigDecimal("10000")) <= 0) {
                return TransferResponse.failed("Số tiền phải lớn hơn 10.000 VND.");
            }

            BigDecimal balance = mockBalances.getOrDefault(
                    request.senderAccountId(),
                    new BigDecimal("1000000")
            );

            if (balance.compareTo(request.amount()) < 0) {
                log.warn("Số dư không đủ | balance={} | amount={}", balance, request.amount());
                return TransferResponse.failed(
                        "Số dư không đủ. Số dư hiện tại: " + balance + " VND, yêu cầu chuyển: "
                                + request.amount() + " VND.");
            }

            BigDecimal newBalance = balance.subtract(request.amount());
            mockBalances.put(request.senderAccountId(), newBalance);

            String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

            log.info("Chuyển khoản SUCCESS | txnId={} | newBalance={}", transactionId, newBalance);

            return TransferResponse.success(
                    transactionId,
                    "Chuyển khoản thành công "
                            + request.amount() + " VND tới "
                            + request.receiverAccountNumber() + " (" + request.bankCode() + "). "
                            + "Nội dung: " + (request.description() != null ? request.description() : "N/A")
                            + ". Số dư còn lại: " + newBalance + " VND."
            );
        };
    }
}
