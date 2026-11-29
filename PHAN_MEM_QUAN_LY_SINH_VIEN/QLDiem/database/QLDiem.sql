USE master;
GO
IF DB_ID(N'QLDiem') IS NOT NULL
BEGIN
    ALTER DATABASE QLDiem SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE QLDiem;
END
GO
CREATE DATABASE QLDiem;
GO
USE QLDiem;
GO

CREATE TABLE KHOA (
    MaKhoa  VARCHAR(10)   NOT NULL,
    TenKhoa NVARCHAR(100) NOT NULL,
    CONSTRAINT PK_KHOA PRIMARY KEY (MaKhoa),
    CONSTRAINT UQ_KHOA_TenKhoa UNIQUE (TenKhoa)
);

CREATE TABLE LOP (
    MaLop   VARCHAR(10)  NOT NULL,
    TenLop  NVARCHAR(50) NOT NULL,
    KhoaHoc VARCHAR(10)  NULL,
    MaKhoa  VARCHAR(10)  NOT NULL,
    CONSTRAINT PK_LOP PRIMARY KEY (MaLop),
    CONSTRAINT FK_LOP_KHOA FOREIGN KEY (MaKhoa) REFERENCES KHOA(MaKhoa)
);

CREATE TABLE SINHVIEN (
    MaSV        VARCHAR(10)   NOT NULL,
    HoTen       NVARCHAR(100) NOT NULL,
    NgaySinh    DATE          NULL,
    GioiTinh    NVARCHAR(5)   NULL,
    DiaChi      NVARCHAR(150) NULL,
    SoDienThoai VARCHAR(11)   NULL,
    Email       VARCHAR(100)  NULL,
    MaLop       VARCHAR(10)   NOT NULL,
    CONSTRAINT PK_SINHVIEN PRIMARY KEY (MaSV),
    CONSTRAINT UQ_SINHVIEN_Email UNIQUE (Email),
    CONSTRAINT CK_SINHVIEN_GioiTinh CHECK (GioiTinh IN (N'Nam', N'Nữ')),
    CONSTRAINT CK_SINHVIEN_SDT CHECK (SoDienThoai IS NULL OR SoDienThoai NOT LIKE '%[^0-9]%'),
    CONSTRAINT FK_SINHVIEN_LOP FOREIGN KEY (MaLop) REFERENCES LOP(MaLop)
);

CREATE TABLE MONHOC (
    MaMon    VARCHAR(10)   NOT NULL,
    TenMon   NVARCHAR(100) NOT NULL,
    SoTinChi INT           NOT NULL,
    CONSTRAINT PK_MONHOC PRIMARY KEY (MaMon),
    CONSTRAINT CK_MONHOC_SoTinChi CHECK (SoTinChi BETWEEN 1 AND 10)
);

CREATE TABLE KETQUA (
    MaSV    VARCHAR(10) NOT NULL,
    MaMon   VARCHAR(10) NOT NULL,
    HocKy   VARCHAR(20) NOT NULL,
    DiemCC  FLOAT       NULL,
    DiemGK  FLOAT       NULL,
    DiemThi FLOAT       NULL,
    DiemTB  AS (ROUND(DiemCC * 0.1 + DiemGK * 0.3 + DiemThi * 0.6, 2)) PERSISTED,
    CONSTRAINT PK_KETQUA PRIMARY KEY (MaSV, MaMon, HocKy),
    CONSTRAINT FK_KETQUA_SINHVIEN FOREIGN KEY (MaSV) REFERENCES SINHVIEN(MaSV),
    CONSTRAINT FK_KETQUA_MONHOC FOREIGN KEY (MaMon) REFERENCES MONHOC(MaMon),
    CONSTRAINT CK_KETQUA_DiemCC CHECK (DiemCC BETWEEN 0 AND 10),
    CONSTRAINT CK_KETQUA_DiemGK CHECK (DiemGK BETWEEN 0 AND 10),
    CONSTRAINT CK_KETQUA_DiemThi CHECK (DiemThi BETWEEN 0 AND 10)
);

