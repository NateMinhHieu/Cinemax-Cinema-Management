# Hệ thống Quản lý Rạp Chiếu Phim

Bài tập lớn môn **Lập trình Hướng đối tượng (Java)**.
Ứng dụng desktop Java Swing quản lý rạp chiếu phim: Phim, Phòng chiếu, Suất chiếu,
Khách hàng, Đặt vé và Thống kê doanh thu, lưu dữ liệu bằng **SQLite** qua JDBC.

## 1. Giới thiệu chương trình

Ứng dụng mô phỏng nghiệp vụ cơ bản của một rạp chiếu phim:

- Quản lý danh mục **phim** đang chiếu (tên, thể loại, thời lượng, đạo diễn, điểm đánh giá).
- Quản lý **phòng chiếu** (số hàng, số cột ghế).
- Quản lý **suất chiếu** (phim nào, chiếu ở phòng nào, vào lúc nào, giá vé gốc).
- Quản lý **khách hàng**.
- **Đặt vé** trực quan qua sơ đồ ghế. Loại vé (Thường/VIP/Đôi) được **xác định tự động
  theo vị trí ghế** — mỗi phòng chiếu tự cấu hình hàng nào thuộc loại nào, người dùng chỉ
  chọn ghế, không thể tự ý gán sai loại vé cho một ghế.
- **Thống kê** doanh thu có **bộ lọc theo khoảng ngày chiếu** (Hôm nay / 7 ngày qua / Tháng này /
  Toàn thời gian hoặc tự chọn khoảng ngày), số vé đã bán, doanh thu trung bình/vé, doanh thu
  theo từng phim (sắp xếp giảm dần), và **xuất báo cáo ra file CSV** mở trực tiếp được bằng Excel.
- **Hóa đơn xác nhận** hiển thị ngay sau khi đặt vé thành công (có thể copy).
- Tự động **ẩn các suất chiếu đã qua giờ** khỏi danh sách chọn khi đặt vé, và chặn đặt vé cho suất đã kết thúc.
- **Cập nhật realtime**: khi thêm/sửa/xóa Phim, Phòng chiếu, Suất chiếu, hoặc Khách hàng, các tab
  liên quan (đặc biệt tab Đặt vé) tự động làm mới ngay lập tức, không cần chuyển tab qua lại.

## 2. Danh sách chức năng

| Đối tượng     | Thêm | Sửa | Xóa | Tìm kiếm | Hiển thị danh sách | Khác |
|---------------|:---:|:---:|:---:|:---:|:---:|---|
| Phim          | ✔ | ✔ | ✔ | ✔ (theo tên) | ✔ | |
| Phòng chiếu   | ✔ | ✔ | ✔ | | ✔ | |
| Suất chiếu    | ✔ | ✔ | ✔ | | ✔ | Lọc theo phim |
| Khách hàng    | ✔ | ✔ | ✔ | ✔ (theo tên) | ✔ | |
| Vé            | ✔ (đặt vé) | | ✔ (hủy vé) | | ✔ (theo suất chiếu) | Sơ đồ ghế trực quan, chống trùng ghế |
| Thống kê      | | | | | ✔ | Doanh thu toàn rạp / theo phim |

## 3. Cấu trúc package

