package com.rikkeipay;

import com.rikkeipay.dto.TransferRequest;
import com.rikkeipay.dto.TransferResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.util.function.Function;

@SpringBootApplication
public class RikkeiPayBai2Application {

    private static final Logger log = LoggerFactory.getLogger(RikkeiPayBai2Application.class);

    public static void main(String[] args) {
        SpringApplication.run(RikkeiPayBai2Application.class, args);
    }

    @Bean
    CommandLineRunner demo(ApplicationContext ctx) {
        return args -> {
            log.info("========== BÀI 2 – MINH CHỨNG ĐĂNG KÝ bankTransferTool ==========");

            @SuppressWarnings("unchecked")
            Function<TransferRequest, TransferResponse> tool =
                    (Function<TransferRequest, TransferResponse>) ctx.getBean("bankTransferTool");

            log.info("Bean 'bankTransferTool' đã có trong Spring Context: {}", tool.getClass().getName());

            TransferRequest okReq = new TransferRequest(
                    1001L, "0123456789", "VCB",
                    new BigDecimal("100000"), "Chuyen hoc phi");
            TransferResponse okRes = tool.apply(okReq);
            log.info("Test SUCCESS case => status={} | txnId={} | msg={}",
                    okRes.status(), okRes.transactionId(), okRes.message());

            TransferRequest failReq = new TransferRequest(
                    1002L, "0987654321", "TCB",
                    new BigDecimal("500000"), "Test thieu tien");
            TransferResponse failRes = tool.apply(failReq);
            log.info("Test FAILED case  => status={} | msg={}",
                    failRes.status(), failRes.message());

            log.info("========== Bean Function đăng ký thành công – sẵn sàng cho Spring AI Tool ==========");
        };
    }
}