CREATE TABLE TAIKHOAN (
    TenDangNhap VARCHAR(30)   NOT NULL,
    MatKhau     VARCHAR(64)   NOT NULL,
    HoTen       NVARCHAR(100) NOT NULL,
    VaiTro      NVARCHAR(20)  NOT NULL CONSTRAINT DF_TAIKHOAN_VaiTro DEFAULT N'Quản trị',
    TrangThai   BIT           NOT NULL CONSTRAINT DF_TAIKHOAN_TrangThai DEFAULT 1,
    CONSTRAINT PK_TAIKHOAN PRIMARY KEY (TenDangNhap)
);
GO

CREATE INDEX IX_LOP_MaKhoa ON LOP(MaKhoa);
CREATE INDEX IX_SINHVIEN_MaLop ON SINHVIEN(MaLop);
CREATE INDEX IX_SINHVIEN_HoTen ON SINHVIEN(HoTen);
CREATE INDEX IX_KETQUA_MaMon ON KETQUA(MaMon);
CREATE INDEX IX_KETQUA_HocKy ON KETQUA(HocKy);
GO


INSERT INTO KHOA (MaKhoa, TenKhoa) VALUES
('CNTT', N'Công nghệ thông tin'),
('KT', N'Kinh tế'),
('NN', N'Ngoại ngữ');

INSERT INTO LOP (MaLop, TenLop, KhoaHoc, MaKhoa) VALUES
('L01', N'CNTT1', 'K17', 'CNTT'),
('L02', N'CNTT2', 'K17', 'CNTT'),
('L03', N'KT1', 'K17', 'KT'),
('L04', N'KT2', 'K17', 'KT'),
('L05', N'NN1', 'K17', 'NN');

INSERT INTO SINHVIEN (MaSV, HoTen, NgaySinh, GioiTinh, DiaChi, SoDienThoai, Email, MaLop) VALUES
('SV01', N'Nguyễn Văn An', '2005-03-12', N'Nam', N'Hà Nội', '0901111111', 'an@gmail.com', 'L01'),
('SV02', N'Trần Thị Bình', '2005-07-25', N'Nữ', N'Nam Định', '0902222222', 'binh@gmail.com', 'L01'),
('SV03', N'Lê Minh Cường', '2005-11-02', N'Nam', N'Thanh Hóa', '0903333333', 'cuong@gmail.com', 'L02'),
('SV04', N'Phạm Thu Dung', '2005-01-18', N'Nữ', N'Hải Phòng', '0904444444', 'dung@gmail.com', 'L03'),
('SV05', N'Hoàng Quốc Huy', '2004-12-05', N'Nam', N'Nghệ An', '0905555555', 'huy@gmail.com', 'L03'),
('SV06', N'Vũ Thị Lan', '2005-05-09', N'Nữ', N'Bắc Ninh', '0906666666', 'lan@gmail.com', 'L01'),
('SV07', N'Đặng Văn Long', '2005-09-21', N'Nam', N'Hưng Yên', '0907777777', 'long@gmail.com', 'L02'),
('SV08', N'Bùi Thị Mai', '2005-02-14', N'Nữ', N'Thái Bình', '0908888888', 'mai@gmail.com', 'L02'),
('SV09', N'Ngô Đức Nam', '2004-10-30', N'Nam', N'Hà Nam', '0909999999', 'nam@gmail.com', 'L03'),
('SV10', N'Đỗ Thị Oanh', '2005-06-17', N'Nữ', N'Ninh Bình', '0911000010', 'oanh@gmail.com', 'L04'),
('SV11', N'Phan Văn Phúc', '2005-08-03', N'Nam', N'Quảng Ninh', '0911000011', 'phuc@gmail.com', 'L04'),
('SV12', N'Trịnh Thị Quỳnh', '2005-04-27', N'Nữ', N'Hà Tĩnh', '0911000012', 'quynh@gmail.com', 'L04'),
('SV13', N'Lương Văn Sơn', '2004-11-11', N'Nam', N'Vĩnh Phúc', '0911000013', 'son@gmail.com', 'L05'),
('SV14', N'Hồ Thị Thảo', '2005-12-01', N'Nữ', N'Phú Thọ', '0911000014', 'thao@gmail.com', 'L05'),
('SV15', N'Tạ Quang Vinh', '2005-01-29', N'Nam', N'Bắc Giang', '0911000015', 'vinh@gmail.com', 'L05'),
('SV16', N'Dương Thị Yến', '2005-03-08', N'Nữ', N'Hải Dương', '0911000016', 'yen@gmail.com', 'L01');

