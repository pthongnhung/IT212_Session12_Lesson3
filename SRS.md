NGÂN HÀNG THƯƠNG MẠI CỔ PHẦN ABC (ABC BANK)
TÀI LIỆU ĐẶC TẢ YÊU CẦU PHẦN MỀM
(SOFTWARE REQUIREMENTS SPECIFICATION - SRS)
Dự án: Quy trình mở tài khoản ngân hàng trực tuyến eKYC Onboarding
(Hệ thống tự động hóa Onboarding khách hàng cá nhân)
____________________
Thông tin tài liệu
Chi tiết
Tên dự án
Hệ thống định danh điện tử eKYC mở tài khoản trực tuyến - ABC Bank
Mục tiêu nghiệp vụ
Số hóa hoàn toàn quy trình mở tài khoản (Zero manual operation)
Tác giả / Vai trò
Senior Business Analyst (FinTech / Ngân hàng số)
Phiên bản tài liệu
V1.0 (Bản đặc tả chính thức)
Ngày lập tài liệu
01/07/2026
Trạng thái
Đã phê duyệt thiết kế nghiệp vụ

Phần 1: Introduction (Giới thiệu chung)
1.1. Purpose (Mục đích tài liệu)
Tài liệu Đặc tả Yêu cầu Phần mềm (SRS) này được biên soạn bởi Đội ngũ Phân tích Nghiệp vụ (BA) của ABC Bank nhằm mục tiêu định nghĩa chi tiết các yêu cầu chức năng, yêu cầu phi chức năng và các quy tắc nghiệp vụ áp dụng cho quy trình mở tài khoản ngân hàng trực tuyến thông qua phương thức định danh điện tử eKYC trên Mobile Banking App.
Tài liệu này đóng vai trò là cơ sở tham chiếu chính thức và cam kết giữa các bộ phận: Ban Nghiệp vụ (Business Owner), Đội ngũ Phát triển Phần mềm (Development Team), Đội ngũ Đảm bảo Chất lượng (QA/QC), và Bộ phận An toàn Thông tin & Vận hành để thực hiện xây dựng, kiểm thử, triển khai và đánh giá nghiệm thu sản phẩm. Hướng tới mục tiêu chuyển đổi số cốt lõi "Zero manual operation" - tự động hóa tối đa quy trình, cắt giảm vận hành thủ công và tối ưu hóa trải nghiệm khách hàng.
1.2. Scope (Phạm vi hệ thống eKYC)
Hệ thống eKYC thuộc dự án Mở tài khoản trực tuyến - ABC Bank bao gồm các cấu phần và phạm vi nghiệp vụ như sau:
**Phạm vi Giao diện người dùng:**Kênh Mobile Banking App: Là giao diện tương tác trực tiếp của Khách hàng cá nhân, hỗ trợ nhập thông tin cơ bản, chụp ảnh giấy tờ tùy thân (CCCD), quét sinh trắc học khuôn mặt và thiết lập thông tin bảo mật sau Onboarding.
**Phạm vi Xử lý & Tích hợp:**Hệ thống eKYC Backend Gateway: Là bộ não điều phối quy trình eKYC, lưu trữ tạm hồ sơ khách hàng, tích hợp API điều hướng dữ liệu đến các dịch vụ xử lý sinh trắc học và hệ thống Core Banking.
**Phạm vi Dịch vụ eKYC Vệ tinh:**Dịch vụ OCR (Trích xuất thông tin giấy tờ), Liveness Detection (Kiểm tra người thật và chống giả mạo gian lận), Face Matching (So khớp khuôn mặt giữa ảnh selfie và ảnh chân dung trên CCCD).
**Phạm vi Hệ thống Ngân hàng nội bộ:**Hệ thống Core Banking (tạo CIF, cấp số tài khoản thanh toán tự động), Hệ thống AML/Fraud (đối chiếu danh sách đen phòng chống rửa tiền), Dịch vụ Thông báo (gửi mã OTP, thông báo kết quả duyệt hồ sơ).
**Phạm vi Vận hành (Hậu kiểm):**Xây dựng trang quản lý cho đội ngũ Admin/Vận hành để xử lý và hậu kiểm các hồ sơ rơi vào luồng ngoại lệ (Manual Review/Pending) và tra cứu kiểm toán lịch sử hệ thống.
★ GIỚI HẠN PHẠM VI: Tài liệu này không bao gồm chi tiết các cấu trúc nghiệp vụ nội bộ của Core Banking mà chỉ đặc tả các kết nối API, các thông số cấu hình ngưỡng phê duyệt và quy trình luân chuyển dữ liệu eKYC.
1.3. Definitions, Acronyms (Các định nghĩa và thuật ngữ)
Dưới đây là danh sách các thuật ngữ viết tắt và khái niệm chuyên ngành được sử dụng thống nhất trong toàn bộ tài liệu đặc tả này:
Thuật ngữ / Từ viết tắt
Tên đầy đủ tiếng Anh
Ý nghĩa / Định nghĩa nghiệp vụ
eKYC
Electronic Know Your Customer
Định danh khách hàng điện tử. Quy trình xác thực danh tính khách hàng trực tuyến thông qua công nghệ sinh trắc học, AI thay vì gặp mặt trực tiếp.
OCR
Optical Character Recognition
Nhận dạng ký tự quang học. Công nghệ tự động trích xuất các thông tin dạng chữ viết trên ảnh chụp CCCD thành dữ liệu văn bản số.
Liveness Check
Liveness Detection
Công nghệ kiểm tra thực thể sống/người thật. Giúp phát hiện và ngăn chặn hành vi gian lận giả mạo bằng ảnh in, video phát lại, mặt nạ silicon hoặc deepfake.
Face Matching
Facial Biometric Matching
So khớp sinh trắc học khuôn mặt. Phép so sánh và tính toán độ tương đồng giữa ảnh selfie động của khách hàng và ảnh chân dung gốc trên CCCD.
CIF
Customer Information File
Tệp thông tin khách hàng. Mã định danh duy nhất của mỗi khách hàng được tạo lập trên hệ thống lõi Core Banking của ngân hàng.
Core Banking
Core Banking System
Hệ thống ngân hàng lõi. Quản lý toàn bộ thông tin tài khoản, giao dịch tiền tệ, hạch toán kế toán và lưu trữ dữ liệu CIF khách hàng.
AML
Anti-Money Laundering
Phòng chống rửa tiền. Hệ thống đối soát khách hàng với danh sách cấm vận, danh sách đen tài chính hoặc hành vi rủi ro cao trước khi cung cấp dịch vụ.
OTP
One-Time Password
Mật khẩu sử dụng một lần. Chuỗi số bảo mật được gửi qua SMS/Email/Notification để xác thực tính sở hữu đối với số điện thoại đăng ký.
SDK
Software Development Kit
Bộ công cụ phát triển phần mềm. Tập hợp các hàm nghiệp vụ eKYC được nhúng trực tiếp vào Mobile App để xử lý ảnh và sinh trắc học tối ưu ở client.
Zero Manual Operation
Fully Automated Process
Quy trình tự động hóa hoàn toàn. Mục tiêu nghiệp vụ hướng đến việc phê duyệt và cấp tài khoản 100% bằng hệ thống, không cần con người phê duyệt thủ công.

