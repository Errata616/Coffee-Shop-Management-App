# PROJECT_RULES.md — CafePOS (Android Studio - Kotlin)

> **LƯU Ý BẮT BUỘC DÀNH CHO AI & THÀNH VIÊN NHÓM:**
> Mọi đoạn code sinh ra bởi AI PHẢI sử dụng **ngôn ngữ Kotlin** và tuân thủ tuyệt đối Kiến trúc, Tech Stack, Cấu trúc thư mục, Hợp đồng Contract và Database Schema trong file này. KHÔNG sinh code Java, KHÔNG tự ý đổi tên trường Firestore, KHÔNG thêm thư viện ngoài danh sách đã chốt, và KHÔNG sửa file thuộc phạm vi của thành viên khác.

---

## 1. Tổng quan & Tech Stack cố định (Kotlin Stack)

- **Ngôn ngữ:** Kotlin (`100%`, không dùng Java).
- **Min SDK:** 26 (Android 8.0) | **Target/Compile SDK:** 35.
- **UI Framework:** **Jetpack Compose + Material Design 3**.
- **Điều hướng màn hình:** `androidx.navigation:navigation-compose` (`NavHost`).
- **Kiến trúc:** MVVM + Repository Pattern (`Screen` -> `ViewModel (StateFlow)` -> `Repository` -> `Firebase`).
- **Dependency Injection:** Hilt (`@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltViewModel`, `@Inject`, dùng `KSP` hoặc `kapt`).
- **Async / State:** Kotlin Coroutines, `StateFlow` (UI state), `callbackFlow` (Firestore real-time listener).
- **Backend (BaaS):** Firebase (`FirebaseAuth`, `Cloud Firestore`, `FirebaseStorage`).
- **Phạm vi thông báo (2 tuần):** Dùng Firestore real-time listener hiển thị thông báo khi app đang mở (`in-app`). **KHÔNG làm Push Notification (FCM)** trong giai đoạn này.
- **Thư viện dùng chung đã chốt:**
  - Navigation: `androidx.navigation:navigation-compose`
  - Load ảnh (Menu & VietQR): **Coil** (`io.coil-kt:coil-compose`)
  - Biểu đồ (Admin): **Vico** (`com.patrykandpatrick.vico:compose-m3`) hoặc `MPAndroidChart`
  - Tạo PDF hóa đơn: `InvoicePdfGenerator` dùng `android.graphics.pdf.PdfDocument` (bắt buộc chạy trên `Dispatchers.IO`)
  - VietQR động: Render URL `https://img.vietqr.io/image/<BANK_ID>-<ACCOUNT_NO>-compact2.png?amount=<AMOUNT>&addInfo=<ORDER_CODE>` bằng Coil `AsyncImage`.

---

## 2. Cấu trúc thư mục & Phân quyền chi tiết (Team 4 người)

Tuyệt đối code đúng trong package của mình để tránh Git Merge Conflict:

```text
app/src/main/java/com/team/cafepos/
├── core/                         # [CHỈ NGƯỜI 1 - DUY ĐƯỢC SỬA]
│   ├── di/                       # Hilt Modules (FirebaseModule, RepositoryModule, Fake Contracts)
│   ├── domain/                   # Shared Interfaces & Fake implementations để build từ ngày 2
│   ├── model/                    # Toàn bộ Data Classes ánh xạ với Firestore
│   ├── navigation/               # AppNavHost & Route constants
│   ├── theme/                    # Color, Type, Theme (Material 3)
│   ├── utils/                    # CurrencyFormatter, DateUtils, UiResult, SeedData
│   └── CafePosApplication.kt     # @HiltAndroidApp
│
└── feature/
    ├── auth_order/               # [NGƯỜI 1 - DUY] Tài khoản, Bàn, Order
    ├── kitchen_payment/          # [NGƯỜI 2 - KHẢI] Pha chế (KDS), Thanh toán, VietQR, PDF
    ├── menu_inventory/           # [NGƯỜI 3 - PHƯỚC] Menu, Công thức, Kho nguyên liệu
    └── shift_analytics/          # [NGƯỜI 4 - AN] Ca làm việc, Khuyến mãi, Thông báo, Dashboard
```

### Phân công chi tiết từng thành viên:

1. **Người 1 – Duy (`core/` + `feature/auth_order/`):**
   - **Nền tảng:** Gradle, `libs.versions.toml`, `AndroidManifest.xml`, kết nối Firebase, `di/`, `model/`, `domain/`, `navigation/`, `theme/`, `utils/` (gồm `SeedData`), `firestore.rules`, quản lý Firestore Indexes, review PR.
   - **Bản giả (Fake):** Viết Fake cho toàn bộ 5 Contract (`MenuContract`, `InventoryContract`, `ShiftContract`, `PromotionContract`, `NotificationContract`) để cả nhóm build và chạy UI độc lập từ ngày 2.
   - **Repository:** `AuthRepository`, `UserRepository`, `TableRepository`, `OrderRepository`.
   - **Màn hình:** `LoginScreen`, `UserManagementScreen`, `TableMapScreen`, `TableManagementScreen`, `OrderScreen`, `CartScreen`, `OrderDetailScreen`.
   - **Logic chính:** Khóa tài khoản `isActive = false`; tạo đơn, ghi `order_items` và đổi bàn sang `OCCUPIED` trong một transaction; gọi thêm món, hủy món có lý do.

2. **Người 2 – Khải (`feature/kitchen_payment/`):**
   - **Repository:** `KitchenRepository`, `PaymentRepository`.
   - **Màn hình:** `KitchenScreen` (KDS), `CheckoutScreen`, `VietQrSection`, `PaymentHistoryScreen`.
   - **Thành phần phụ trợ:** `InvoicePdfGenerator` chạy trên `Dispatchers.IO`.
   - **Logic chính:** Món đi từ `PENDING` -> `PREPARING` -> `DONE`, báo `ORDER_READY` qua `NotificationContract`; bàn chuyển `PAYMENT_PENDING` khi chờ trả tiền; transaction thanh toán kiểm tra đơn còn `OPEN`, đóng bàn về `AVAILABLE` (nếu `DINE_IN`), ghi nhận ca qua `ShiftContract`, sau đó gọi trừ kho qua `InventoryContract`. Áp dụng mã giảm giá qua `PromotionContract`.

3. **Người 3 – Phước (`feature/menu_inventory/`):**
   - **Repository:** `CategoryRepository`, `ProductRepository`, `IngredientRepository`, `StockLogRepository`.
   - **Cài đặt Contract:** `InventoryContract`, `MenuContract`.
   - **Màn hình:** `CategoryScreen`, `ProductListScreen`, `ProductEditScreen` (size, topping, công thức), `IngredientScreen`, `StockAdjustScreen`, `StockLogScreen`.
   - **Logic chính:** Gộp nguyên liệu theo công thức của từng món rồi trừ bằng Firestore transaction; ghi `stock_logs`; cảnh báo `LOW_STOCK` qua `NotificationContract`; tự đổi `isAvailable` khi hết nguyên liệu; xóa mềm món (`isDeleted = true`).
   - **Lưu ý nghiệp vụ:** Schema hiện chỉ có **một công thức cho mỗi món**, nên `size` và `topping` không làm đổi lượng trừ kho.

4. **Người 4 – An (`feature/shift_analytics/`):**
   - **Repository:** `ShiftRepository`, `PromotionRepository`, `NotificationRepository`, `AnalyticsRepository`.
   - **Cài đặt Contract:** `ShiftContract`, `PromotionContract`, `NotificationContract`.
   - **Màn hình:** `OpenShiftScreen`, `CloseShiftScreen`, `PromotionScreen`, `NotificationScreen`, `DashboardScreen`.
   - **Logic chính:** Mỗi nhân viên chỉ có tối đa một ca `OPEN`; đối soát tiền két (`actualClosingCash - expectedClosingCash`); kiểm tra hạn (`startDate`..`endDate`) và điều kiện mã giảm giá (`minOrderValue`, `isActive`); biểu đồ doanh thu theo ngày, tiền mặt so với QR, món bán chạy.
   - **Lưu ý thông báo:** Dùng Firestore listener, chỉ hiện khi app đang mở. Không làm push notification (FCM) trong 2 tuần này.

### Quy tắc sửa file dùng chung:
- Không tự ý sửa `build.gradle.kts`, `libs.versions.toml`, `AndroidManifest.xml`, `strings.xml`, `firestore.rules`, hoặc bất kỳ file nào trong `core/`.
- Cần thêm thư viện, thêm trường Model, thêm Index Firestore, hoặc thêm Route mới: **báo Duy (Người 1)** cập nhật vào nhánh `develop`, sau đó cả nhóm `git pull` về.

---

## 3. Quy tắc viết code Kotlin bắt buộc cho AI (Coding Guardrails)