INSERT INTO MONHOC (MaMon, TenMon, SoTinChi) VALUES
('M01', N'Lập trình Java', 3),
('M02', N'Cơ sở dữ liệu', 3),
('M03', N'Toán rời rạc', 2),
('M04', N'Kinh tế vi mô', 3),
('M05', N'Cấu trúc dữ liệu và giải thuật', 3),
('M06', N'Mạng máy tính', 3),
('M07', N'Tiếng Anh chuyên ngành', 2),
('M08', N'Nguyên lý kế toán', 3);

INSERT INTO KETQUA (MaSV, MaMon, HocKy, DiemCC, DiemGK, DiemThi) VALUES
('SV01', 'M01', '2025-2026_HK2', 7, 5, 9.5),
('SV01', 'M02', '2025-2026_HK2', 6, 5.5, 7),
('SV01', 'M03', '2025-2026_HK2', 6, 8.5, 5),
('SV02', 'M02', '2025-2026_HK2', 7.5, 7, 8.5),
('SV02', 'M03', '2025-2026_HK2', 6.5, 10, 3.5),
('SV02', 'M05', '2025-2026_HK2', 6, 9, 9),
('SV03', 'M01', '2025-2026_HK2', 9.5, 7, 8),
('SV03', 'M02', '2025-2026_HK2', 10, 8.5, 8),
('SV03', 'M03', '2025-2026_HK2', 9.5, 4, 4),
('SV04', 'M03', '2025-2026_HK2', 9, 6.5, 5.5),
('SV04', 'M04', '2025-2026_HK2', 10, 3.5, 8.5),
('SV04', 'M08', '2025-2026_HK2', 10, 8.5, 3.5),
('SV05', 'M03', '2025-2026_HK2', 7.5, 7, 5),
('SV05', 'M04', '2025-2026_HK2', 5.5, 6, 10),
('SV05', 'M08', '2025-2026_HK2', 10, 8.5, 4),
('SV06', 'M01', '2025-2026_HK2', 4.5, 9, 7),
('SV06', 'M02', '2025-2026_HK2', 9, 6, 8),
('SV06', 'M05', '2025-2026_HK2', 9, 3.5, 3.5),
('SV07', 'M02', '2025-2026_HK2', 7, 5.5, 9.5),
('SV07', 'M03', '2025-2026_HK2', 7.5, 10, 4),
('SV07', 'M05', '2025-2026_HK2', 5.5, 4, 9),
('SV08', 'M01', '2025-2026_HK2', 7.5, 9, 8),
('SV08', 'M05', '2025-2026_HK2', 10, 6, 6),
('SV08', 'M06', '2025-2026_HK2', 4.5, 4, 9.5),
('SV09', 'M03', '2025-2026_HK2', 9, 8.5, 9.5),
('SV09', 'M04', '2025-2026_HK2', 9, 7.5, 5.5),
('SV09', 'M08', '2025-2026_HK2', 10, 4, 6),
('SV10', 'M03', '2025-2026_HK2', 10, 6.5, 8.5),
('SV10', 'M04', '2025-2026_HK2', 5.5, 8.5, 4),
('SV10', 'M07', '2025-2026_HK2', 5.5, 10, 9),
('SV11', 'M03', '2025-2026_HK2', 8, 6, 7),
('SV11', 'M04', '2025-2026_HK2', 9, 8.5, 4),
('SV11', 'M08', '2025-2026_HK2', 8.5, 7, 8.5),
('SV12', 'M03', '2025-2026_HK2', 8, 6, 7.5),
('SV12', 'M04', '2025-2026_HK2', 8.5, 9, 4),
('SV12', 'M08', '2025-2026_HK2', 10, 6, 5),
('SV01', 'M01', '2026-2027_HK1', 9, 8, 8.5),
('SV01', 'M02', '2026-2027_HK1', 10, 7, 8),
('SV01', 'M03', '2026-2027_HK1', 8, 7.5, 7),
('SV01', 'M05', '2026-2027_HK1', 9.5, 8, 4),
('SV01', 'M06', '2026-2027_HK1', 7, 9.5, 9.5),
('SV02', 'M01', '2026-2027_HK1', 8, 6.5, 7),
('SV02', 'M02', '2026-2027_HK1', 9, 8, 7.5),
('SV02', 'M03', '2026-2027_HK1', 4.5, 8, 3.5),
('SV02', 'M06', '2026-2027_HK1', 7.5, 7.5, 7.5),
('SV03', 'M01', '2026-2027_HK1', 7, 6, 5.5),
('SV03', 'M02', '2026-2027_HK1', 6, 8, 9.5),
('SV03', 'M03', '2026-2027_HK1', 9, 7.5, 6),
('SV03', 'M05', '2026-2027_HK1', 8, 8.5, 8),
('SV04', 'M03', '2026-2027_HK1', 6.5, 5, 3.5),
('SV04', 'M04', '2026-2027_HK1', 10, 9, 9),
('SV04', 'M07', '2026-2027_HK1', 9.5, 10, 5.5),
('SV04', 'M08', '2026-2027_HK1', 10, 6.5, 4),
('SV05', 'M03', '2026-2027_HK1', 4, 8.5, 4),
('SV05', 'M04', '2026-2027_HK1', 8, 7, 6.5),
('SV05', 'M07', '2026-2027_HK1', 4.5, 10, 9),
('SV05', 'M08', '2026-2027_HK1', 10, 7, 9),
('SV06', 'M01', '2026-2027_HK1', 9, 9, 4),
('SV06', 'M02', '2026-2027_HK1', 9, 4, 8),
('SV06', 'M03', '2026-2027_HK1', 7.5, 3.5, 8.5),
('SV06', 'M05', '2026-2027_HK1', 9.5, 10, 5),
('SV07', 'M01', '2026-2027_HK1', 6, 5, 8.5),
('SV07', 'M02', '2026-2027_HK1', 7, 3.5, 8),
('SV07', 'M03', '2026-2027_HK1', 6.5, 8.5, 5),
('SV07', 'M06', '2026-2027_HK1', 9, 7.5, 5.5),
('SV08', 'M01', '2026-2027_HK1', 4, 6, 9),
('SV08', 'M02', '2026-2027_HK1', 7, 8.5, 9.5),
('SV08', 'M05', '2026-2027_HK1', 4.5, 8.5, 3.5),
('SV08', 'M06', '2026-2027_HK1', 10, 9.5, 9.5),
('SV09', 'M03', '2026-2027_HK1', 8.5, 5.5, 5),
('SV09', 'M04', '2026-2027_HK1', 8, 10, 7.5),
('SV09', 'M07', '2026-2027_HK1', 4.5, 5, 5),
('SV09', 'M08', '2026-2027_HK1', 8.5, 5, 5.5),
('SV10', 'M03', '2026-2027_HK1', 10, 3.5, 5.5),
('SV10', 'M04', '2026-2027_HK1', 9, 9.5, 6.5),
('SV10', 'M07', '2026-2027_HK1', 8.5, 9.5, 7.5),
('SV10', 'M08', '2026-2027_HK1', 9.5, 8, 5),
('SV11', 'M03', '2026-2027_HK1', 6.5, 10, 6),
('SV11', 'M04', '2026-2027_HK1', 9.5, 8, 5.5),
('SV11', 'M07', '2026-2027_HK1', 8.5, 7, 8),
('SV11', 'M08', '2026-2027_HK1', 4.5, 9, 6),
('SV12', 'M03', '2026-2027_HK1', 4.5, 9, 4),
('SV12', 'M04', '2026-2027_HK1', 9, 5.5, 9),
('SV12', 'M07', '2026-2027_HK1', 7.5, 5.5, 6.5),
('SV12', 'M08', '2026-2027_HK1', 7, 5, 5.5),
('SV13', 'M01', '2026-2027_HK1', 9.5, 4, 9.5),
('SV13', 'M03', '2026-2027_HK1', 10, 9, 6),
('SV13', 'M07', '2026-2027_HK1', 7.5, 9.5, 7),
('SV13', 'M08', '2026-2027_HK1', 4, 6.5, 9.5),
('SV14', 'M01', '2026-2027_HK1', 8.5, 6, 5.5),
('SV14', 'M03', '2026-2027_HK1', 8, 3.5, 4),
('SV14', 'M07', '2026-2027_HK1', 6.5, 10, 10),
('SV14', 'M08', '2026-2027_HK1', 10, 5, 4),
('SV15', 'M01', '2026-2027_HK1', 7.5, 7, 5.5),
('SV15', 'M03', '2026-2027_HK1', 7.5, 7.5, 6),
('SV15', 'M07', '2026-2027_HK1', 5.5, 8, 4),
('SV15', 'M08', '2026-2027_HK1', 7.5, 9.5, 5.5),
('SV16', 'M01', '2026-2027_HK1', 10, 9, 9.5),
('SV16', 'M02', '2026-2027_HK1', 6, 6.5, 5),
('SV16', 'M05', '2026-2027_HK1', 8, 7.5, 4),
('SV16', 'M06', '2026-2027_HK1', 7.5, 5.5, 5.5);
INSERT INTO TAIKHOAN (TenDangNhap, MatKhau, HoTen, VaiTro) VALUES
('admin', '8D969EEF6ECAD3C29A3A629280E686CF0C3F5D5A86AFF3CA12020C923ADC6C92', N'Quản trị viên', N'Quản trị');
GO