```
src/main/java/com/cinema/
 ├── Main.java                # Điểm khởi động, wiring dependency
 ├── model/                   # Thực thể + OOP core
 │    ├── Phim.java
 │    ├── PhongChieu.java
 │    ├── SuatChieu.java
 │    ├── KhachHang.java
 │    ├── Ve.java              # abstract class (TRỪU TƯỢNG)
 │    ├── VeThuong.java        # kế thừa Ve (KẾ THỪA + ĐA HÌNH)
 │    ├── VeVip.java           # kế thừa Ve, override tinhGiaVe() +30%
 │    ├── VeDoi.java           # kế thừa Ve, override tinhGiaVe() công thức khác
 │    ├── LoaiVe.java          # enum
 │    └── VeFactory.java       # FACTORY PATTERN tạo Ve theo loại
 ├── repository/               # REPOSITORY PATTERN + GENERIC
 │    ├── Repository.java      # interface Repository<T, ID>
 │    ├── PhimRepository.java / PhongChieuRepository.java / ...
 │    └── impl/                # cài đặt bằng JDBC (SQLite)
 ├── service/                  # nghiệp vụ + validate dữ liệu
 │    ├── PhimService.java, ... 
 │    └── impl/
 ├── controller/                # cầu nối View <-> Service
 ├── view/                      # giao diện Swing (JFrame, JPanel, JTable...)
 │    ├── MainFrame.java
 │    ├── PhimPanel.java, PhongChieuPanel.java, SuatChieuPanel.java,
 │    │   KhachHangPanel.java, DatVePanel.java, ThongKePanel.java
 ├── exception/                 # exception tự định nghĩa
 │    ├── ValidationException.java
 │    ├── NotFoundException.java
 │    ├── SeatAlreadyBookedException.java
 │    └── DataAccessException.java
 └── util/
      └── DatabaseConnection.java   # quản lý kết nối SQLite, tạo schema
```

### Áp dụng nguyên lý OOP

- **Đóng gói**: mọi thuộc tính trong `model` là `private`/`protected`, chỉ truy cập qua getter/setter.
- **Kế thừa**: `VeThuong`, `VeVip`, `VeDoi` kế thừa từ `Ve`.
- **Đa hình**: `Ve.tinhGiaVe()` và `Ve.moTaLoaiVe()` là phương thức trừu tượng, mỗi lớp con
  override theo công thức riêng; khi gọi qua tham chiếu `Ve` (ví dụ trong `VeRepositoryImpl`,
  `ThongKePanel`), Java tự chọn đúng cài đặt của lớp con tại runtime.
- **Trừu tượng**: `Ve` là `abstract class`; các interface `Repository<T,ID>`, `PhimService`,
  `VeService`,... định nghĩa hợp đồng tách biệt với cài đặt.

### Design pattern & kỹ thuật nâng cao (Mức 2)

- **SQLite qua JDBC** (không dùng file TXT/CSV).
- **Repository Pattern** + **Generic** (`Repository<T, ID>`).
- **Factory Pattern** (`VeFactory`) để tạo đúng loại vé và tái tạo lại đối tượng đa hình khi đọc từ DB.
- **Dashboard/Thống kê** doanh thu.
- Kiến trúc phân lớp rõ ràng: `view -> controller -> service -> repository -> DB`.

## 4. Class Diagram (rút gọn)

```
              ┌──────────────┐
              │  Repository  │ <<interface>>
              │  <T, ID>     │
              └───────△──────┘
       ┌───────────────┼───────────────┬───────────────┬──────────────┐
┌──────┴──────┐ ┌───────┴──────┐ ┌──────┴───────┐┌──────┴──────┐┌─────┴─────┐
│PhimRepository│ │PhongChieuRepo│ │SuatChieuRepo ││KhachHangRepo││VeRepository│
└──────△───────┘ └──────△───────┘ └──────△───────┘└──────△──────┘└─────△─────┘
       │ impl            │ impl           │ impl           │ impl        │ impl
┌──────┴───────┐ ┌────────┴───────┐┌───────┴───────┐┌───────┴──────┐┌────┴──────────┐
│PhimRepoImpl  │ │PhongChieuRepoIm││SuatChieuRepoIm││KhachHangRepoIm││VeRepositoryImpl│
│  (JDBC)      │ │  (JDBC)        ││  (JDBC)       ││  (JDBC)       ││  (JDBC)        │
└──────────────┘ └────────────────┘└───────────────┘└───────────────┘└────────────────┘

        Service (PhimService, PhongChieuService, SuatChieuService,
                  KhachHangService, VeService)  --sử dụng-->  Repository

        Controller (PhimController, ...) --sử dụng--> Service

        View (JFrame/JPanel: PhimPanel, DatVePanel, ...) --sử dụng--> Controller


                 ┌────────────────┐
                 │   Ve (abstract) │
                 │ +tinhGiaVe()    │  <<abstract>>
                 │ +moTaLoaiVe()   │  <<abstract>>
                 └────────△────────┘
          ┌────────────────┼────────────────┐
   ┌──────┴──────┐  ┌───────┴──────┐  ┌───────┴──────┐
   │  VeThuong   │  │    VeVip     │  │    VeDoi     │
   │ giá = gốc   │  │ giá=gốc*1.3  │  │giá=gốc*2*0.9 │
   └─────────────┘  └──────────────┘  └──────────────┘

                 VeFactory.taoVe(loaiVe, ...) ---> tạo đúng lớp con ở trên
```

