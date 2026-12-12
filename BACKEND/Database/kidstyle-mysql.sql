-- KidStyle fresh MySQL/MariaDB schema. Generated from the SQL Server baseline and feature DDL.
-- MariaDB 10.4+ / MySQL 8.0+. Import only into a NEW local database.
-- No DROP, TRUNCATE, existing account hashes, old orders or adult product data.
-- CREATE DATABASE intentionally fails if kidstyle already exists. Use mysql client without --force.
CREATE DATABASE kidstyle CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE kidstyle;
SET NAMES utf8mb4;
SET time_zone = '+00:00';

CREATE TABLE NguoiDung (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    HoTen           VARCHAR(100)       NOT NULL,
    Email           VARCHAR(200)       NOT NULL,
    MatKhauHash     VARCHAR(500)       NOT NULL,
    SoDienThoai     VARCHAR(20)        NULL,
    AnhDaiDien      VARCHAR(500)       NULL,
    VaiTro          VARCHAR(20)        NOT NULL DEFAULT 'user',
    RefreshToken    VARCHAR(500)       NULL,
    HanRefreshToken DATETIME(6)           NULL,
    TrangThai       TINYINT(1)                 NOT NULL DEFAULT 1,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    NgayCapNhat     DATETIME(6)           NULL,
    CONSTRAINT UQ_NguoiDung_Email UNIQUE (Email)
 ) ENGINE=InnoDB;

CREATE TABLE DanhMuc (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    TenDanhMuc      VARCHAR(100)       NOT NULL,
    Slug            VARCHAR(150)       NULL,
    MoTa            VARCHAR(500)       NULL,
    HinhAnh         VARCHAR(500)       NULL,
    DanhMucChaId    INT                 NULL,
    ThuTu           INT                 NOT NULL DEFAULT 0,
    TrangThai       TINYINT(1)                 NOT NULL DEFAULT 1,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_DanhMuc_Cha FOREIGN KEY (DanhMucChaId) REFERENCES DanhMuc(Id)
 ) ENGINE=InnoDB;

CREATE TABLE SanPham (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    TenSanPham      VARCHAR(200)       NOT NULL,
    DanhMucId       INT                 NULL,
    DanhMuc         VARCHAR(100)       NOT NULL,
    DanhMucPhu      VARCHAR(100)       NULL,
    PhongCach       VARCHAR(100)       NULL,
    NhomTuoi        VARCHAR(50)        NULL,
    GioiTinh        VARCHAR(20)        NOT NULL,
    Gia             DECIMAL(18,0)       NOT NULL,
    GiaCu           DECIMAL(18,0)       NULL,
    TonKho          INT                 NOT NULL DEFAULT 0,
    TrangThai       VARCHAR(20)        NOT NULL DEFAULT 'active',
    HinhAnh         VARCHAR(500)       NOT NULL,
    DanhSachAnh     LONGTEXT       NULL,
    MoTaNgan        VARCHAR(500)       NULL,
    MoTaChiTiet     LONGTEXT       NOT NULL,
    MaSanPham       VARCHAR(50)        NOT NULL,
    Slug            VARCHAR(200)       NULL,
    Menu            VARCHAR(100)       NULL,
    BoSuuTapId      INT                 NULL,
    MetaTitle       VARCHAR(200)       NULL,
    MetaDescription VARCHAR(500)       NULL,
    LaSanPhamMoi    TINYINT(1)                 NOT NULL DEFAULT 0,
    DangGiamGia     TINYINT(1)                 NOT NULL DEFAULT 0,
    BanChayNhat     TINYINT(1)                 NOT NULL DEFAULT 0,
    DiemDanhGia     DOUBLE               NOT NULL DEFAULT 0,
    SoLuongDaBan    INT                 NOT NULL DEFAULT 0,
    DanhSachMau     LONGTEXT       NULL,
    DanhSachSize    LONGTEXT       NULL,
    BienThe         LONGTEXT       NULL,
    ThongSoKyThuat  LONGTEXT       NULL,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    NgayCapNhat     DATETIME(6)           NULL,
    CONSTRAINT UQ_SanPham_MaSP UNIQUE (MaSanPham),
    CONSTRAINT FK_SanPham_DanhMuc FOREIGN KEY (DanhMucId) REFERENCES DanhMuc(Id)
 ) ENGINE=InnoDB;

CREATE TABLE ThuocTinhSanPham (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    TenThuocTinh    VARCHAR(100)       NOT NULL,
    GiaTri          VARCHAR(200)       NOT NULL,
    NhomThuocTinh   VARCHAR(100)       NULL,
    ThuTu           INT                 NOT NULL DEFAULT 0,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
 ) ENGINE=InnoDB;

CREATE TABLE BoSuuTap (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    TenBoSuuTap     VARCHAR(200)       NOT NULL,
    Slug            VARCHAR(200)       NULL,
    MoTa            VARCHAR(1000)      NULL,
    HinhAnh         VARCHAR(500)       NULL,
    TrangThai       TINYINT(1)                 NOT NULL DEFAULT 1,
    ThuTu           INT                 NOT NULL DEFAULT 0,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
 ) ENGINE=InnoDB;

CREATE TABLE GioHang (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    NguoiDungId     INT                 NOT NULL,
    SanPhamId       INT                 NOT NULL,
    KichCo          VARCHAR(20)        NOT NULL,
    MauSac          VARCHAR(50)        NOT NULL,
    SoLuong         INT                 NOT NULL DEFAULT 1,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_GioHang_NguoiDung FOREIGN KEY (NguoiDungId) REFERENCES NguoiDung(Id),
    CONSTRAINT FK_GioHang_SanPham FOREIGN KEY (SanPhamId) REFERENCES SanPham(Id)
 ) ENGINE=InnoDB;

CREATE TABLE DonHang (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    MaDonHang       VARCHAR(30)        NOT NULL,
    NguoiDungId     INT                 NOT NULL,
    TenNguoiNhan    VARCHAR(100)       NOT NULL,
    SoDienThoai     VARCHAR(20)        NOT NULL,
    Email           VARCHAR(200)       NOT NULL,
    DiaChiGiao      VARCHAR(500)       NOT NULL,
    TinhThanh       VARCHAR(100)       NULL,
    QuanHuyen       VARCHAR(100)       NULL,
    PhuongXa        VARCHAR(100)       NULL,
    TamTinh         DECIMAL(18,0)       NOT NULL,
    PhiVanChuyen    DECIMAL(18,0)       NOT NULL DEFAULT 0,
    PhiThanhToan    DECIMAL(18,0)       NOT NULL DEFAULT 0,
    GiamGia         DECIMAL(18,0)       NOT NULL DEFAULT 0,
    TongTien        DECIMAL(18,0)       NOT NULL,
    MaGiamGia       VARCHAR(50)        NULL,
    PhuongThucThanhToan VARCHAR(30)    NOT NULL DEFAULT 'COD',
    TrangThai       VARCHAR(20)        NOT NULL DEFAULT 'pending',
    GhiChu          VARCHAR(500)       NULL,
    GhiChuAdmin     VARCHAR(500)       NULL,
    NgayXacNhan     DATETIME(6)           NULL,
    NgayGiaoHang    DATETIME(6)           NULL,
    NgayHoanThanh   DATETIME(6)           NULL,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    NgayCapNhat     DATETIME(6)           NULL,
    CONSTRAINT UQ_DonHang_MaDH UNIQUE (MaDonHang),
    CONSTRAINT FK_DonHang_NguoiDung FOREIGN KEY (NguoiDungId) REFERENCES NguoiDung(Id)
 ) ENGINE=InnoDB;