CREATE FUNCTION dbo.fn_DiemChu (@Diem FLOAT)
RETURNS VARCHAR(2)
AS
BEGIN
    RETURN CASE
        WHEN @Diem IS NULL THEN NULL
        WHEN @Diem >= 8.5 THEN 'A'
        WHEN @Diem >= 7.0 THEN 'B'
        WHEN @Diem >= 5.5 THEN 'C'
        WHEN @Diem >= 4.0 THEN 'D'
        ELSE 'F'
    END;
END
GO

CREATE FUNCTION dbo.fn_XepLoai (@Diem FLOAT)
RETURNS NVARCHAR(20)
AS
BEGIN
    RETURN CASE
        WHEN @Diem IS NULL THEN NULL
        WHEN @Diem >= 9.0 THEN N'Xuất sắc'
        WHEN @Diem >= 8.0 THEN N'Giỏi'
        WHEN @Diem >= 7.0 THEN N'Khá'
        WHEN @Diem >= 5.0 THEN N'Trung bình'
        ELSE N'Yếu'
    END;
END
GO

CREATE VIEW dbo.vw_SinhVienChiTiet
AS
SELECT sv.MaSV, sv.HoTen, sv.NgaySinh, sv.GioiTinh, sv.DiaChi, sv.SoDienThoai, sv.Email,
       sv.MaLop, l.TenLop, l.KhoaHoc, k.MaKhoa, k.TenKhoa
