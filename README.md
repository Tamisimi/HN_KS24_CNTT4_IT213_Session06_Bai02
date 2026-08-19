# Session 06 – Bài 2: Hiện Thực Hóa & Đăng Ký Spring AI Tool (Function Bean)

## Nội dung
- `BankTransferToolConfig` – đăng ký Bean `bankTransferTool` kiểu `Function<TransferRequest, TransferResponse>`
- `@Description` metadata chi tiết để LLM nhận diện tool
- Giả lập Core Banking: kiểm tra số dư → SUCCESS / FAILED

## Chạy minh chứng
```bash
mvn spring-boot:run
```

Log kỳ vọng:
```
Bean 'bankTransferTool' đã có trong Spring Context: ...
Test SUCCESS case => status=SUCCESS | txnId=TXN-...
Test FAILED case  => status=FAILED | msg=Số dư không đủ...
Bean Function đăng ký thành công – sẵn sàng cho Spring AI Tool
```