CREATE TABLE ChiTietDonHang (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    DonHangId       INT                 NOT NULL,
    SanPhamId       INT                 NOT NULL,
    TenSanPham      VARCHAR(200)       NOT NULL,
    HinhAnhSP       VARCHAR(500)       NOT NULL,
    DonGia          DECIMAL(18,0)       NOT NULL,
    KichCo          VARCHAR(20)        NOT NULL,
    MauSac          VARCHAR(50)        NOT NULL,
    SoLuong         INT                 NOT NULL,
    CONSTRAINT FK_CTDH_DonHang FOREIGN KEY (DonHangId) REFERENCES DonHang(Id) ON DELETE CASCADE,
    CONSTRAINT FK_CTDH_SanPham FOREIGN KEY (SanPhamId) REFERENCES SanPham(Id)
 ) ENGINE=InnoDB;

CREATE TABLE DanhSachYeuThich (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    NguoiDungId     INT                 NOT NULL,
    SanPhamId       INT                 NOT NULL,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_YeuThich_NguoiDung FOREIGN KEY (NguoiDungId) REFERENCES NguoiDung(Id),
    CONSTRAINT FK_YeuThich_SanPham FOREIGN KEY (SanPhamId) REFERENCES SanPham(Id),
    CONSTRAINT UQ_YeuThich UNIQUE (NguoiDungId, SanPhamId)
 ) ENGINE=InnoDB;

CREATE TABLE DanhGia (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    SanPhamId       INT                 NOT NULL,
    NguoiDungId     INT                 NOT NULL,
    TenKhachHang    VARCHAR(100)       NOT NULL,
    DonHangId       INT                 NOT NULL,
    SoSao           INT                 NOT NULL,
    NoiDung         VARCHAR(1000)      NOT NULL,
    TrangThai       VARCHAR(20)        NOT NULL DEFAULT 'pending',
    PhanHoiAdmin    VARCHAR(500)       NULL,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_DanhGia_SanPham FOREIGN KEY (SanPhamId) REFERENCES SanPham(Id),
    CONSTRAINT FK_DanhGia_NguoiDung FOREIGN KEY (NguoiDungId) REFERENCES NguoiDung(Id),
    CONSTRAINT FK_DanhGia_DonHang FOREIGN KEY (DonHangId) REFERENCES DonHang(Id),
    CONSTRAINT CK_DanhGia_SoSao CHECK (SoSao >= 1 AND SoSao <= 5)
 ) ENGINE=InnoDB;

CREATE TABLE DiaChi (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    NguoiDungId     INT                 NOT NULL,
    HoTen           VARCHAR(100)       NOT NULL,
    SoDienThoai     VARCHAR(20)        NOT NULL,
    TinhThanh       VARCHAR(100)       NOT NULL,
    QuanHuyen       VARCHAR(100)       NOT NULL,
    PhuongXa        VARCHAR(100)       NOT NULL,
    DiaChiCuThe     VARCHAR(300)       NOT NULL,
    LaMacDinh       TINYINT(1)                 NOT NULL DEFAULT 0,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_DiaChi_NguoiDung FOREIGN KEY (NguoiDungId) REFERENCES NguoiDung(Id)
 ) ENGINE=InnoDB;

CREATE TABLE MaGiamGia (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    MaCoupon        VARCHAR(50)        NOT NULL,
    LoaiGiamGia     VARCHAR(20)        NOT NULL DEFAULT 'percent',
    GiaTri          DECIMAL(18,0)       NOT NULL,
    DonToiThieu     DECIMAL(18,0)       NULL,
    GiamToiDa       DECIMAL(18,0)       NULL,
    SoLuotDung      INT                 NOT NULL DEFAULT 0,
    DaSuDung        INT                 NOT NULL DEFAULT 0,
    NgayBatDau      DATETIME(6)           NOT NULL,
    NgayKetThuc     DATETIME(6)           NOT NULL,
    TrangThai       TINYINT(1)                 NOT NULL DEFAULT 1,
    MoTa            VARCHAR(300)       NULL,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT UQ_MaGiamGia_Ma UNIQUE (MaCoupon)
 ) ENGINE=InnoDB;

CREATE TABLE KhuyenMai (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    TenKhuyenMai    VARCHAR(200)       NOT NULL,
    LoaiGiamGia     VARCHAR(20)        NOT NULL DEFAULT 'percent',
    GiaTri          DECIMAL(18,0)       NOT NULL,
    ApDungCho       VARCHAR(50)        NOT NULL DEFAULT 'all',
    DanhMucApDung   VARCHAR(200)       NULL,
    SanPhamApDung   LONGTEXT       NULL,
    NgayBatDau      DATETIME(6)           NOT NULL,
    NgayKetThuc     DATETIME(6)           NOT NULL,
    TrangThai       TINYINT(1)                 NOT NULL DEFAULT 1,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
 ) ENGINE=InnoDB;

CREATE TABLE FlashSale (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    TenFlashSale    VARCHAR(200)       NOT NULL,
    NgayBatDau      DATETIME(6)           NOT NULL,
    NgayKetThuc     DATETIME(6)           NOT NULL,
    TrangThai       TINYINT(1)                 NOT NULL DEFAULT 1,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
 ) ENGINE=InnoDB;

CREATE TABLE ChiTietFlashSale (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    FlashSaleId     INT                 NOT NULL,
    SanPhamId       INT                 NOT NULL,
    GiaFlashSale    DECIMAL(18,0)       NOT NULL,
    SoLuongGioiHan  INT                 NOT NULL DEFAULT 0,
    DaBan           INT                 NOT NULL DEFAULT 0,
    CONSTRAINT FK_CTFS_FlashSale FOREIGN KEY (FlashSaleId) REFERENCES FlashSale(Id) ON DELETE CASCADE,
    CONSTRAINT FK_CTFS_SanPham FOREIGN KEY (SanPhamId) REFERENCES SanPham(Id)
 ) ENGINE=InnoDB;