FROM SINHVIEN sv
JOIN LOP l ON sv.MaLop = l.MaLop
JOIN KHOA k ON l.MaKhoa = k.MaKhoa;
GO

CREATE VIEW dbo.vw_BangDiem
AS
SELECT sv.MaSV, sv.HoTen, sv.MaLop, mh.MaMon, mh.TenMon, mh.SoTinChi, kq.HocKy,
       kq.DiemCC, kq.DiemGK, kq.DiemThi, kq.DiemTB, dbo.fn_DiemChu(kq.DiemTB) AS DiemChu
FROM KETQUA kq
JOIN SINHVIEN sv ON kq.MaSV = sv.MaSV
JOIN MONHOC mh ON kq.MaMon = mh.MaMon;
GO

CREATE VIEW dbo.vw_DiemTBHocKy
AS
SELECT t.MaSV, t.HoTen, t.MaLop, t.HocKy, t.TongTinChi, t.DiemTBHK,
       dbo.fn_XepLoai(t.DiemTBHK) AS XepLoai
FROM (
    SELECT sv.MaSV, sv.HoTen, sv.MaLop, kq.HocKy,
           SUM(mh.SoTinChi) AS TongTinChi,
           ROUND(SUM(kq.DiemTB * mh.SoTinChi) / SUM(mh.SoTinChi), 2) AS DiemTBHK
    FROM KETQUA kq
    JOIN SINHVIEN sv ON kq.MaSV = sv.MaSV
    JOIN MONHOC mh ON kq.MaMon = mh.MaMon
    GROUP BY sv.MaSV, sv.HoTen, sv.MaLop, kq.HocKy
) t;
GO