Phần 2: Overall Description (Mô tả tổng quan)
2.1. Product Perspective (Góc nhìn sản phẩm)
Hệ thống mở tài khoản trực tuyến eKYC là một phân hệ mới, tích hợp đa chiều trong kiến trúc Ngân hàng số của ABC Bank. Nó đóng vai trò như một "Cổng Onboarding" kết nối bảo mật giữa khách hàng đầu cuối và hệ thống Core Banking cốt lõi. Hệ thống được thiết kế theo hướng hướng dịch vụ (Service-Oriented Architecture), cho phép tương tác trực tiếp với các dịch vụ AI chuyên sâu thông qua API RESTful và gRPC có tính bảo mật cao.
Sơ đồ liên kết sản phẩm được thể hiện qua các khối tương tác chính:
**Kênh tương tác:**Kênh giao tiếp đầu cuối (Mobile App iOS & Android): Nhúng SDK eKYC để thu thập ảnh CCCD và quét khuôn mặt cục bộ, kiểm tra chất lượng ảnh thô trước khi truyền tải nhằm tiết kiệm băng thông.
**Cổng điều phối:**eKYC Backend Gateway: Quản lý luồng nghiệp vụ (Workflow engine), thực hiện lưu trữ tạm thời hồ sơ giao dịch, xác thực token phiên và gọi các service vệ tinh.
**Dịch vụ AI Vệ tinh:**Dịch vụ OCR, Liveness, Face Matching: Các API dịch vụ chuyên biệt cung cấp kết quả định danh chính xác, có thể thay đổi hoặc nâng cấp module độc lập mà không ảnh hưởng tới luồng nghiệp vụ chính.
**Hệ thống Core & Nội bộ:**Hệ thống AML, Core Banking, Notification: Hệ thống lõi nội bộ tiếp nhận dữ liệu định danh sạch để phê duyệt tự động và cấp dịch vụ, thông báo cho khách hàng tức thời.
2.2. User Classes and Characteristics (Đặc điểm người dùng)
Hệ thống phục vụ ba nhóm người dùng chính có các đặc điểm nghiệp vụ và mức độ phân quyền hoàn toàn khác biệt:
Nhóm người dùng
Đặc điểm nghiệp vụ
Vai trò và quyền hạn đối với hệ thống eKYC
Khách hàng cá nhân
Người dân có nhu cầu mở tài khoản ngân hàng trực tuyến. Đa dạng về độ tuổi, trình độ công nghệ, sử dụng các dòng điện thoại thông minh khác nhau. Cần trải nghiệm đơn giản, trực quan, tốc độ xử lý nhanh.
Sử dụng Mobile App để thực hiện quy trình đăng ký, xác thực eKYC. Chỉ có quyền truy cập thông tin cá nhân của chính mình. Yêu cầu tính hướng dẫn và thông báo lỗi rõ ràng.
Đội ngũ Vận hành <br>(Operation / Admin)
Nhân viên nghiệp vụ của ABC Bank. Am hiểu quy trình mở tài khoản và các tiêu chuẩn kiểm soát rủi ro của ngân hàng. Xử lý các hồ sơ rơi vào trạng thái ngoại lệ (Manual Review/Pending).
Truy cập hệ thống quản trị (Admin Portal). Xem chi tiết hồ sơ eKYC bị nghi ngờ lỗi hoặc cảnh báo rủi ro thấp/trung bình. Có quyền phê duyệt thủ công hoặc từ chối sau khi đối chiếu thực tế.
Bộ phận Kiểm toán & Tuân thủ <br>(Compliance / Auditor)
Chuyên viên kiểm soát rủi ro, tuân thủ pháp luật và kiểm toán nội bộ. Cần dữ liệu minh bạch, có tính lịch sử cao để phục vụ báo cáo ngân hàng nhà nước hoặc kiểm tra định kỳ.
Quyền truy cập xem toàn bộ audit log hệ thống eKYC. Truy xuất thông tin so khớp, lịch sử phê duyệt tự động/thủ công. Không có quyền sửa đổi dữ liệu hoặc can thiệp trực tiếp vào luồng xử lý hồ sơ.