CREATE TABLE Banner (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    TieuDe          VARCHAR(200)       NOT NULL,
    TieuDePhu       VARCHAR(200)       NULL,
    MoTa            VARCHAR(500)       NULL,
    HinhAnh         VARCHAR(500)       NOT NULL,
    LienKet         VARCHAR(500)       NULL,
    LoaiBanner      VARCHAR(30)        NOT NULL DEFAULT 'slider',
    ViTri           VARCHAR(50)        NOT NULL DEFAULT 'homepage',
    ThuTu           INT                 NOT NULL DEFAULT 0,
    TrangThai       VARCHAR(20)        NOT NULL DEFAULT 'active',
    NgayBatDau      DATETIME(6)           NULL,
    NgayKetThuc     DATETIME(6)           NULL,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
 ) ENGINE=InnoDB;

CREATE TABLE Lookbook (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    TieuDe          VARCHAR(200)       NOT NULL,
    TieuDePhu       VARCHAR(200)       NULL,
    MoTa            VARCHAR(1000)      NULL,
    HinhAnh         VARCHAR(500)       NOT NULL,
    LienKet         VARCHAR(500)       NULL,
    TrangThai       VARCHAR(20)        NOT NULL DEFAULT 'active',
    ThuTu           INT                 NOT NULL DEFAULT 0,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
 ) ENGINE=InnoDB;

CREATE TABLE TonKho_LichSu (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    SanPhamId       INT                 NOT NULL,
    LoaiThayDoi     VARCHAR(20)        NOT NULL,
    SoLuong         INT                 NOT NULL,
    TonKhoTruoc     INT                 NOT NULL,
    TonKhoSau       INT                 NOT NULL,
    GhiChu          VARCHAR(300)       NULL,
    NguoiThucHien   VARCHAR(100)       NULL,
    DonHangId       INT                 NULL,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_TonKho_SanPham FOREIGN KEY (SanPhamId) REFERENCES SanPham(Id),
    CONSTRAINT FK_TonKho_DonHang FOREIGN KEY (DonHangId) REFERENCES DonHang(Id)
 ) ENGINE=InnoDB;

CREATE TABLE CanhBaoTonKho (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    SanPhamId       INT                 NOT NULL,
    NguongCanhBao   INT                 NOT NULL DEFAULT 5,
    TonKhoHienTai   INT                 NOT NULL,
    TrangThai       VARCHAR(20)        NOT NULL DEFAULT 'active',
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    NgayXuLy        DATETIME(6)           NULL,
    CONSTRAINT FK_CanhBao_SanPham FOREIGN KEY (SanPhamId) REFERENCES SanPham(Id)
 ) ENGINE=InnoDB;

CREATE TABLE TrangTinh (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    TieuDe          VARCHAR(200)       NOT NULL,
    Slug            VARCHAR(200)       NOT NULL,
    NoiDung         LONGTEXT       NOT NULL,
    TrangThai       VARCHAR(20)        NOT NULL DEFAULT 'published',
    MetaTitle       VARCHAR(200)       NULL,
    MetaDescription VARCHAR(500)       NULL,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    NgayCapNhat     DATETIME(6)           NULL,
    CONSTRAINT UQ_TrangTinh_Slug UNIQUE (Slug)
 ) ENGINE=InnoDB;

CREATE TABLE MenuDieuHuong (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    TenMenu         VARCHAR(100)       NOT NULL,
    LienKet         VARCHAR(300)       NOT NULL,
    ViTri           VARCHAR(30)        NOT NULL DEFAULT 'header',
    MenuChaId       INT                 NULL,
    ThuTu           INT                 NOT NULL DEFAULT 0,
    TrangThai       TINYINT(1)                 NOT NULL DEFAULT 1,
    BieuTuong       VARCHAR(100)       NULL,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_Menu_Cha FOREIGN KEY (MenuChaId) REFERENCES MenuDieuHuong(Id)
 ) ENGINE=InnoDB;

CREATE TABLE CauHinhCuaHang (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    MaCauHinh       VARCHAR(100)       NOT NULL,
    GiaTri          LONGTEXT       NOT NULL,
    NhomCauHinh     VARCHAR(50)        NOT NULL DEFAULT 'general',
    MoTa            VARCHAR(300)       NULL,
    NgayCapNhat     DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT UQ_CauHinh_Ma UNIQUE (MaCauHinh)
 ) ENGINE=InnoDB;

CREATE TABLE CauHinhTrangChu (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    TenSection      VARCHAR(100)       NOT NULL,
    DanhSachSPId    LONGTEXT       NULL,
    ThuTu           INT                 NOT NULL DEFAULT 0,
    TrangThai       TINYINT(1)                 NOT NULL DEFAULT 1,
    NgayCapNhat     DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
 ) ENGINE=InnoDB;

CREATE TABLE LichSuThanhToan (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    DonHangId       INT                 NOT NULL,
    PhuongThuc      VARCHAR(30)        NOT NULL,
    SoTien          DECIMAL(18,0)       NOT NULL,
    TrangThai       VARCHAR(20)        NOT NULL DEFAULT 'pending',
    MaGiaoDich      VARCHAR(100)       NULL,
    GhiChu          VARCHAR(300)       NULL,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_ThanhToan_DonHang FOREIGN KEY (DonHangId) REFERENCES DonHang(Id)
 ) ENGINE=InnoDB;

CREATE TABLE ThongBao (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    NguoiDungId     INT                 NOT NULL,
    TieuDe          VARCHAR(200)       NOT NULL,
    NoiDung         VARCHAR(500)       NOT NULL,
    LoaiThongBao    VARCHAR(30)        NOT NULL DEFAULT 'order',
    DaDoc           TINYINT(1)                 NOT NULL DEFAULT 0,
    LienKet         VARCHAR(300)       NULL,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_ThongBao_NguoiDung FOREIGN KEY (NguoiDungId) REFERENCES NguoiDung(Id)
 ) ENGINE=InnoDB;

CREATE TABLE NhatKyHoatDong (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    NguoiDungId     INT                 NOT NULL,
    HanhDong        VARCHAR(50)        NOT NULL,
    DoiTuong        VARCHAR(50)        NOT NULL,
    DoiTuongId      INT                 NULL,
    ChiTiet         VARCHAR(500)       NULL,
    DiaChiIP        VARCHAR(50)        NULL,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_NhatKy_NguoiDung FOREIGN KEY (NguoiDungId) REFERENCES NguoiDung(Id)
 ) ENGINE=InnoDB;

CREATE TABLE NhaCungCap (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        TenNhaCungCap VARCHAR(255) NOT NULL DEFAULT '',
        MaNhaCungCap VARCHAR(50) NULL,
        NguoiLienHe VARCHAR(100) NULL,
        SoDienThoai VARCHAR(20) NULL,
        Email VARCHAR(100) NULL,
        DiaChi VARCHAR(500) NULL,
        MaSoThue VARCHAR(50) NULL,
        GhiChu VARCHAR(500) NULL,
        TrangThai TINYINT(1) NOT NULL DEFAULT 1,
        NgayTao DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
        NgayCapNhat DATETIME(6) NULL
     ) ENGINE=InnoDB;