CREATE VIEW dbo.vw_DiemTichLuy
AS
SELECT t.MaSV, t.HoTen, t.MaLop, t.TongTinChi, t.DiemTichLuy,
       dbo.fn_XepLoai(t.DiemTichLuy) AS XepLoai
FROM (
    SELECT sv.MaSV, sv.HoTen, sv.MaLop,
           SUM(mh.SoTinChi) AS TongTinChi,
           ROUND(SUM(kq.DiemTB * mh.SoTinChi) / SUM(mh.SoTinChi), 2) AS DiemTichLuy
    FROM KETQUA kq
    JOIN SINHVIEN sv ON kq.MaSV = sv.MaSV
    JOIN MONHOC mh ON kq.MaMon = mh.MaMon
    GROUP BY sv.MaSV, sv.HoTen, sv.MaLop
) t;
GO

CREATE PROCEDURE dbo.sp_TimSinhVien
    @TuKhoa NVARCHAR(100) = N'',
    @MaLop  VARCHAR(10)   = NULL
AS
BEGIN
    SET NOCOUNT ON;
    SELECT *
    FROM dbo.vw_SinhVienChiTiet
    WHERE (MaSV LIKE N'%' + @TuKhoa + N'%' OR HoTen LIKE N'%' + @TuKhoa + N'%')
      AND (@MaLop IS NULL OR MaLop = @MaLop)
    ORDER BY MaSV;
END
GO

CREATE PROCEDURE dbo.sp_BangDiemSinhVien
    @MaSV  VARCHAR(10),
    @HocKy VARCHAR(20) = NULL
AS
BEGIN
    SET NOCOUNT ON;
    SELECT MaMon, TenMon, SoTinChi, HocKy, DiemCC, DiemGK, DiemThi, DiemTB, DiemChu
    FROM dbo.vw_BangDiem
    WHERE MaSV = @MaSV AND (@HocKy IS NULL OR HocKy = @HocKy)
    ORDER BY HocKy, MaMon;
END
GO

CREATE PROCEDURE dbo.sp_ThongKeHocKy
    @HocKy VARCHAR(20) = NULL
AS
BEGIN
    SET NOCOUNT ON;
    SELECT MaSV, HoTen, HocKy, TongTinChi, DiemTBHK, XepLoai,
           RANK() OVER (PARTITION BY HocKy ORDER BY DiemTBHK DESC) AS XepHang
    FROM dbo.vw_DiemTBHocKy
    WHERE @HocKy IS NULL OR HocKy = @HocKy
    ORDER BY HocKy, XepHang;
END
GO

CREATE PROCEDURE dbo.sp_ThongKeXepLoai
    @HocKy VARCHAR(20) = NULL
AS
BEGIN
    SET NOCOUNT ON;
    SELECT XepLoai, COUNT(*) AS SoLuong
    FROM dbo.vw_DiemTBHocKy
    WHERE @HocKy IS NULL OR HocKy = @HocKy
    GROUP BY XepLoai
    ORDER BY MIN(DiemTBHK) DESC;