2.3. Constraints (Các giới hạn về luật pháp, công nghệ)
Hệ thống mở tài khoản trực tuyến eKYC chịu ràng buộc khắt khe bởi các quy định pháp lý quốc gia và các giới hạn công nghệ hiện tại:
**Giới hạn Pháp lý (NHNN):**Quy định pháp lý của Ngân hàng Nhà nước (Thông tư 16/2020/TT-NHNN) về việc mở và sử dụng tài khoản thanh toán bằng phương thức điện tử, bắt buộc giới hạn hạn mức giao dịch đối với tài khoản mở bằng eKYC (ví dụ: tối đa 100 triệu VND/tháng) nếu không xác thực trực tiếp.
**Tuân thủ Bảo vệ Dữ liệu:**Nghị định 13/2023/NĐ-CP về bảo vệ dữ liệu cá nhân đòi hỏi ngân hàng phải có sự đồng ý rõ ràng của khách hàng trước khi thu thập, xử lý dữ liệu sinh trắc học và thông tin cá nhân nhạy cảm.
**Giới hạn Thiết bị & Môi trường:**Quy trình định danh phụ thuộc lớn vào chất lượng camera trước/sau của thiết bị khách hàng và điều kiện ánh sáng môi trường xung quanh khi chụp giấy tờ và quét khuôn mặt.
**Tỷ lệ sai lệch thuật toán:**Độ chính xác của các thuật toán AI (OCR, Face Matching) không đạt mức tuyệt đối 100%. Hệ thống phải chấp nhận tỷ lệ sai sót nhất định (FAR - False Acceptance Rate, FRR - False Rejection Rate) và được cấu hình ngưỡng an toàn phù hợp.
**Giới hạn Kết nối mạng:**Kết nối Internet (3G/4G/5G/Wifi) của người dùng cuối có thể chập chờn, yêu cầu hệ thống phải tối ưu dung lượng ảnh truyền tải và có cơ chế lưu nháp dữ liệu từng bước.
Phần 3: Specific Functional Requirements (Yêu cầu chức năng chi tiết)
Phần này mô tả chi tiết các yêu cầu chức năng cho 4 module lõi tạo nên quy trình eKYC Onboarding của ABC Bank.
3.1. Module 1: Đăng ký tài khoản (Account Registration)
Module này chịu trách nhiệm thu thập thông tin định danh số liên lạc cơ bản và xác thực số điện thoại của khách hàng trước khi bước vào quy trình eKYC sinh trắc học nhạy cảm.
Mã yêu cầu
Chức năng chi tiết
Mô tả yêu cầu hệ thống
Tiêu chí chấp nhận (UAT)
FR-REG-01
Khởi tạo đăng ký trực tuyến
Hệ thống cho phép khách hàng nhấn chọn nút "Mở tài khoản trực tuyến" ngay tại màn hình chào của ứng dụng di động.
Màn hình chuyển đến form nhập liệu một cách mượt mà dưới 1 giây.
FR-REG-02
Thu thập thông tin liên hệ cơ bản
Cung cấp form nhập các trường thông tin: Số điện thoại (bắt buộc), Địa chỉ Email (bắt buộc), Họ và tên (tự nhập nháp), Ngày sinh, Mã giới thiệu (nếu có) và Checkbox xác nhận đồng ý điều khoản xử lý dữ liệu cá nhân theo Nghị định 13.
Có validate định dạng số điện thoại Việt Nam (10 số, đầu số hợp lệ), định dạng Email (có @). Bắt buộc khách hàng tick chọn đồng ý điều khoản mới cho phép nhấn tiếp tục.
FR-REG-03
Gửi mã xác thực OTP
Sau khi gửi thông tin cơ bản hợp lệ, hệ thống gọi dịch vụ thông báo gửi mã OTP (6 chữ số) đến số điện thoại đăng ký qua kênh SMS hoặc OTT.
Mã OTP phải được gửi đến thiết bị khách hàng trong vòng 15 giây. Thời gian hiệu lực của mã OTP là 120 giây (có bộ đếm ngược hiển thị trên màn hình).
FR-REG-04
Xác thực OTP và Khóa số lần thử
Khách hàng nhập mã OTP để xác minh tính sở hữu của số điện thoại. Hệ thống kiểm tra tính chính xác và thời hạn hiệu lực.
Nếu OTP đúng, chuyển sang màn hình chụp giấy tờ. Nếu OTP sai, cho phép nhập lại tối đa 3 lần. Vượt quá 3 lần sai, khóa chức năng gửi OTP tới số điện thoại này trong 30 phút để phòng chống tấn công brute-force.

