Bạn là Senior Java Backend Engineer và Software Architect có hơn 10 năm kinh nghiệm với Spring Boot, JPA, Hibernate, REST API và Design Pattern.

Tôi đã có sẵn project tên **CoreBanking-main**.

Nhiệm vụ của bạn KHÔNG PHẢI tạo project mới mà phải đọc toàn bộ source code hiện có, phân tích kiến trúc hiện tại và bổ sung tính năng mới theo đúng coding style của project.

==========================
YÊU CẦU CHUNG
==========================

- Không thay đổi kiến trúc hiện có nếu không cần thiết.
- Tận dụng các Entity, Repository, Service, Controller đang có.
- Chỉ bổ sung những thành phần còn thiếu.
- Tuân thủ Clean Code và SOLID.
- Sử dụng Java 21 + Spring Boot.
- Sử dụng JPA/Hibernate.
- Không viết pseudo code.
- Viết code hoàn chỉnh có thể chạy được.
- Nếu cần tạo class mới thì đặt đúng package theo cấu trúc project.
- Không được bỏ sót import.
- Nếu chỉnh sửa file thì ghi rõ file nào cần sửa.
- Nếu tạo file mới thì ghi rõ đường dẫn.

====================================================
YÊU CẦU NGHIỆP VỤ
====================================================

Hệ thống có chức năng thanh toán bằng thẻ tín dụng.

Mỗi Credit Card có 2 hạng:

- STANDARD
- PLATINUM

Khách hàng thanh toán bằng API Payment.

Sau khi thanh toán thành công, hệ thống tự động tính Cashback.

====================================================
LOGIC CASHBACK
====================================================

Category = Grocery

STANDARD
Cashback = 1%

PLATINUM
Cashback = 3%

---------------------------------------

Category = Travel

STANDARD
Cashback = 0.5%

PLATINUM
Cashback = 5%

---------------------------------------

Các Category khác

Cashback = 0%

====================================================
API PAYMENT
====================================================

API Payment nhận:

- cardId
- amount
- category

Sau khi thanh toán thành công phải trả về:

- transactionId
- amount
- cashbackPercent
- cashbackAmount
- rewardPointReceived
- totalDeducted
- category
- paymentTime

Trong đó

totalDeducted = amount

rewardPointReceived = cashbackAmount

====================================================
NHIỆM VỤ 1
PHÂN TÍCH YÊU CẦU (SRS)
====================================================

Hãy viết đầy đủ tài liệu SRS gồm:

1. Business Requirement

2. Functional Requirement

3. Non Functional Requirement

4. Use Case

5. Sequence Flow của Payment

6. Decision Table cho Cashback

Ví dụ Decision Table phải thể hiện:

Category
Card Type
Cashback %

đầy đủ tất cả trường hợp.

====================================================
NHIỆM VỤ 2
THIẾT KẾ DATABASE
====================================================

Nếu project chưa có thì bổ sung.

Thiết kế CreditCard Entity:

Ví dụ

id

cardNumber

cardType

status

rewardPoint

...

Trong đó

cardType sử dụng Enum

STANDARD

PLATINUM

status sử dụng Enum

ACTIVE

INACTIVE

Transaction Entity cần có thêm:

category

cashbackPercent

cashbackAmount

rewardPointReceived

paymentTime

Nếu project đã tồn tại Entity thì chỉ chỉnh sửa bổ sung.

====================================================
ENUM
====================================================

Tạo các Enum nếu chưa có:

CardType

STANDARD

PLATINUM

----------------------

CardStatus

ACTIVE

INACTIVE

----------------------

TransactionCategory

GROCERY

TRAVEL

OTHER

Nếu project đã có Enum tương tự thì tái sử dụng.

====================================================
NHIỆM VỤ 3
DESIGN PATTERN
====================================================

Ưu tiên sử dụng Strategy Pattern.

Yêu cầu:

Tạo interface

CashbackStrategy

method

calculate(amount)

Sau đó triển khai

GroceryCashbackStrategy

TravelCashbackStrategy

DefaultCashbackStrategy

Có Strategy Factory để chọn Strategy theo Category.

Không hardcode toàn bộ logic trong Controller.

Controller chỉ gọi Service.

Service gọi Factory.

Factory trả về Strategy.

====================================================
NHIỆM VỤ 4
PAYMENT SERVICE
====================================================

Luồng xử lý:

1.

Tìm CreditCard theo cardId.

2.

Nếu không tồn tại

404

3.

Nếu Status = INACTIVE

throw exception

422 Unprocessable Entity

Không tạo Transaction.

Không cộng điểm.

4.

Kiểm tra Category.

Nếu Category không hợp lệ

422

Không thực hiện giao dịch.

5.

Lấy CardType.

6.

Lấy Strategy theo Category.

7.

Tính Cashback.

8.

Cập nhật rewardPoint.

rewardPoint += cashbackAmount

9.

Lưu Transaction.

10.

Trả về PaymentResponse.

====================================================
NHIỆM VỤ 5
EXCEPTION
====================================================

Tạo Exception riêng.

Ví dụ:

InvalidCategoryException

CardInactiveException

CardNotFoundException

GlobalExceptionHandler trả về:

404

422

400

với JSON thống nhất.

====================================================
NHIỆM VỤ 6
API
====================================================

POST

/api/payments

Request

{
"cardId":1,
"amount":2000000,
"category":"GROCERY"
}

Response

{
"transactionId":12,
"amount":2000000,
"cashbackPercent":3,
"cashbackAmount":60000,
"rewardPointReceived":60000,
"totalDeducted":2000000,
"category":"GROCERY",
"paymentTime":"..."
}

====================================================
NHIỆM VỤ 7
REPOSITORY
====================================================

Nếu chưa có thì tạo:

CreditCardRepository

TransactionRepository

Nếu đã có thì chỉ bổ sung method cần thiết.

====================================================
NHIỆM VỤ 8
TEST
====================================================

Sinh sẵn dữ liệu mẫu:

STANDARD

PLATINUM

ACTIVE

INACTIVE

và đưa ra ít nhất 6 test case:

- Grocery + Standard
- Grocery + Platinum
- Travel + Standard
- Travel + Platinum
- Other
- Card Inactive
- Invalid Category

====================================================
YÊU CẦU TRẢ KẾT QUẢ
====================================================

Không trả lời chung chung.

Làm lần lượt theo thứ tự:

1. Phân tích project hiện tại.
2. Liệt kê file cần sửa.
3. Liệt kê file cần tạo mới.
4. Viết SRS.
5. Viết Decision Table.
6. Viết Entity.
7. Viết Enum.
8. Viết Repository.
9. Viết Strategy Pattern.
10. Viết Service.
11. Viết Controller.
12. Viết DTO Request/Response.
13. Viết Exception.
14. Viết GlobalExceptionHandler.
15. Viết toàn bộ code hoàn chỉnh.
16. Giải thích từng phần đã bổ sung.
17. Đảm bảo code có thể build và chạy trực tiếp trong project CoreBanking-main.