END
GO

CREATE PROCEDURE dbo.sp_NhapDiem
    @MaSV    VARCHAR(10),
    @MaMon   VARCHAR(10),
    @HocKy   VARCHAR(20),
    @DiemCC  FLOAT,
    @DiemGK  FLOAT,
    @DiemThi FLOAT
AS
BEGIN
    SET NOCOUNT ON;
    IF NOT EXISTS (SELECT 1 FROM SINHVIEN WHERE MaSV = @MaSV)
        THROW 50001, N'Sinh viên không tồn tại.', 1;
    IF NOT EXISTS (SELECT 1 FROM MONHOC WHERE MaMon = @MaMon)
        THROW 50002, N'Môn học không tồn tại.', 1;

    IF EXISTS (SELECT 1 FROM KETQUA WHERE MaSV = @MaSV AND MaMon = @MaMon AND HocKy = @HocKy)
        UPDATE KETQUA
        SET DiemCC = @DiemCC, DiemGK = @DiemGK, DiemThi = @DiemThi
        WHERE MaSV = @MaSV AND MaMon = @MaMon AND HocKy = @HocKy;
    ELSE
        INSERT INTO KETQUA (MaSV, MaMon, HocKy, DiemCC, DiemGK, DiemThi)
        VALUES (@MaSV, @MaMon, @HocKy, @DiemCC, @DiemGK, @DiemThi);
END
GO

CREATE PROCEDURE dbo.sp_XoaSinhVien
    @MaSV VARCHAR(10)
AS
BEGIN
    SET NOCOUNT ON;
    BEGIN TRY
        BEGIN TRANSACTION;
        DELETE FROM KETQUA WHERE MaSV = @MaSV;
        DELETE FROM SINHVIEN WHERE MaSV = @MaSV;
        COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
        THROW;
    END CATCH
END
GO

SELECT * FROM KHOA;
SELECT * FROM LOP;
SELECT * FROM SINHVIEN;
SELECT * FROM MONHOC;
SELECT * FROM KETQUA;
SELECT TenDangNhap, HoTen, VaiTro, TrangThai FROM TAIKHOAN;
GO

SELECT * FROM vw_BangDiem ORDER BY HocKy, MaSV, MaMon;

SELECT * FROM vw_DiemTBHocKy ORDER BY HocKy, DiemTBHK DESC;

EXEC sp_ThongKeHocKy @HocKy = '2026-2027_HK1';

EXEC sp_ThongKeXepLoai @HocKy = '2026-2027_HK1';

EXEC sp_BangDiemSinhVien @MaSV = 'SV01';

EXEC sp_TimSinhVien @TuKhoa = N'Nguyễn', @MaLop = NULL;

SELECT l.MaLop, l.TenLop, COUNT(sv.MaSV) AS SoSinhVien
FROM LOP l LEFT JOIN SINHVIEN sv ON sv.MaLop = l.MaLop
GROUP BY l.MaLop, l.TenLop
ORDER BY l.MaLop;

SELECT mh.MaMon, mh.TenMon, COUNT(*) AS SoLuotHoc, ROUND(AVG(kq.DiemTB), 2) AS DiemTBMon
FROM KETQUA kq JOIN MONHOC mh ON kq.MaMon = mh.MaMon
GROUP BY mh.MaMon, mh.TenMon
ORDER BY DiemTBMon DESC;

SELECT sv.MaSV, sv.HoTen
FROM SINHVIEN sv
WHERE NOT EXISTS (SELECT 1 FROM KETQUA kq WHERE kq.MaSV = sv.MaSV);

SELECT MaSV, HoTen, TenMon, HocKy, DiemTB
FROM vw_BangDiem
WHERE DiemTB < 4
ORDER BY HocKy, MaSV;

SELECT TOP 3 * FROM vw_DiemTichLuy ORDER BY DiemTichLuy DESC;
GO