1. **Quy tắc Data Class cho Firestore (CỰC KỲ QUAN TRỌNG):**
   - Mọi `data class` trong `core/model/` BẮT BUỘC phải gán **giá trị mặc định cho tất cả các tham số** (VD: `val uid: String = ""`) để Kotlin tự sinh constructor không tham số cho Firestore `.toObject(...)`.
   - Với biến `Boolean` bắt đầu bằng `is` (VD: `isActive`, `isAvailable`, `isDeleted`), phải dùng `var` hoặc gắn `@get:PropertyName("isActive") @set:PropertyName("isActive")` để tránh Firestore tự cắt tiền tố `is` khi serialize.
2. **Tách lớp nghiêm ngặt (Strict MVVM):**
   - `Screen` (Composable) phải stateless tối đa: chỉ nhận `uiState` và truyền `onEvent`/lambda về `ViewModel`. Tuyệt đối không gọi `FirebaseFirestore` hay chứa business logic trong Composable.
   - `ViewModel` chỉ giữ `MutableStateFlow<XxxUiState>` (expose dạng `StateFlow` qua `.asStateFlow()`), gọi `Repository` hoặc `Contract`, không giữ `Context` hay `Activity`.
   - `Repository` chứa toàn bộ logic đọc/ghi Firestore. Dùng `try/catch` với `.await()` trả về `Result<T>` cho tác vụ 1 lần, và `callbackFlow` + `addSnapshotListener` (nhớ `awaitClose { listener.remove() }`) cho dữ liệu real-time.
3. **Luật Firestore Transaction & An toàn dữ liệu:**
   - Các thao tác nhạy cảm dễ xung đột (Tạo đơn + `order_items` + `OCCUPIED`, Thanh toán đơn `OPEN` + Đóng bàn, Trừ kho nguyên liệu + ghi `stock_logs`) **BẮT BUỘC** dùng `firestore.runTransaction { ... }.await()` hoặc `WriteBatch`.
   - **Bắt buộc Read-All-First trong Transaction:** Mọi lệnh `transaction.get(...)` phải thực hiện xong **trước** bất kỳ lệnh ghi (`transaction.set` / `transaction.update` / `transaction.delete`) nào.
   - Không cho phép giá tiền, số lượng nhập vào `< 0`.
   - Nút bấm quan trọng (Tạo Order, Xác nhận thanh toán, Chốt ca, Điều chỉnh kho) phải kiểm tra `isSubmitting` để chống nhấn đúp (double-click) gây trùng đơn/trùng giao dịch.
   - Mọi thao tác bất đồng bộ đều có `isLoading`, `errorMessage` rõ ràng hiển thị lên UI (Snackbar/Dialog).
4. **Ngôn ngữ hiển thị & Code:**
   - Tên biến, tên hàm, tên class, tên collection/field DB: **Tiếng Anh chuẩn**.
   - Text hiển thị trên giao diện người dùng (Label, Button, Toast, Error message): **Tiếng Việt tự nhiên, ngắn gọn**.

---

## 4. Database Schema đóng băng (Cloud Firestore)

AI phải dùng **CHÍNH XÁC** tên Collection và tên Field dưới đây. Thời gian lưu dạng `Long` (epoch millis `System.currentTimeMillis()`).

### 4.1. `users` (Tài khoản & Phân quyền)
- `uid`: `String` (Document ID = FirebaseAuth UID)
- `fullName`: `String`
- `email`: `String`
- `phone`: `String`
- `role`: `String` (`"ADMIN"` | `"STAFF"` | `"BARISTA"`)
- `isActive`: `Boolean` (`@get:PropertyName("isActive") @set:PropertyName("isActive")`)
- `createdAt`: `Long`

### 4.2. `tables` (Bàn theo khu vực)
- `tableId`: `String`
- `name`: `String` (VD: `"Bàn 01"`)
- `areaName`: `String` (VD: `"Tầng 1"`, `"Sân vườn"`)
- `capacity`: `Int`
- `status`: `String` (`"AVAILABLE"` | `"OCCUPIED"` | `"PAYMENT_PENDING"`)
- `currentOrderId`: `String?` (`null` nếu bàn trống)

### 4.3. `categories` (Danh mục món)
- `categoryId`: `String`
- `name`: `String`
- `sortOrder`: `Int`
- `isActive`: `Boolean` (`@get:PropertyName("isActive") @set:PropertyName("isActive")`)