3.2. Module 2: Upload & Đọc CCCD (OCR)
Module này thực hiện nhiệm vụ chụp ảnh giấy tờ tùy thân của khách hàng (Căn cước công dân - CCCD), tự động đánh giá chất lượng ảnh, trích xuất thông tin văn bản bằng OCR và cho phép đối soát.
Mã yêu cầu
Chức năng chi tiết
Mô tả yêu cầu hệ thống
Tiêu chí chấp nhận (UAT)
FR-OCR-01
Hướng dẫn chụp ảnh CCCD trực quan
Hệ thống hiển thị khung hướng dẫn (overlay) trên camera giúp người dùng căn chỉnh hai mặt trước/sau của CCCD.
Khung overlay tự động điều chỉnh theo kích thước màn hình, hiển thị cảnh báo hướng dẫn rõ ràng dạng text (ví dụ: "Hãy đặt CCCD nằm trong khung hình").
FR-OCR-02
Chụp ảnh hai mặt và kiểm tra chất lượng ảnh thô
Hỗ trợ khách hàng chụp ảnh mặt trước và mặt sau CCCD. SDK tích hợp thực hiện kiểm tra chất lượng ảnh cục bộ ngay trên thiết bị trước khi gửi lên máy chủ.
Phát hiện ảnh mờ, lóa sáng, thiếu góc, mất chữ, chụp sai loại giấy tờ (không phải CCCD). Nếu phát hiện lỗi chất lượng, dừng luồng gửi và thông báo cụ thể (ví dụ: "Ảnh bị mờ, vui lòng chụp lại"). Chỉ cho phép truyền ảnh đạt chuẩn lên server.
FR-OCR-03
Trích xuất dữ liệu bằng OCR
Hệ thống backend gửi ảnh CCCD đạt chuẩn sang dịch vụ OCR để tự động phân tích và trích xuất dữ liệu văn bản.
Thời gian trích xuất dữ liệu từ hai ảnh mặt trước và sau phải dưới 5 giây. Trích xuất thành công đầy đủ các trường: Số CCCD, Họ tên, Ngày sinh, Giới tính, Quê quán, Địa chỉ thường trú, Ngày cấp, Nơi cấp.
FR-OCR-04
Đối soát và xác nhận thông tin OCR
Hiển thị thông tin trích xuất lên màn hình cho khách hàng kiểm tra lại chéo với bản giấy.
Ngăn chặn sửa đổi các trường thông tin nhạy cảm định danh (Họ tên, Số CCCD, Ngày sinh). Cho phép sửa đổi hoặc điền thêm các trường thông tin phụ (ví dụ: Nghề nghiệp, Nơi ở hiện tại nếu khác thường trú). Yêu cầu người dùng nhấn nút "Xác nhận thông tin" để ký số xác thực.