CREATE TABLE PhieuNhap (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        MaPhieu VARCHAR(50) NOT NULL DEFAULT '',
        NhaCungCapId INT NULL,
        TenNhaCungCap VARCHAR(255) NULL,
        NgayNhap DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
        NguoiNhap VARCHAR(100) NULL,
        TongGiaTri DECIMAL(18,0) NOT NULL DEFAULT 0,
        GhiChu VARCHAR(1000) NULL,
        TrangThai VARCHAR(20) NOT NULL DEFAULT 'done',
        NgayTao DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
        NgayCapNhat DATETIME(6) NULL
     ) ENGINE=InnoDB;

CREATE TABLE ChiTietPhieuNhap (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        PhieuNhapId INT NOT NULL,
        SanPhamId INT NOT NULL,
        TenSanPham VARCHAR(255) NOT NULL DEFAULT '',
        KichCo VARCHAR(20) NULL,
        MauSac VARCHAR(50) NULL,
        SoLuong INT NOT NULL DEFAULT 0,
        DonGiaNhap DECIMAL(18,0) NOT NULL DEFAULT 0,
        ThanhTien DECIMAL(18,0) NOT NULL DEFAULT 0,
        GhiChu VARCHAR(500) NULL,
        CONSTRAINT FK_ChiTietPhieuNhap_PhieuNhap FOREIGN KEY (PhieuNhapId)
            REFERENCES PhieuNhap(Id) ON DELETE CASCADE
     ) ENGINE=InnoDB;

CREATE TABLE TonKhoBienThe (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        SanPhamId INT NOT NULL,
        KichCo VARCHAR(20) NOT NULL DEFAULT '',
        MauSac VARCHAR(50) NOT NULL DEFAULT '',
        SoLuong INT NOT NULL DEFAULT 0,
        SoLuongDaBan INT NOT NULL DEFAULT 0,
        GiaVonTrungBinh DECIMAL(18,0) NULL,
        NgayTao DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
        NgayCapNhat DATETIME(6) NULL
     ) ENGINE=InnoDB;

CREATE TABLE CuocHoiThoai (
    Id                  INT AUTO_INCREMENT    PRIMARY KEY,
    NguoiDungId         INT                 NULL,
    MaKhachVangLai      VARCHAR(64)        NULL,
    TenHienThi          VARCHAR(100)       NULL,
    TrangThai           VARCHAR(20)        NOT NULL DEFAULT 'bot',
    NhanVienId          INT                 NULL,
    SanPhamNguCanhId    INT                 NULL,
    TinNhanCuoi         VARCHAR(500)       NULL,
    ThoiGianTinCuoi     DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    SoTinChuaDocKhach   INT                 NOT NULL DEFAULT 0,
    SoTinChuaDocNV      INT                 NOT NULL DEFAULT 0,
    NgayTao             DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    NgayCapNhat         DATETIME(6)           NULL
 ) ENGINE=InnoDB;

CREATE TABLE TinNhan (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    CuocHoiThoaiId  INT                 NOT NULL,
    LoaiNguoiGui    VARCHAR(20)        NOT NULL,
    NguoiGuiId      INT                 NULL,
    NoiDung         LONGTEXT       NOT NULL,
    LoaiDinhKem     VARCHAR(20)        NULL,
    DinhKemId       VARCHAR(50)        NULL,
    DinhKemJson     LONGTEXT       NULL,
    DaDoc           TINYINT(1)                 NOT NULL DEFAULT 0,
    NgayTao         DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_TinNhan_CuocHoiThoai FOREIGN KEY (CuocHoiThoaiId)
        REFERENCES CuocHoiThoai(Id) ON DELETE CASCADE
 ) ENGINE=InnoDB;

CREATE TABLE SanPhamEmbedding (
    Id              INT AUTO_INCREMENT    PRIMARY KEY,
    SanPhamId       INT                 NOT NULL,
    SoChieu         INT                 NOT NULL,
    Vector          LONGTEXT       NOT NULL,
    Model           VARCHAR(200)       NOT NULL,
    NguonHash       VARCHAR(100)       NOT NULL,
    NgayCapNhat     DATETIME(6)           NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_SanPhamEmbedding_SanPham FOREIGN KEY (SanPhamId)
        REFERENCES SanPham(Id) ON DELETE CASCADE
 ) ENGINE=InnoDB;

CREATE TABLE PasswordResetToken (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        UserId INT NOT NULL,
        Email VARCHAR(255) NOT NULL,
        Token VARCHAR(200) NOT NULL,
        ExpiresAt DATETIME(6) NOT NULL,
        UsedAt DATETIME(6) NULL,
        CreatedAt DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
        CONSTRAINT FK_PRT_NguoiDung FOREIGN KEY (UserId) REFERENCES NguoiDung(Id)
     ) ENGINE=InnoDB;

CREATE TABLE OtpCode (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        Identifier VARCHAR(255) NOT NULL,
        Channel VARCHAR(20) NOT NULL,
        Purpose VARCHAR(30) NOT NULL,
        Code VARCHAR(10) NOT NULL,
        ExpiresAt DATETIME(6) NOT NULL,
        VerifiedAt DATETIME(6) NULL,
        AttemptCount INT NOT NULL DEFAULT 0,
        CreatedAt DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
     ) ENGINE=InnoDB;

CREATE TABLE LoginActivity (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        UserId INT NULL,
        Email VARCHAR(255) NOT NULL,
        Provider VARCHAR(20) NOT NULL DEFAULT 'local',
        Ip VARCHAR(50) NULL,
        UserAgent VARCHAR(500) NULL,
        DeviceType VARCHAR(30) NULL,
        Browser VARCHAR(50) NULL,
        Os VARCHAR(50) NULL,
        Country VARCHAR(50) NULL,
        Success TINYINT(1) NOT NULL,
        FailReason VARCHAR(200) NULL,
        CreatedAt DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
     ) ENGINE=InnoDB;

CREATE TABLE EmailVerificationToken (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        UserId INT NOT NULL,
        Email VARCHAR(255) NOT NULL,
        Token VARCHAR(200) NOT NULL,
        ExpiresAt DATETIME(6) NOT NULL,
        VerifiedAt DATETIME(6) NULL,
        CreatedAt DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
     ) ENGINE=InnoDB;

CREATE TABLE HomepageBlock (
        Id          INT AUTO_INCREMENT PRIMARY KEY,
        BlockType   VARCHAR(40)  NOT NULL,
        TieuDe      VARCHAR(200) NULL,
        TieuDePhu   VARCHAR(200) NULL,
        MoTa        VARCHAR(500) NULL,
        HinhAnh     VARCHAR(500) NULL,
        LienKet     VARCHAR(500) NULL,
        Icon        VARCHAR(80)  NULL,
        ThuTu       INT NOT NULL DEFAULT 0,
        TrangThai   TINYINT(1) NOT NULL DEFAULT 1,
        NgayTao     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
        NgayCapNhat DATETIME(6) NULL
     ) ENGINE=InnoDB;

