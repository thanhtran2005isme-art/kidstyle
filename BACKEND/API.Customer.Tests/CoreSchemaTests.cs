using API.Admin.Data;
using API.Auth.Data;
using API.Customer.Data;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata;
using Xunit;

namespace API.Customer.Tests;

public sealed class CoreSchemaTests
{
    private static readonly string[] RetainedTables =
    [
        "NguoiDung","DanhMuc","SanPham","ThuocTinhSanPham","GioHang","DonHang",
        "ChiTietDonHang","DanhSachYeuThich","DanhGia","DiaChi","MaGiamGia","Banner",
        "TonKho_LichSu","CanhBaoTonKho","CauHinhCuaHang","LichSuThanhToan","ThongBao",
        "NhatKyHoatDong","NhaCungCap","PhieuNhap","ChiTietPhieuNhap","TonKhoBienThe",
        "PasswordResetToken","OtpCode","LoginActivity","EmailVerificationToken",
        "BangSize","CauHoiSanPham","PhienXemSanPham","LichSuTrangThaiVanChuyen",
        "VaiTro","QuyenHan","VaiTro_QuyenHan","NhanVien","LichSuDangNhapNV"
    ];

    private static void ValidateModel(DbContext db, int expectedCount)
    {
        var entities = db.Model.GetEntityTypes().ToArray();
        var tables = entities.Select(e => e.GetTableName()).Distinct().ToArray();
        Assert.Equal(expectedCount, tables.Length);
        foreach (var e in entities)
        {
            var table = e.GetTableName();
            Assert.NotNull(table);
            Assert.Contains(table!, RetainedTables);
            var identifier = StoreObjectIdentifier.Table(table!, e.GetSchema());
            Assert.DoesNotContain(e.GetProperties(), p =>
                string.Equals(p.GetColumnName(identifier), "BoSuuTapId", StringComparison.OrdinalIgnoreCase));
            foreach (var fk in e.GetForeignKeys())
            {
                Assert.Contains(fk.PrincipalEntityType.GetTableName()!, RetainedTables);
            }
        }
    }

    [Fact]
    public void AdminModel_UsesOnlyRetainedTables()
    {
        using var db = new AdminDbContext(new DbContextOptionsBuilder<AdminDbContext>().UseSqlite("Data Source=:memory:").Options);
        ValidateModel(db, 16);
    }

    [Fact]
    public void CustomerModel_UsesOnlyRetainedTables()
    {
        using var db = new CustomerDbContext(new DbContextOptionsBuilder<CustomerDbContext>().UseSqlite("Data Source=:memory:").Options);
        ValidateModel(db, 19);
    }

    [Fact]
    public void AuthModel_PreservesAllSecurityTables()
    {
        using var db = new AuthDbContext(new DbContextOptionsBuilder<AuthDbContext>().UseSqlite("Data Source=:memory:").Options);
        ValidateModel(db, 10);
    }
}