3.3. Module 3: Xác thực khuôn mặt (Face Verification)
Module này thực hiện xác minh khuôn mặt của khách hàng thông qua kiểm tra thực thể sống (Liveness Check) và so khớp hình ảnh với giấy tờ gốc (Face Matching) để ngăn ngừa giả mạo.
Mã yêu cầu
Chức năng chi tiết
Mô tả yêu cầu hệ thống
Tiêu chí chấp nhận (UAT)
FR-FAC-01
Quét khuôn mặt thời gian thực (Selfie Scan)
Kích hoạt camera trước, hiển thị khung tròn định vị khuôn mặt trên màn hình điện thoại.
Camera tự động phát hiện khuôn mặt và tự động chụp/quay khi khuôn mặt khớp đúng khung tròn định vị.
FR-FAC-02
Kiểm tra thực thể sống (Liveness Detection)
Hệ thống yêu cầu khách hàng thực hiện các cử động ngẫu nhiên (chớp mắt, quay đầu trái/phải, mỉm cười) hoặc sử dụng giải pháp Liveness thụ động (Passive) để phân tích chiều sâu và cấu trúc da.
Phát hiện và chặn đứng 100% các hành vi giả mạo bằng ảnh tĩnh, video chạy lại trên màn hình khác, mặt nạ silicon hoặc deepfake. Trả về trạng thái Liveness: Đạt (Pass) hoặc Không đạt (Fail).
FR-FAC-03
So khớp khuôn mặt (Face Matching)
Hệ thống lấy ảnh chân dung trích xuất từ CCCD (Module 2) đối chiếu với ảnh khuôn mặt người thật vừa quét ở bước Liveness.
Dịch vụ Face Matching trả về điểm số tương đồng (Matching Score) dạng phần trăm (%). Hệ thống so sánh với ngưỡng cấu hình an toàn (mặc định là >= 85%). Nếu điểm đạt ngưỡng, ghi nhận xác thực thành công. Nếu dưới ngưỡng, từ chối hồ sơ.
FR-FAC-04
Giới hạn số lần thử và hỗ trợ thử lại
Cho phép khách hàng thử lại tối đa 3 lần cho cả bước Liveness và Face Matching nếu xảy ra lỗi do khách quan (ánh sáng yếu, di chuyển đầu quá nhanh).
Hiển thị thông báo hướng dẫn sửa sai cụ thể (ví dụ: "Không đủ ánh sáng, vui lòng di chuyển đến nơi sáng hơn"). Sau 3 lần thử lại thất bại liên tiếp, khóa luồng eKYC của khách hàng trong vòng 24 giờ để đề phòng gian lận thử nghiệm.

