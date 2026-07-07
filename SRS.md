# 4. TÀI LIỆU YÊU CẦU NGHIỆP VỤ (SRS)

## 4.1 Business Requirement

Khách hàng sử dụng thẻ tín dụng do ngân hàng phát hành để thực hiện thanh toán qua hệ thống Core Banking. Nhằm tăng trải nghiệm khách hàng, thúc đẩy chi tiêu và nâng cao tỷ lệ sử dụng thẻ tín dụng, ngân hàng triển khai chương trình hoàn tiền (Cashback) theo từng hạng thẻ và từng ngành hàng chi tiêu.

Sau mỗi giao dịch thanh toán thành công, hệ thống sẽ tự động tính số tiền hoàn lại (Cashback) dựa trên **hạng thẻ (Card Type)** và **danh mục chi tiêu (Transaction Category)**. Giá trị Cashback được quy đổi thành **Reward Point** theo tỷ lệ:

**1 Reward Point = 1 VNĐ Cashback**

Điểm thưởng sẽ được cộng trực tiếp vào trường **rewardPoint** của thẻ tín dụng và được lưu để phục vụ các chương trình ưu đãi trong tương lai.

---

## 4.2 Business Rules

**BR-01:** Chỉ các thẻ có trạng thái **ACTIVE** mới được phép thực hiện thanh toán.

**BR-02:** Nếu thẻ không tồn tại trong hệ thống, giao dịch bị từ chối và trả về HTTP 404 Not Found.

**BR-03:** Nếu thẻ ở trạng thái **INACTIVE**, giao dịch bị từ chối và trả về HTTP 422 Unprocessable Entity.

**BR-04:** Chỉ chấp nhận ba ngành hàng:

* GROCERY
* TRAVEL
* OTHER

Nếu Category không hợp lệ, giao dịch bị từ chối và trả về HTTP 422.

**BR-05:** Cashback chỉ được tính khi giao dịch hợp lệ.

**BR-06:** Reward Point được cộng đúng bằng Cashback Amount.

**BR-07:** Nếu Category là OTHER thì Cashback bằng 0%.

**BR-08:** Khi xảy ra bất kỳ lỗi nào trong quá trình xử lý, toàn bộ giao dịch phải Rollback.

---

# 4.3 Functional Requirement

## FR-01 Xác thực thẻ

Hệ thống nhận **cardId** từ yêu cầu thanh toán.

* Kiểm tra sự tồn tại của thẻ.
* Nếu không tồn tại → HTTP 404.
* Nếu tồn tại → tiếp tục xử lý.

---

## FR-02 Kiểm tra trạng thái thẻ

Hệ thống kiểm tra trạng thái của Credit Card.

Nếu

Status = INACTIVE

→ Dừng xử lý.

→ HTTP 422.

→ Không tạo Transaction.

→ Không cộng Reward Point.

---

## FR-03 Kiểm tra Category

Category chỉ được phép nhận:

* GROCERY
* TRAVEL
* OTHER

Nếu Category khác các giá trị trên:

* Dừng giao dịch.
* Không lưu Transaction.
* Không cập nhật Reward Point.
* Trả về HTTP 422.

---

## FR-04 Tính Cashback

Hệ thống xác định:

* Card Type
* Category

Sau đó lựa chọn thuật toán tính Cashback phù hợp.

Quy tắc:

### Grocery

STANDARD → 1%

PLATINUM → 3%

---

### Travel

STANDARD → 0.5%

PLATINUM → 5%

---

### Other

STANDARD → 0%

PLATINUM → 0%

---

## FR-05 Cập nhật Reward Point

Sau khi tính Cashback:

Reward Point = Reward Point hiện tại + Cashback Amount

Trong đó:

Reward Point Received = Cashback Amount

---

## FR-06 Lưu Transaction

Sau khi thanh toán thành công, hệ thống lưu:

* cardId
* amount
* category
* cashbackPercent
* cashbackAmount
* rewardPointReceived
* totalDeducted
* paymentTime

---

## FR-07 Phản hồi API

API trả về:

* transactionId
* amount
* cashbackPercent
* cashbackAmount
* rewardPointReceived
* totalDeducted
* category
* paymentTime

---

# 4.4 Non-Functional Requirement

## NFR-01 Data Precision

Toàn bộ phép tính tiền tệ sử dụng **BigDecimal** nhằm tránh sai số số thực.

---

## NFR-02 Performance

Thời gian xử lý một giao dịch thông thường không vượt quá **2 giây** trong điều kiện hệ thống hoạt động bình thường.

---

## NFR-03 Scalability

Áp dụng **Strategy Pattern** để hỗ trợ mở rộng thêm:

* Card Type mới
* Category mới
* Chính sách Cashback mới

mà không cần sửa PaymentService.

---

## NFR-04 Transaction Atomicity

Việc:

* cập nhật Reward Point
* lưu Transaction

phải nằm trong cùng một Database Transaction.

Nếu một bước thất bại:

Rollback toàn bộ.

---

## NFR-05 Maintainability

Mã nguồn tuân thủ:

* SOLID
* Clean Code
* Separation of Concerns

---

## NFR-06 Reliability