CREATE TABLE LookbookHotspot (
        Id          INT AUTO_INCREMENT PRIMARY KEY,
        LookbookId  INT NOT NULL,
        SanPhamId   INT NOT NULL,
        ToaDoX      DECIMAL(5,2) NOT NULL,
        ToaDoY      DECIMAL(5,2) NOT NULL,
        GhiChu      VARCHAR(255) NULL,
        ThuTu       INT NOT NULL DEFAULT 0,
        NgayTao     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
        CONSTRAINT FK_LookbookHotspot_Lookbook FOREIGN KEY (LookbookId)
            REFERENCES Lookbook(Id) ON DELETE CASCADE,
        CONSTRAINT FK_LookbookHotspot_SanPham FOREIGN KEY (SanPhamId)
            REFERENCES SanPham(Id)
     ) ENGINE=InnoDB;

CREATE TABLE LichSuDiem (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        NguoiDungId INT NOT NULL,
        LoaiGiaoDich VARCHAR(20) NOT NULL,
        SoDiem INT NOT NULL,
        SoDuSauGiaoDich INT NOT NULL,
        DonHangId INT NULL,
        MoTa VARCHAR(500) NULL,
        NgayTao DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
        CONSTRAINT FK_LichSuDiem_NguoiDung FOREIGN KEY (NguoiDungId) REFERENCES NguoiDung(Id)
     ) ENGINE=InnoDB;

CREATE TABLE DangKyNewsletter (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        Email VARCHAR(255) NOT NULL,
        Source VARCHAR(50) NULL,
        VoucherCode VARCHAR(100) NULL,
        Ip VARCHAR(50) NULL,
        UserAgent VARCHAR(500) NULL,
        SubscribedAt DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
        UnsubscribedAt DATETIME(6) NULL
     ) ENGINE=InnoDB;

CREATE TABLE BangSize (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        Loai VARCHAR(50) NOT NULL,
        DanhMuc VARCHAR(100) NULL,
        TenSize VARCHAR(20) NOT NULL,
        Vai INT NULL,
        Nguc INT NULL,
        Eo INT NULL,
        Hong INT NULL,
        DaiAo INT NULL,
        DaiQuan INT NULL,
        ChieuCao VARCHAR(50) NULL,
        CanNang VARCHAR(50) NULL,
        ThuTu INT NOT NULL DEFAULT 0,
        TrangThai TINYINT(1) NOT NULL DEFAULT 1,
        NgayTao DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
     ) ENGINE=InnoDB;

CREATE TABLE CauHoiSanPham (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        SanPhamId INT NOT NULL,
        NguoiHoiId INT NULL,
        TenNguoiHoi VARCHAR(100) NULL,
        CauHoi VARCHAR(1000) NOT NULL,
        TraLoi VARCHAR(2000) NULL,
        NguoiTraLoi VARCHAR(100) NULL,
        TrangThai VARCHAR(20) NOT NULL DEFAULT 'pending',
        LuotHuuIch INT NOT NULL DEFAULT 0,
        NgayHoi DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
        NgayTraLoi DATETIME(6) NULL
     ) ENGINE=InnoDB;

CREATE TABLE PhienXemSanPham (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        SanPhamId INT NOT NULL,
        SessionId VARCHAR(100) NOT NULL,
        Ip VARCHAR(50) NULL,
        LastSeenAt DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
     ) ENGINE=InnoDB;

CREATE TABLE GioiThieu (
        Id            INT AUTO_INCREMENT PRIMARY KEY,
        NguoiMoiId    INT NOT NULL,
        NguoiGioiThieuId INT NOT NULL,
        MaCouponMoi   VARCHAR(50) NULL,
        MaCouponGT    VARCHAR(50) NULL,
        TrangThai     VARCHAR(20) NOT NULL DEFAULT 'pending',
        NgayTao       DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
        NgayThuong    DATETIME(6) NULL,
        CONSTRAINT FK_GioiThieu_NguoiMoi FOREIGN KEY (NguoiMoiId) REFERENCES NguoiDung(Id),
        CONSTRAINT FK_GioiThieu_NguoiGT FOREIGN KEY (NguoiGioiThieuId) REFERENCES NguoiDung(Id)
     ) ENGINE=InnoDB;

CREATE TABLE LichSuTrangThaiVanChuyen (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        DonHangId INT NOT NULL,
        TrangThai VARCHAR(50) NOT NULL,
        MoTa VARCHAR(500) NULL,
        ViTri VARCHAR(200) NULL,
        ThoiGian DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
        CONSTRAINT FK_LSTTVC_DonHang FOREIGN KEY (DonHangId) REFERENCES DonHang(Id)
     ) ENGINE=InnoDB;

CREATE TABLE VaiTro (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        TenVaiTro VARCHAR(100) NOT NULL,
        MaVaiTro VARCHAR(50) NOT NULL,
        MoTa VARCHAR(500) NULL,
        LaMacDinh TINYINT(1) NOT NULL DEFAULT 0,
        TrangThai TINYINT(1) NOT NULL DEFAULT 1,
        NgayTao DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
        NgayCapNhat DATETIME(6) NULL
     ) ENGINE=InnoDB;

CREATE TABLE QuyenHan (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        MaQuyen VARCHAR(100) NOT NULL,
        TenQuyen VARCHAR(255) NOT NULL,
        Nhom VARCHAR(50) NOT NULL,
        MoTa VARCHAR(500) NULL
     ) ENGINE=InnoDB;

CREATE TABLE VaiTro_QuyenHan (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        VaiTroId INT NOT NULL,
        QuyenHanId INT NOT NULL,
        CONSTRAINT FK_VaiTroQuyen_VaiTro FOREIGN KEY (VaiTroId) REFERENCES VaiTro(Id) ON DELETE CASCADE,
        CONSTRAINT FK_VaiTroQuyen_QuyenHan FOREIGN KEY (QuyenHanId) REFERENCES QuyenHan(Id) ON DELETE CASCADE
     ) ENGINE=InnoDB;

CREATE TABLE NhanVien (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        Email VARCHAR(150) NOT NULL,
        MatKhauHash VARCHAR(255) NOT NULL,
        HoTen VARCHAR(150) NOT NULL,
        SoDienThoai VARCHAR(20) NULL,
        AnhDaiDien VARCHAR(500) NULL,
        VaiTroId INT NOT NULL,
        LaSuperAdmin TINYINT(1) NOT NULL DEFAULT 0,
        NgaySinh DATE NULL,
        GioiTinh VARCHAR(20) NULL,
        DiaChi VARCHAR(500) NULL,
        NgayVaoLam DATETIME(6) NULL,
        TrangThai TINYINT(1) NOT NULL DEFAULT 1,
        LanDangNhapCuoi DATETIME(6) NULL,
        SoLanDangNhapSai INT NOT NULL DEFAULT 0,
        BiKhoa TINYINT(1) NOT NULL DEFAULT 0,
        GhiChu VARCHAR(500) NULL,
        NgayTao DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
        NgayCapNhat DATETIME(6) NULL,
        CONSTRAINT FK_NhanVien_VaiTro FOREIGN KEY (VaiTroId) REFERENCES VaiTro(Id)
     ) ENGINE=InnoDB;