3.4. Module 4: Kích hoạt tài khoản (Account Activation)
Module này thực hiện các bước đối soát kiểm tra rủi ro cuối cùng, tương tác với hệ thống Core Banking để đăng ký thông tin khách hàng, cấp tài khoản thanh toán và hoàn tất quá trình Onboarding.
Mã yêu cầu
Chức năng chi tiết
Mô tả yêu cầu hệ thống
Tiêu chí chấp nhận (UAT)
FR-ACT-01
Kiểm tra trùng lặp thông tin khách hàng
Hệ thống đối chiếu Số CCCD, Số điện thoại của khách hàng đăng ký mới với dữ liệu khách hàng hiện hữu trên Core Banking.
If số CCCD hoặc Số điện thoại đã tồn tại CIF trên Core Banking, hệ thống lập tức dừng luồng tạo mới và chuyển hướng sang luồng "Đăng ký dịch vụ ngân hàng số cho khách hàng hiện hữu" thay vì tạo CIF mới.
FR-ACT-02
Kiểm tra danh sách đen AML và Gian lận
Thông tin khách hàng được gửi song song sang hệ thống phòng chống rửa tiền (AML) và danh sách cảnh báo gian lận (Fraud Detection System).
If phát hiện khách hàng thuộc danh sách đen của NHNN hoặc nghi vấn gian lận cao, hệ thống lập tức từ chối phê duyệt tự động và chuyển hồ sơ sang bộ phận Vận hành/Kiểm soát rủi ro để xử lý thủ công (Manual Review).
FR-ACT-03
Phê duyệt tự động (Rule Engine)
Một bộ động cơ quy tắc (Rule Engine) tổng hợp toàn bộ kết quả kiểm tra eKYC: OTP hợp lệ, OCR đạt chuẩn, Liveness Đạt, Face Matching >= 85%, AML/Fraud không cảnh báo rủi ro.
If tất cả điều kiện ĐẠT, hệ thống tự động đưa ra quyết định phê duyệt (Auto Approve). Quy trình diễn ra tự động trong vòng dưới 1 giây.
FR-ACT-04
Tạo CIF và Cấp số tài khoản tự động
Đối với hồ sơ được phê duyệt tự động, hệ thống gọi API đồng bộ sang hệ thống Core Banking để thực hiện: Tạo mã khách hàng (CIF) mới, Khởi tạo tài khoản thanh toán tiền gửi thanh toán VND.
Số tài khoản thanh toán được khởi tạo thành công và trả về hệ thống eKYC trong vòng 3 giây dưới dạng kết nối thời gian thực.
FR-ACT-05
Thông báo kết quả mở tài khoản thành công
Hệ thống kích hoạt dịch vụ thông báo gửi SMS và Email chúc mừng khách hàng, trong đó chứa Số tài khoản mới được cấp.
Nội dung SMS/Email không được chứa thông tin nhạy cảm khác như mật khẩu mặc định hoặc số CCCD để đảm bảo an toàn thông tin.
FR-ACT-06
Thiết lập thông tin ứng dụng đầu cuối
Khách hàng được yêu cầu thiết lập mật khẩu đăng nhập cá nhân, cài đặt mã PIN giao dịch (Smart OTP) và kích hoạt FaceID/TouchID trên ứng dụng di động để sử dụng tài khoản.
Bắt buộc mật khẩu có độ mạnh tối thiểu (chữ hoa, chữ thường, số, ký tự đặc biệt, độ dài >= 8). Lưu trữ mã hóa mật khẩu ở dạng băm muối (salted hash) trên máy chủ ngân hàng.