### 4.4. `products` (Menu đồ uống/đồ ăn)
- `productId`: `String`
- `name`: `String`
- `categoryId`: `String`
- `basePrice`: `Double`
- `imageUrl`: `String`
- `sizes`: `List<ProductOption>` (`name`: `"S"/"M"/"L"`, `extraPrice`: `Double`)
- `toppings`: `List<ProductOption>` (`name`: `String`, `extraPrice`: `Double`)
- `recipe`: `List<RecipeItem>` (`ingredientId`: `String`, `ingredientName`: `String`, `quantityRequired`: `Double`) — *Chỉ có một công thức cố định cho mỗi món; size và topping không làm đổi lượng trừ kho.*
- `isAvailable`: `Boolean` (`@get:PropertyName("isAvailable") @set:PropertyName("isAvailable")`) *(Tự động set `false` nếu nguyên liệu trong `recipe` hết hàng)*
- `isDeleted`: `Boolean` (`@get:PropertyName("isDeleted") @set:PropertyName("isDeleted")`) *(Soft delete để không hỏng hóa đơn cũ)*

### 4.5. `ingredients` (Kho nguyên liệu)
- `ingredientId`: `String`
- `name`: `String`
- `unit`: `String` (`"g"`, `"ml"`, `"hộp"`, `"túi"`)
- `stockQuantity`: `Double`
- `minThreshold`: `Double` *(Dưới hoặc bằng ngưỡng này sẽ cảnh báo `LOW_STOCK`)*
- `lastUpdated`: `Long`

### 4.6. `stock_logs` (Lịch sử nhập/xuất/hủy kho)
- `logId`: `String`
- `ingredientId`: `String`
- `ingredientName`: `String`
- `changeAmount`: `Double` *(Dương nếu nhập, Âm nếu xuất/hỏng)*
- `type`: `String` (`"IMPORT"` | `"ORDER_DEDUCT"` | `"MANUAL_ADJUST"` | `"SPOILAGE"`)
- `note`: `String`
- `actorId`: `String`
- `createdAt`: `Long`

### 4.7. `orders` (Đơn hàng)
- `orderId`: `String`
- `orderNumber`: `String` (VD: `"ORD-20261203-001"`)
- `orderType`: `String` (`"DINE_IN"` | `"TAKE_AWAY"`)
- `tableId`: `String?`
- `tableName`: `String` (VD: `"Bàn 01"` hoặc `"Mang đi"`)
- `staffId`: `String`
- `staffName`: `String`
- `shiftId`: `String?`
- `status`: `String` (`"OPEN"` | `"PAID"` | `"CANCELLED"`)
- `subTotal`: `Double`
- `discountAmount`: `Double`
- `promotionCode`: `String?`
- `finalTotal`: `Double`
- `paymentMethod`: `String?` (`"CASH"` | `"VIETQR"`)
- `createdAt`: `Long`
- `paidAt`: `Long?`

### 4.8. `order_items` (Chi tiết từng món — Top-level collection để Barista query real-time dễ dàng)
- `itemId`: `String`
- `orderId`: `String`
- `tableName`: `String`
- `productId`: `String`
- `productName`: `String`
- `sizeName`: `String`
- `toppings`: `List<String>`
- `note`: `String`
- `quantity`: `Int`
- `unitPrice`: `Double` *(Đã bao gồm giá gốc + size + topping)*
- `prepStatus`: `String` (`"PENDING"` | `"PREPARING"` | `"DONE"` | `"CANCELLED"`)
- `cancelReason`: `String?`
- `cancelledBy`: `String?`
- `createdAt`: `Long`

### 4.9. `promotions` (Khuyến mãi / Voucher)
- `promotionId`: `String`
- `code`: `String` (VD: `"GIAM20"`)
- `title`: `String`
- `discountType`: `String` (`"PERCENT"` | `"FIXED"`)
- `discountValue`: `Double`
- `minOrderValue`: `Double`
- `maxDiscountAmount`: `Double?`
- `startDate`: `Long`
- `endDate`: `Long`
- `isActive`: `Boolean` (`@get:PropertyName("isActive") @set:PropertyName("isActive")`)

### 4.10. `shifts` (Ca làm việc & Đối soát két tiền)
- `shiftId`: `String`
- `staffId`: `String`
- `staffName`: `String`
- `status`: `String` (`"OPEN"` | `"CLOSED"`)
- `openingCash`: `Double`
- `totalCashSales`: `Double`
- `totalQrSales`: `Double`
- `expectedClosingCash`: `Double` (`openingCash + totalCashSales`)
- `actualClosingCash`: `Double?`
- `discrepancy`: `Double?` (`actualClosingCash - expectedClosingCash`)
- `openedAt`: `Long`
- `closedAt`: `Long?`
- `note`: `String`