CREATE TABLE LichSuDangNhapNV (
        Id INT AUTO_INCREMENT  PRIMARY KEY,
        NhanVienId INT NULL,
        Email VARCHAR(150) NOT NULL,
        DiaChiIP VARCHAR(50) NULL,
        UserAgent VARCHAR(500) NULL,
        ThanhCong TINYINT(1) NOT NULL DEFAULT 0,
        LyDoThatBai VARCHAR(255) NULL,
        ThoiGian DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
     ) ENGINE=InnoDB;

-- Additional columns and constraints
ALTER TABLE SanPham ADD CONSTRAINT FK_SanPham_BoSuuTap FOREIGN KEY (BoSuuTapId) REFERENCES BoSuuTap(Id);
ALTER TABLE NguoiDung ADD EmailDaXacThuc TINYINT(1) NOT NULL DEFAULT 0;
ALTER TABLE NguoiDung ADD SDTDaXacThuc TINYINT(1) NOT NULL DEFAULT 0;
ALTER TABLE NguoiDung ADD NhaCungCap VARCHAR(20) NULL;
ALTER TABLE NguoiDung ADD MaNhaCungCap VARCHAR(255) NULL;
ALTER TABLE NguoiDung ADD TwoFactorEnabled TINYINT(1) NOT NULL DEFAULT 0;
ALTER TABLE NguoiDung ADD TwoFactorSecret VARCHAR(100) NULL;
ALTER TABLE NguoiDung ADD SoLanDangNhapSai INT NOT NULL DEFAULT 0;
ALTER TABLE NguoiDung ADD BiKhoaDenLuc DATETIME(6) NULL;
ALTER TABLE TonKhoBienThe ADD SoLuongDaGiu INT NOT NULL DEFAULT 0;
ALTER TABLE SanPham ADD SoLuongDaGiu INT NOT NULL DEFAULT 0;
ALTER TABLE GioHang ADD GiuDenLuc DATETIME(6) NULL;
ALTER TABLE Lookbook ADD VideoUrl VARCHAR(500) NULL;
ALTER TABLE Lookbook ADD Season VARCHAR(50) NULL;
ALTER TABLE Lookbook ADD Style VARCHAR(80) NULL;
ALTER TABLE NguoiDung ADD DiemThuong INT NOT NULL DEFAULT 0;
ALTER TABLE NguoiDung ADD CapBac VARCHAR(20) NOT NULL DEFAULT 'Member';
ALTER TABLE NguoiDung ADD TongChiTieu DECIMAL(18,0) NOT NULL DEFAULT 0;
ALTER TABLE NguoiDung ADD NgaySinh DATE NULL;
ALTER TABLE Banner ADD NutChinh VARCHAR(100) NULL;
ALTER TABLE Banner ADD NutPhu VARCHAR(100) NULL;
ALTER TABLE Banner ADD LinkPhu VARCHAR(500) NULL;
ALTER TABLE SanPham ADD VideoUrl VARCHAR(500) NULL;
ALTER TABLE NguoiDung ADD MaGioiThieu VARCHAR(20) NULL;
ALTER TABLE DanhGia ADD DanhSachAnh LONGTEXT NULL;
ALTER TABLE DanhGia ADD Video VARCHAR(500) NULL;
ALTER TABLE DanhGia ADD KichCo VARCHAR(20) NULL;
ALTER TABLE DanhGia ADD MauSac VARCHAR(50) NULL;
ALTER TABLE DanhGia ADD NgayPhanHoi DATETIME(6) NULL;
ALTER TABLE DanhGia ADD LuotHuuIch INT NOT NULL DEFAULT 0;
ALTER TABLE DonHang ADD MaVanDon VARCHAR(100) NULL;
ALTER TABLE DonHang ADD LinkTracking VARCHAR(500) NULL;
ALTER TABLE DonHang ADD TrangThaiVanChuyen VARCHAR(50) NULL;
ALTER TABLE DonHang ADD NhaVanChuyen VARCHAR(50) NULL;
ALTER TABLE DonHang ADD MaDichVuVanChuyen VARCHAR(50) NULL;
ALTER TABLE DonHang ADD ThoiGianGiaoDuKien INT NULL;
ALTER TABLE DanhMuc ADD GioiTinh VARCHAR(20) NOT NULL DEFAULT 'all';
ALTER TABLE TonKho_LichSu ADD TenSanPham VARCHAR(255) NOT NULL DEFAULT '';
ALTER TABLE NguoiDung ADD RefreshTokenExpiry DATETIME(6) NULL;
ALTER TABLE DonHang ADD HetHanThanhToan DATETIME(6) NULL;
ALTER TABLE DonHang ADD NgayThanhToan DATETIME(6) NULL;