Không được phép cập nhật Reward Point nếu Transaction chưa được lưu thành công.

---

# 4.5 API Specification

## Endpoint

POST /api/payments

---

### Request

```json
{
  "cardId": 1,
  "amount": 2000000,
  "category": "GROCERY"
}
```

---

### Success Response (200)

```json
{
  "transactionId": 10,
  "amount": 2000000,
  "cashbackPercent": 3,
  "cashbackAmount": 60000,
  "rewardPointReceived": 60000,
  "totalDeducted": 2000000,
  "category": "GROCERY",
  "paymentTime": "2026-07-07T10:30:12"
}
```

---

### Error Response (404)

```json
{
  "status":404,
  "message":"Credit Card not found"
}
```

---

### Error Response (422)

```json
{
  "status":422,
  "message":"Credit Card is inactive"
}
```

hoặc

```json
{
  "status":422,
  "message":"Invalid transaction category"
}
```

---

# 4.6 Use Case Specification

## Use Case

Process Credit Card Payment

---

### Primary Actor

Client (Mobile App / Internet Banking / POS)

---

### Preconditions

* Credit Card đã tồn tại.
* Card được liên kết với khách hàng.
* Request đúng định dạng.
* amount > 0.

---

### Main Flow

1. Client gửi Payment Request.
2. Hệ thống kiểm tra Card.
3. Kiểm tra Status.
4. Kiểm tra Category.
5. Chọn Cashback Strategy.
6. Tính Cashback.
7. Cập nhật Reward Point.
8. Lưu Transaction.
9. Trả PaymentResponse.

---

### Alternative Flow

AF-01

Card không tồn tại.

→ HTTP 404.

---

AF-02

Card INACTIVE.

→ HTTP 422.

---

AF-03

Category không hợp lệ.

→ HTTP 422.

---

### Postconditions

Nếu giao dịch thành công:

* Reward Point được cập nhật.
* Transaction được lưu.
* API trả PaymentResponse.

Nếu giao dịch thất bại:

* Không thay đổi dữ liệu.
* Không cộng Reward Point.
* Không lưu Transaction.

---

# 4.7 Sequence Flow

1. Client gửi Payment Request.

2. PaymentController nhận Request.

3. PaymentService kiểm tra Credit Card.

4. PaymentService kiểm tra Status.

5. PaymentService kiểm tra Category.

6. CashbackStrategyFactory lựa chọn Strategy phù hợp.

7. CashbackStrategy tính Cashback.

8. PaymentService cập nhật Reward Point.

9. PaymentService lưu Transaction.

10. PaymentController trả PaymentResponse.

(Hình Sequence Diagram được đính kèm phía dưới.)

![Untitled diagram-2026-07-07-061942.png](Untitled%20diagram-2026-07-07-061942.png)
---

# 5. DECISION TABLE CASHBACK

| Category         | Card Type | Card Status | Validation | Cashback (%) | Reward Point  | Formula        |
| ---------------- | --------- | ----------- | ---------- | ------------ | ------------- | -------------- |
| GROCERY          | STANDARD  | ACTIVE      | Valid      | 1%           | amount × 1%   | amount × 0.01  |
| GROCERY          | PLATINUM  | ACTIVE      | Valid      | 3%           | amount × 3%   | amount × 0.03  |
| TRAVEL           | STANDARD  | ACTIVE      | Valid      | 0.5%         | amount × 0.5% | amount × 0.005 |
| TRAVEL           | PLATINUM  | ACTIVE      | Valid      | 5%           | amount × 5%   | amount × 0.05  |
| OTHER            | STANDARD  | ACTIVE      | Valid      | 0%           | 0             | 0              |
| OTHER            | PLATINUM  | ACTIVE      | Valid      | 0%           | 0             | 0              |
| Any              | Any       | INACTIVE    | Invalid    | -            | -             | HTTP 422       |
| Invalid Category | Any       | Any         | Invalid    | -            | -             | HTTP 422       |

---

# 6. DATA DICTIONARY

## CreditCard

| Thuộc tính  | Kiểu dữ liệu | Mô tả              |
| ----------- | ------------ | ------------------ |
| id          | Long         | Mã thẻ             |
| cardNumber  | String       | Số thẻ             |
| cardType    | Enum         | STANDARD, PLATINUM |
| status      | Enum         | ACTIVE, INACTIVE   |
| rewardPoint | BigDecimal   | Tổng điểm thưởng   |

---

## Transaction

| Thuộc tính          | Kiểu dữ liệu  | Mô tả                  |
| ------------------- | ------------- | ---------------------- |
| id                  | Long          | Mã giao dịch           |
| amount              | BigDecimal    | Số tiền thanh toán     |
| category            | Enum          | GROCERY, TRAVEL, OTHER |
| cashbackPercent     | BigDecimal    | Tỷ lệ hoàn tiền        |
| cashbackAmount      | BigDecimal    | Tiền hoàn              |
| rewardPointReceived | BigDecimal    | Điểm nhận được         |
| totalDeducted       | BigDecimal    | Số tiền bị trừ         |
| paymentTime         | LocalDateTime | Thời gian giao dịch    |