★ XỬ LÝ LUỒNG NGOẠI LỆ: Đối với các hồ sơ gặp sự cố kết nối kỹ thuật (Core Banking Timeout) hoặc kết quả eKYC nằm trong vùng xám rủi ro trung bình, hồ sơ sẽ được lưu trạng thái Pending. Hệ thống sẽ tự động retry 3 lần. Nếu vẫn thất bại, hệ thống gửi thông báo lỗi chung cho khách hàng và tự động đẩy hồ sơ lên hàng đợi hậu kiểm của Admin nghiệp vụ xử lý.
Phần 4: Non-Functional Requirements (Yêu cầu phi chức năng)
Để đảm bảo hệ thống eKYC hoạt động an toàn, nhanh chóng và tin cậy trong môi trường tài chính số cạnh tranh, hệ thống bắt buộc phải đáp ứng đầy đủ các tiêu chuẩn kỹ thuật phi chức năng dưới đây:
4.1. Security (Bảo mật dữ liệu cá nhân)
Bảo mật là tiêu chí tối quan trọng của hệ thống eKYC của ABC Bank nhằm bảo vệ quyền riêng tư của khách hàng và tuân thủ các quy định bảo mật ngân hàng:
**Mã hóa dữ liệu tại chỗ (Encryption at Rest):**Dữ liệu thông tin cá nhân (Số CCCD, họ tên, ngày sinh) và dữ liệu sinh trắc học khuôn mặt phải được mã hóa khi lưu trữ trong cơ sở dữ liệu bằng thuật toán mã hóa mạnh AES-256.
**Mã hóa dữ liệu trên đường truyền (Encryption in Transit):**Toàn bộ đường truyền dữ liệu (data in transit) giữa ứng dụng di động của khách hàng, máy chủ eKYC Gateway và các dịch vụ AI liên kết phải được thiết lập qua giao thức HTTPS bảo mật bằng chứng chỉ mã hóa TLS 1.3.
**Quản lý phiên làm việc chặt chẽ:**Sử dụng mã hóa Token JWT (JSON Web Token) cho mỗi phiên đăng ký định danh. Phiên làm việc (session) của khách hàng tự động hết hạn và bị thu hồi quyền truy cập (Session Timeout) nếu không có tương tác trên màn hình quá 5 phút.
**Chống giả mạo thiết bị và ứng dụng:**Nhúng các module bảo mật nâng cao vào SDK trên thiết bị di động để nhận diện và ngăn chặn các hành vi gian lận kỹ thuật: Phát hiện thiết bị đã bị Root/Jailbreak, chặn đứng kỹ thuật chèn luồng video giả lập camera (Virtual Camera Injection) và ngăn chặn tấn công phát lại (Replay Attack).
**Phân quyền truy cập và lưu vết kiểm toán:**Phân quyền truy cập tài nguyên nghiêm ngặt (Role-Based Access Control - RBAC). Chỉ những nhân viên nghiệp vụ có thẩm quyền (Operation Team) mới được xem ảnh CCCD gốc và điểm số sinh trắc học eKYC trong hàng đợi hậu kiểm. Mọi hoạt động xem dữ liệu cá nhân phải được hệ thống ghi log kiểm toán không thể xóa sửa.
4.2. Performance (Thời gian phản hồi API)
Để mang lại trải nghiệm Onboarding mượt mà, hạn chế tỷ lệ khách hàng rời bỏ ứng dụng giữa chừng, hệ thống phải đáp ứng các tiêu chuẩn hiệu năng cao:
**Tốc độ xử lý OCR:**Thời gian phản hồi (API Response Time) của dịch vụ OCR trích xuất ký tự trên CCCD (bao gồm cả hai mặt trước và sau) phải dưới 5 giây trong điều kiện kết nối mạng thông thường.
**Tốc độ xác thực Sinh trắc học:**Thời gian xử lý thuật toán kiểm tra thực thể sống Liveness Check kết hợp đối sánh ảnh khuôn mặt Face Matching phải dưới 10 giây đối với một yêu cầu xác thực.
**Tổng thời gian quy trình (E2E Onboarding):**Tổng thời gian hoàn tất toàn bộ quy trình Onboarding mở tài khoản trực tuyến từ bước nhập số điện thoại đến khi cấp số tài khoản thành công phải diễn ra trong vòng 3 đến 5 phút (đối với khách hàng cung cấp dữ liệu hợp lệ và không gặp ngoại lệ rủi ro).
**Khả năng chịu tải và thông lượng (Throughput):**Hệ thống eKYC Gateway được thiết kế với kiến trúc Microservices có khả năng mở rộng quy mô tự động (Auto-scaling). Đảm bảo hệ thống chịu tải tối thiểu 500 giao dịch đồng thời trên giây (500 TPS) ở điều kiện tải thông thường và có thể scale lên 2000 TPS trong các chiến dịch marketing lớn.
4.3. Availability (Tính sẵn sàng của hệ thống)
Hệ thống định danh số eKYC phục vụ khách hàng mọi lúc, mọi nơi nên tính liên tục của dịch vụ phải được cam kết ở mức tối đa:
**Thời gian hoạt động liên tục:**Độ sẵn sàng hoạt động liên tục (Uptime SLA) của hệ thống eKYC Gateway đạt tối thiểu 99.5%, hoạt động 24/7/365, cho phép bảo trì hệ thống trực tuyến (Live deployment) không làm gián đoạn người dùng cuối.
**Cơ chế tự phục hồi và Fallback:**Khi dịch vụ AI của đối tác bên thứ ba (như OCR Service hoặc Liveness Service) gặp lỗi kết nối hoặc mất tín hiệu tạm thời, hệ thống eKYC Gateway phải triển khai cơ chế retry tự động (tối đa 3 lần, giãn cách 1 giây) và có cơ chế fallback (ví dụ: tự động định tuyến sang nhà cung cấp dịch vụ dự phòng hoặc đưa hồ sơ vào hàng đợi chờ xử lý bất đồng bộ), đảm bảo ứng dụng của khách hàng không bị crash hoặc treo cứng.
**Lưu trữ trạng thái tạm (State persistence):**Triển khai tính năng tự động lưu tạm hồ sơ khách hàng (Auto-draft). Khi khách hàng đang thực hiện dở quy trình eKYC (ví dụ đã chụp xong CCCD nhưng mất mạng trước khi quét khuôn mặt), hệ thống sẽ lưu trữ trạng thái hồ sơ tạm trong 24 giờ. Khi kết nối lại, khách hàng có thể tiếp tục từ bước bị gián đoạn mà không cần thực hiện lại toàn bộ quy trình chụp giấy tờ từ đầu.
Phần 5: Visual Diagram (Sơ đồ trực quan)
5.1. Use Case Diagram mô tả luồng thao tác của User và System
Dưới đây là mã nguồn sơ đồ Use Case Diagram được sinh bằng ngôn ngữ đặc tả Mermaid. Sơ đồ này mô tả chi tiết các tác nhân (Actors) bao gồm Khách hàng cá nhân, Đội ngũ Vận hành (Admin) tương tác với các chức năng hệ thống eKYC và các hệ thống vệ tinh (OCR, Liveness, Face Matching, Core Banking, AML, Notification).
%% Use Case Diagram - eKYC Onboarding System (ABC Bank)
graph TD
%% Tác nhân (Actors)
Customer[/"Khách hàng cá nhân"\ ]
Admin[/"Đội ngũ Vận hành (Admin)"\ ]
<br/>subgraph "Hệ thống Đối tác & Nội bộ"
OCR[Dịch vụ OCR]
Liveness[Dịch vụ Liveness]
FaceMatching[Dịch vụ Face Matching]
Core[Hệ thống Core Banking]
AML[Hệ thống AML / Fraud]
Notify[Dịch vụ Thông báo]
end
<br/>subgraph "Hệ thống Mở tài khoản trực tuyến eKYC"
UC1(["UC-01: Khởi tạo & Xác thực OTP"])
UC2(["UC-02: Chụp ảnh & OCR CCCD"])
UC3(["UC-03: Kiểm tra Liveness"])
UC4(["UC-04: So khớp khuôn mặt"])
UC5(["UC-05: Kiểm tra trùng lặp & AML"])
UC6(["UC-06: Phê duyệt & Cấp tài khoản"])
UC7(["UC-07: Xử lý ngoại lệ (Manual Review)"])
end
<br/>%% Mối quan hệ giữa Khách hàng và các Use Case
Customer --> UC1
Customer --> UC2
Customer --> UC3
Customer --> UC4
<br/>%% Mối quan hệ giữa Admin và các Use Case
Admin --> UC7
<br/>%% Kết nối hệ thống bên thứ 3 và nội bộ với các Use Case
UC1 --- Notify
UC2 --- OCR
UC3 --- Liveness
UC4 --- FaceMatching
UC5 --- Core
UC5 --- AML
UC6 --- Core
UC6 --- Notify
UC7 --- Core
<br/>%% Luồng tuần tự/phụ thuộc nghiệp vụ giữa các Use Case
UC1 -.->|include| UC2
UC2 -.->|include| UC3
UC3 -.->|include| UC4
UC4 -.->|include| UC5
UC5 -.->|include| UC6
UC5 -.->|alternate| UC7
5.2. Giải thích ý nghĩa của Use Case Diagram
Sơ đồ trên biểu diễn các mối quan hệ nghiệp vụ chính trong hệ thống eKYC:
**Tác nhân Khách hàng cá nhân (Primary Actor):**Người tải ứng dụng, đăng ký thông tin cá nhân và là đối tượng trực tiếp thực hiện các bước định danh từ bước UC-01 đến UC-04.
**Tác nhân Đội ngũ Vận hành (Admin):**Nhân viên nghiệp vụ ngân hàng chỉ can thiệp vào hệ thống thông qua UC-07 (Xử lý ngoại lệ) khi hệ thống tự động không thể đưa ra quyết định an toàn.
**Các Tác nhân Hệ thống (Secondary Actors):**Dịch vụ OCR, Liveness, Face Matching đóng vai trò hỗ trợ phân tích dữ liệu sinh trắc học và giấy tờ. Core Banking và AML hỗ trợ kiểm tra tài khoản trùng, danh sách đen rửa tiền và lưu thông tin CIF chính thức.
**Quy tắc luồng xử lý:**Các bước từ UC-01 đến UC-06 là luồng nghiệp vụ đi tuần tự (luồng chính thành công - Happy Path). Nếu bước UC-05 phát hiện rủi ro nghi vấn ở mức trung bình hoặc có lỗi kết nối Core Banking, hệ thống sẽ rẽ nhánh sang luồng thay thế UC-07 để chuyển hồ sơ về cho Đội ngũ Vận hành xử lý thủ công.