-- Indexes
CREATE INDEX IX_NguoiDung_Email ON NguoiDung(Email);
CREATE INDEX IX_NguoiDung_VaiTro ON NguoiDung(VaiTro);
CREATE UNIQUE INDEX IX_DanhMuc_Slug ON DanhMuc(Slug);
CREATE INDEX IX_SanPham_TrangThai ON SanPham(TrangThai);
CREATE INDEX IX_SanPham_DanhMuc ON SanPham(DanhMuc);
CREATE INDEX IX_SanPham_GioiTinh ON SanPham(GioiTinh);
CREATE INDEX IX_SanPham_Gia ON SanPham(Gia);
CREATE INDEX IX_SanPham_SoLuongDaBan ON SanPham(SoLuongDaBan DESC);
CREATE UNIQUE INDEX IX_SanPham_Slug ON SanPham(Slug);
CREATE UNIQUE INDEX IX_BoSuuTap_Slug ON BoSuuTap(Slug);
CREATE INDEX IX_GioHang_NguoiDung ON GioHang(NguoiDungId);
CREATE INDEX IX_DonHang_NguoiDung ON DonHang(NguoiDungId);
CREATE INDEX IX_DonHang_TrangThai ON DonHang(TrangThai);
CREATE INDEX IX_DonHang_NgayTao ON DonHang(NgayTao DESC);
CREATE INDEX IX_DonHang_MaDH ON DonHang(MaDonHang);
CREATE INDEX IX_CTDH_DonHang ON ChiTietDonHang(DonHangId);
CREATE INDEX IX_DanhGia_SanPham ON DanhGia(SanPhamId);
CREATE INDEX IX_DanhGia_TrangThai ON DanhGia(TrangThai);
CREATE INDEX IX_DiaChi_NguoiDung ON DiaChi(NguoiDungId);
CREATE INDEX IX_TonKho_SanPham ON TonKho_LichSu(SanPhamId);
CREATE INDEX IX_TonKho_NgayTao ON TonKho_LichSu(NgayTao DESC);
CREATE INDEX IX_ThongBao_NguoiDung ON ThongBao(NguoiDungId, DaDoc);
CREATE INDEX IX_NhatKy_NgayTao ON NhatKyHoatDong(NgayTao DESC);
CREATE INDEX IX_NhatKy_DoiTuong ON NhatKyHoatDong(DoiTuong, DoiTuongId);
CREATE INDEX IX_PhieuNhap_NgayNhap ON PhieuNhap(NgayNhap DESC);
CREATE UNIQUE INDEX IX_PhieuNhap_MaPhieu ON PhieuNhap(MaPhieu);
CREATE INDEX IX_ChiTietPhieuNhap_PhieuNhapId ON ChiTietPhieuNhap(PhieuNhapId);
CREATE INDEX IX_ChiTietPhieuNhap_SanPhamId ON ChiTietPhieuNhap(SanPhamId);
CREATE INDEX IX_TonKhoBienThe_SanPhamId ON TonKhoBienThe(SanPhamId);
CREATE UNIQUE INDEX IX_TonKhoBienThe_Variant ON TonKhoBienThe(SanPhamId, KichCo, MauSac);
CREATE INDEX IX_CuocHoiThoai_TrangThai_ThoiGianTinCuoi ON CuocHoiThoai(TrangThai, ThoiGianTinCuoi);
CREATE INDEX IX_CuocHoiThoai_NguoiDungId ON CuocHoiThoai(NguoiDungId);
CREATE INDEX IX_CuocHoiThoai_MaKhachVangLai ON CuocHoiThoai(MaKhachVangLai);
CREATE INDEX IX_TinNhan_CuocHoiThoaiId ON TinNhan(CuocHoiThoaiId, Id);
CREATE UNIQUE INDEX IX_SanPhamEmbedding_SanPhamId ON SanPhamEmbedding(SanPhamId);
CREATE UNIQUE INDEX IX_PRT_Token ON PasswordResetToken(Token);
CREATE INDEX IX_PRT_UserId ON PasswordResetToken(UserId);
CREATE INDEX IX_OtpCode_Identifier ON OtpCode(Identifier, Purpose);
CREATE INDEX IX_LoginActivity_UserId ON LoginActivity(UserId);
CREATE INDEX IX_LoginActivity_Email ON LoginActivity(Email);
CREATE UNIQUE INDEX IX_EVT_Token ON EmailVerificationToken(Token);
CREATE INDEX IX_HomepageBlock_Type ON HomepageBlock(BlockType, TrangThai, ThuTu);
CREATE INDEX IX_LookbookHotspot_Lookbook ON LookbookHotspot(LookbookId);
CREATE INDEX IX_LichSuDiem_NguoiDungId ON LichSuDiem(NguoiDungId);
CREATE UNIQUE INDEX IX_Newsletter_Email ON DangKyNewsletter(Email);
CREATE INDEX IX_BangSize_Loai ON BangSize(Loai);
CREATE INDEX IX_QA_SanPhamId ON CauHoiSanPham(SanPhamId);
CREATE UNIQUE INDEX IX_PhienXem_SP_Session ON PhienXemSanPham(SanPhamId, SessionId);
CREATE INDEX IX_PhienXem_LastSeen ON PhienXemSanPham(LastSeenAt);
CREATE UNIQUE INDEX UX_NguoiDung_MaGioiThieu
        ON NguoiDung(MaGioiThieu);
CREATE INDEX IX_GioiThieu_NguoiGT ON GioiThieu(NguoiGioiThieuId, TrangThai);
CREATE INDEX IX_LSTTVC_DonHangId ON LichSuTrangThaiVanChuyen(DonHangId);
CREATE UNIQUE INDEX IX_VaiTro_MaVaiTro ON VaiTro(MaVaiTro);
CREATE UNIQUE INDEX IX_QuyenHan_MaQuyen ON QuyenHan(MaQuyen);
CREATE INDEX IX_QuyenHan_Nhom ON QuyenHan(Nhom);
CREATE UNIQUE INDEX IX_VaiTro_QuyenHan ON VaiTro_QuyenHan(VaiTroId, QuyenHanId);
CREATE UNIQUE INDEX IX_NhanVien_Email ON NhanVien(Email);
CREATE INDEX IX_NhanVien_VaiTroId ON NhanVien(VaiTroId);
CREATE INDEX IX_NhanVien_TrangThai ON NhanVien(TrangThai);
CREATE INDEX IX_LichSuDangNhapNV_NhanVienId ON LichSuDangNhapNV(NhanVienId);
CREATE INDEX IX_LichSuDangNhapNV_ThoiGian ON LichSuDangNhapNV(ThoiGian DESC);
CREATE INDEX IX_SanPham_KidCatalog ON SanPham(GioiTinh, TrangThai);

-- Fresh local seed: categories and permissions only
START TRANSACTION;
INSERT INTO DanhMuc (TenDanhMuc, Slug, GioiTinh, ThuTu) VALUES
('Bé trai','be-trai','treem',1),('Bé gái','be-gai','treem',2),('Sơ sinh','so-sinh','treem',3),('Giày dép và phụ kiện','giay-dep-phu-kien','treem',4);
INSERT INTO DanhMuc (TenDanhMuc, Slug, DanhMucChaId, GioiTinh, ThuTu)
SELECT 'Áo bé trai','ao-be-trai',Id,'treem',1 FROM DanhMuc WHERE Slug='be-trai';
INSERT INTO DanhMuc (TenDanhMuc, Slug, DanhMucChaId, GioiTinh, ThuTu)
SELECT 'Quần bé trai','quan-be-trai',Id,'treem',2 FROM DanhMuc WHERE Slug='be-trai';
INSERT INTO DanhMuc (TenDanhMuc, Slug, DanhMucChaId, GioiTinh, ThuTu)
SELECT 'Áo bé gái','ao-be-gai',Id,'treem',1 FROM DanhMuc WHERE Slug='be-gai';
INSERT INTO DanhMuc (TenDanhMuc, Slug, DanhMucChaId, GioiTinh, ThuTu)
SELECT 'Váy đầm','vay-dam',Id,'treem',2 FROM DanhMuc WHERE Slug='be-gai';
INSERT INTO DanhMuc (TenDanhMuc, Slug, DanhMucChaId, GioiTinh, ThuTu)
SELECT 'Đồ sơ sinh','do-so-sinh',Id,'treem',1 FROM DanhMuc WHERE Slug='so-sinh';
INSERT INTO DanhMuc (TenDanhMuc, Slug, DanhMucChaId, GioiTinh, ThuTu)
SELECT 'Giày thể thao','giay-the-thao-tre-em',Id,'treem',1 FROM DanhMuc WHERE Slug='giay-dep-phu-kien';