### 4.11. `notifications` (Thông báo tự động & Bảng tin — chỉ hiện in-app qua Firestore listener)
- `notificationId`: `String`
- `targetRole`: `String` (`"ALL"` | `"ADMIN"` | `"STAFF"` | `"BARISTA"`)
- `type`: `String` (`"ORDER_READY"` | `"LOW_STOCK"` | `"ADMIN_NOTICE"`)
- `title`: `String`
- `message`: `String`
- `createdAt`: `Long`

*(Lưu ý cho Duy — Người 1: Nhớ tạo Composite Index trong Firebase Console / `firestore.indexes.json` cho các query phổ biến như `order_items(prepStatus, createdAt)`, `orders(status, paidAt)`, `shifts(staffId, status)`, `notifications(targetRole, createdAt)`).*

---

## 5. Hợp đồng giao tiếp giữa các Module (`core/domain/`)

Khi một module cần gọi chức năng của module khác, chỉ gọi qua 5 Interface này (Duy tạo bản Fake từ ngày 2, sau đó bind bản thật của Phước và An qua Hilt):

```kotlin
// Người 3 (Phước) cài đặt, Người 1 (Duy) gọi ở OrderScreen / CartScreen
interface MenuContract {
    fun observeActiveCategories(): Flow<List<Category>>
    fun observeAvailableProducts(): Flow<List<Product>>
}

// Người 3 (Phước) cài đặt, Người 2 (Khải) gọi sau khi transaction thanh toán thành công
interface InventoryContract {
    suspend fun deductStockForOrder(items: List<OrderItem>, actorId: String): Result<Unit>
    suspend fun syncProductAvailability(): Result<Unit>
}

// Người 4 (An) cài đặt, Người 2 (Khải) gọi ở CheckoutScreen
data class PromotionDiscountResult(
    val promotionCode: String = "",
    val discountAmount: Double = 0.0
)

interface PromotionContract {
    suspend fun validateAndCalculateDiscount(code: String, subTotal: Double): Result<PromotionDiscountResult>
    fun observeActivePromotions(): Flow<List<Promotion>>
}

// Người 4 (An) cài đặt, Người 1 (Duy) & Người 2 (Khải) gọi khi tạo đơn / thanh toán
interface ShiftContract {
    suspend fun getActiveShiftId(staffId: String): String?
    suspend fun recordPaymentToActiveShift(shiftId: String, amount: Double, paymentMethod: String): Result<Unit>
}

// Người 4 (An) cài đặt, Người 2 (Khải) & Người 3 (Phước) gọi khi ORDER_READY hoặc LOW_STOCK
interface NotificationContract {
    suspend fun sendNotification(targetRole: String, type: String, title: String, message: String): Result<Unit>
}
```

---

## 6. Quy trình Git & Mẫu Prompt chuẩn cho cả nhóm

### Quy trình Git:
- Nhánh chính: `main` (luôn chạy ổn định để demo), `develop` (nhánh tích hợp).
- Nhánh tính năng cá nhân:
  - Duy (Người 1): `feat/auth-order`
  - Khải (Người 2): `feat/kitchen-payment`
  - Phước (Người 3): `feat/menu-inventory`
  - An (Người 4): `feat/shift-analytics`
- **Cấm** push thẳng lên `main` hoặc `develop`. Luôn tạo Pull Request (PR) để Duy review và kéo `develop` về giải quyết conflict ở máy mình trước khi merge.

### Mẫu Prompt chuẩn khi nhờ AI viết code (Copy dùng chung):
> *"Đọc kỹ `PROJECT_RULES.md`. Tôi là **[Duy/Khải/Phước/An]** (Người [1/2/3/4]), đang làm trong package `feature/[ten_feature]/` bằng **Kotlin + Jetpack Compose**. Hãy giúp tôi viết từng lớp theo thứ tự (1. Repository -> 2. ViewModel dùng StateFlow -> 3. Compose Screen) cho chức năng **[tên chức năng]**. Tuân thủ đúng tên trường Firestore trong mục 4, dùng đúng `Result`, `StateFlow`, `Hilt`, `callbackFlow`, và tuân thủ luật Read-All-First nếu dùng Transaction. Không viết code Java và không sửa file ngoài phạm vi của tôi."*