Quan hệ dữ liệu (ERD rút gọn):
`Phim (1) ── (n) SuatChieu (n) ── (1) PhongChieu`
`SuatChieu (1) ── (n) Ve (n) ── (1) KhachHang`

## 5. Hướng dẫn chạy chương trình

### Yêu cầu

- JDK 8 trở lên (khuyến nghị JDK 17+).
- Không cần cài SQLite riêng — driver `sqlite-jdbc` (đã có sẵn trong `lib/`) tự tạo file
  `cinema.db` ngay tại thư mục chạy chương trình khi khởi động lần đầu.

### Cách 1 — Dùng script có sẵn

**Linux/Mac:**
```bash
./run.sh
```

**Windows:**
```
run.bat
```

### Cách 2 — Chạy tay bằng javac/java

```bash
# Biên dịch
mkdir out
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -cp "lib/sqlite-jdbc.jar" -d out @sources.txt

# Chạy (Linux/Mac dùng dấu ':', Windows dùng dấu ';')
java -cp "out:lib/sqlite-jdbc.jar" com.cinema.Main
```

### Cách 3 — Mở bằng IDE (IntelliJ IDEA / Eclipse / NetBeans)

1. Mở thư mục `CinemaManagement` như một project Java thông thường.
2. Thêm `lib/sqlite-jdbc.jar` vào classpath / thư viện của project
   (IntelliJ: click phải file jar → *Add as Library*).
3. Chạy class `com.cinema.Main`.

### Thứ tự thao tác gợi ý khi dùng ứng dụng lần đầu

**Cách nhanh — dùng dữ liệu mẫu có sẵn (khuyên dùng để demo/báo cáo):**

```bash
./seed.sh      # Linux/Mac
seed.bat       # Windows
```

Script này tự sinh sẵn **10 phim, 4 phòng chiếu, 25 suất chiếu, 12 khách hàng,
~19 vé đã đặt** vào file `cinema.db`. Sau khi chạy xong, mở ứng dụng (`run.sh`/`run.bat`)
là đã có đầy đủ dữ liệu để demo ngay, không cần nhập tay.

> Lưu ý: nếu muốn làm lại từ đầu (dữ liệu trống), xóa file `cinema.db` trước khi chạy `seed`.

**Cách nhập tay (nếu muốn tự trải nghiệm luồng CRUD):**

1. Tab **Quản lý Phim** → thêm ít nhất 1 phim.
2. Tab **Quản lý Phòng chiếu** → thêm ít nhất 1 phòng (VD: 8 hàng × 10 cột).
3. Tab **Quản lý Suất chiếu** → thêm suất chiếu (chọn phim + phòng + thời gian
   theo định dạng `dd/MM/yyyy HH:mm`, VD: `25/12/2026 19:30`).
4. Tab **Quản lý Khách hàng** → thêm ít nhất 1 khách hàng.
5. Tab **Đặt vé** → chọn suất chiếu, khách hàng, loại vé, bấm vào một ô ghế trên
   sơ đồ rồi bấm **Đặt vé**.
6. Tab **Thống kê Doanh thu** → xem tổng doanh thu và doanh thu theo phim.

#   C i n e m a x - C i n e m a - M a n a g e m e n t  
 