INSERT INTO QuyenHan (MaQuyen, TenQuyen, Nhom, MoTa) VALUES

    ('dashboard.view', 'Xem dashboard', 'dashboard', 'Truy cập trang tổng quan'),
    ('reports.view', 'Xem báo cáo', 'reports', 'Xem báo cáo doanh thu, top SP'),

    ('products.view', 'Xem sản phẩm', 'products', 'Xem danh sách sản phẩm'),
    ('products.create', 'Tạo sản phẩm', 'products', 'Thêm sản phẩm mới'),
    ('products.update', 'Sửa sản phẩm', 'products', 'Cập nhật thông tin sản phẩm'),
    ('products.delete', 'Xóa sản phẩm', 'products', 'Xóa sản phẩm'),

    ('categories.view', 'Xem danh mục', 'categories', 'Xem danh sách danh mục'),
    ('categories.manage', 'Quản lý danh mục', 'categories', 'Tạo/sửa/xóa danh mục'),

    ('inventory.view', 'Xem tồn kho', 'inventory', 'Xem tồn kho sản phẩm'),
    ('inventory.manage', 'Quản lý kho', 'inventory', 'Điều chỉnh tồn kho, tạo phiếu nhập'),
    ('inventory.history', 'Xem lịch sử kho', 'inventory', 'Xem lịch sử nhập/xuất'),

    ('suppliers.view', 'Xem nhà cung cấp', 'suppliers', 'Xem danh sách NCC'),
    ('suppliers.manage', 'Quản lý nhà cung cấp', 'suppliers', 'Tạo/sửa/xóa NCC'),

    ('stock_receipts.view', 'Xem phiếu nhập', 'stock_receipts', 'Xem danh sách phiếu nhập'),
    ('stock_receipts.create', 'Tạo phiếu nhập', 'stock_receipts', 'Tạo phiếu nhập mới'),
    ('stock_receipts.cancel', 'Hủy phiếu nhập', 'stock_receipts', 'Hủy phiếu và rollback'),

    ('orders.view', 'Xem đơn hàng', 'orders', 'Xem danh sách đơn'),
    ('orders.update_status', 'Cập nhật trạng thái đơn', 'orders', 'Đổi trạng thái đơn hàng'),
    ('orders.cancel', 'Hủy đơn hàng', 'orders', 'Hủy đơn hàng'),

    ('customers.view', 'Xem khách hàng', 'customers', 'Xem danh sách khách'),
    ('customers.manage', 'Quản lý khách hàng', 'customers', 'Khóa/mở khách hàng'),

    ('banners.manage', 'Quản lý banner', 'marketing', 'Banner trang chủ'),
    ('collections.manage', 'Quản lý bộ sưu tập', 'marketing', 'Bộ sưu tập SP'),
    ('lookbook.manage', 'Quản lý lookbook', 'marketing', 'Lookbook'),
    ('coupons.manage', 'Quản lý mã giảm giá', 'marketing', 'Coupon'),
    ('promotions.manage', 'Quản lý khuyến mãi', 'marketing', 'Chương trình KM'),
    ('flash_sales.manage', 'Quản lý flash sale', 'marketing', 'Flash sale'),
    ('homepage.manage', 'Quản lý trang chủ', 'marketing', 'Section trang chủ'),
    ('pages.manage', 'Quản lý trang tĩnh', 'marketing', 'Trang nội dung'),
    ('menus.manage', 'Quản lý menu', 'marketing', 'Menu điều hướng'),

    ('reviews.view', 'Xem đánh giá', 'reviews', 'Xem review SP'),
    ('reviews.moderate', 'Duyệt đánh giá', 'reviews', 'Duyệt/từ chối review'),

    ('attributes.manage', 'Quản lý thuộc tính', 'attributes', 'Size, màu, chất liệu'),

    ('settings.view', 'Xem cài đặt', 'settings', 'Cài đặt cửa hàng'),
    ('settings.manage', 'Quản lý cài đặt', 'settings', 'Thay đổi cài đặt'),

    ('staff.view', 'Xem nhân viên', 'staff', 'Xem danh sách NV'),
    ('staff.manage', 'Quản lý nhân viên', 'staff', 'Thêm/sửa/xóa NV'),

    ('roles.manage', 'Quản lý vai trò', 'staff', 'Cấu hình quyền cho vai trò'),

    ('chat.view', 'Xem hội thoại hỗ trợ', 'support', 'Xem inbox và lịch sử chat'),
    ('chat.reply', 'Trả lời hội thoại', 'support', 'Nhận phiên và trả lời khách'),
    ('chat.manage', 'Quản lý hội thoại', 'support', 'Gán/đóng/quản lý phiên chat');

INSERT INTO VaiTro (MaVaiTro, TenVaiTro, MoTa, LaMacDinh) VALUES
    ('admin', 'Quản trị viên', 'Toàn quyền hệ thống', 1),
    ('warehouse_manager', 'Quản lý kho', 'Quản lý kho hàng + nhập xuất', 1),
    ('sales_staff', 'Nhân viên bán hàng', 'Xử lý đơn hàng + chăm khách', 1),
    ('marketing_staff', 'Nhân viên marketing', 'Banner, khuyến mãi, lookbook', 1);
SET @AdminId = (SELECT Id FROM VaiTro WHERE MaVaiTro = 'admin');
SET @WarehouseId = (SELECT Id FROM VaiTro WHERE MaVaiTro = 'warehouse_manager');
SET @SalesId = (SELECT Id FROM VaiTro WHERE MaVaiTro = 'sales_staff');
SET @MarketingId = (SELECT Id FROM VaiTro WHERE MaVaiTro = 'marketing_staff');
INSERT INTO VaiTro_QuyenHan (VaiTroId, QuyenHanId)
    SELECT @AdminId, Id FROM QuyenHan;

INSERT INTO VaiTro_QuyenHan (VaiTroId, QuyenHanId)
    SELECT @WarehouseId, Id FROM QuyenHan
    WHERE MaQuyen IN (
        'dashboard.view',
        'products.view',
        'inventory.view', 'inventory.manage', 'inventory.history',
        'suppliers.view', 'suppliers.manage',
        'stock_receipts.view', 'stock_receipts.create', 'stock_receipts.cancel',
        'reports.view'
    );

INSERT INTO VaiTro_QuyenHan (VaiTroId, QuyenHanId)
    SELECT @SalesId, Id FROM QuyenHan
    WHERE MaQuyen IN (
        'dashboard.view',
        'orders.view', 'orders.update_status', 'orders.cancel',
        'customers.view', 'customers.manage',
        'products.view',
        'reviews.view', 'reviews.moderate',
        'chat.view', 'chat.reply',
        'reports.view'
    );

INSERT INTO VaiTro_QuyenHan (VaiTroId, QuyenHanId)
    SELECT @MarketingId, Id FROM QuyenHan
    WHERE MaQuyen IN (
        'dashboard.view',
        'banners.manage', 'collections.manage', 'lookbook.manage',
        'coupons.manage', 'promotions.manage', 'flash_sales.manage',
        'homepage.manage', 'pages.manage', 'menus.manage',
        'products.view',
        'reports.view'
    );
COMMIT;
