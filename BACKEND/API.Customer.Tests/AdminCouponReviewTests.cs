using API.Admin.Controllers;
using API.Admin.Data;
using API.Admin.Models;
using Microsoft.AspNetCore.Mvc;
using Microsoft.Data.Sqlite;
using Microsoft.EntityFrameworkCore;
using Xunit;

namespace API.Customer.Tests;

public sealed class AdminCouponReviewTests
{
    private static MaGiamGia Coupon(string code, string type = "percent", decimal value = 15)
        => new() { MaCoupon = code, LoaiGiamGia = type, GiaTri = value, DonToiThieu = 100000,
            SoLuotDung = 1, NgayBatDau = DateTime.UtcNow.AddDays(-1), NgayKetThuc = DateTime.UtcNow.AddDays(30) };

    [Fact]
    public async Task Coupon_RejectsInvalidAndDuplicate_ProtectsUsedCoupon()
    {
        using var conn = new SqliteConnection("Data Source=:memory:");
        await conn.OpenAsync();
        using var db = new AdminDbContext(new DbContextOptionsBuilder<AdminDbContext>().UseSqlite(conn).Options);
        await db.Database.EnsureCreatedAsync();
        var api = new AdminCouponsController(db);
        Assert.IsType<BadRequestObjectResult>(await api.Create(Coupon(" ")));
        Assert.IsType<BadRequestObjectResult>(await api.Create(Coupon("BAD", "percent", 101)));
        Assert.IsType<BadRequestObjectResult>(await api.Create(Coupon("BAD", "fixed", -10000)));
        var badDates = Coupon("BAD");
        badDates.NgayKetThuc = badDates.NgayBatDau.AddDays(-1);
        Assert.IsType<BadRequestObjectResult>(await api.Create(badDates));
        Assert.Empty(db.MaGiamGia);
        var seed = Coupon("QA10", "percent", 10);
        seed.SoLuotDung = 100; seed.GiamToiDa = 50000;
        Assert.IsType<OkObjectResult>(await api.Create(seed));
        Assert.IsType<ConflictObjectResult>(await api.Create(Coupon(" qa10 ")));
        var pct = Coupon("QA-RUN-PCT");
        Assert.IsType<OkObjectResult>(await api.Create(pct));
        var updated = Coupon(pct.MaCoupon, "percent", 20); updated.DonToiThieu = 200000;
        Assert.IsType<OkObjectResult>(await api.Update(pct.Id, updated));
        Assert.Equal(20m, pct.GiaTri); Assert.Equal(200000m, pct.DonToiThieu);
        pct.DaSuDung = 1; await db.SaveChangesAsync();
        Assert.IsType<ConflictObjectResult>(await api.Delete(pct.Id));
        var unused = Coupon("QA-RUN-FIX", "fixed", 20000);
        Assert.IsType<OkObjectResult>(await api.Create(unused));
        Assert.IsType<NoContentResult>(await api.Delete(unused.Id));
        Assert.Equal(2, await db.MaGiamGia.CountAsync());
        Assert.Equal(10m, seed.GiaTri);
        Assert.Equal(100, seed.SoLuotDung);
    }

    [Fact]
    public async Task Reviews_ModerationAndDeletion_RefreshOnlyApprovedRating()
    {
        using var conn = new SqliteConnection("Data Source=:memory:");
        await conn.OpenAsync();
        using var db = new AdminDbContext(new DbContextOptionsBuilder<AdminDbContext>().UseSqlite(conn).Options);
        await db.Database.EnsureCreatedAsync();
        var product = new SanPham { MaSanPham = "QA-REVIEW", TenSanPham = "Áo QA", DiemDanhGia = 0 };
        var user = new NguoiDung { HoTen = "QA", Email = "qa@kidstyle.test" };
        db.AddRange(product, user);
        await db.SaveChangesAsync();
        var order = new DonHang { MaDonHang = "QA-RV", NguoiDungId = user.Id, TrangThai = "completed" };
        db.Add(order); await db.SaveChangesAsync();
        DanhGia Review(int stars) => new() { SanPhamId = product.Id, NguoiDungId = user.Id, DonHangId = order.Id, TenKhachHang = user.HoTen,
            SoSao = stars, NoiDung = "QA review", TrangThai = "pending" };
        var a = Review(5); var b = Review(3); var c = Review(1);
        db.AddRange(a,b,c); await db.SaveChangesAsync();
        var api = new AdminReviewsController(db);
        Assert.IsType<OkObjectResult>(await api.Approve(a.Id)); Assert.Equal(5d, product.DiemDanhGia);
        Assert.IsType<OkObjectResult>(await api.Approve(b.Id)); Assert.Equal(4d, product.DiemDanhGia);
        Assert.IsType<OkObjectResult>(await api.Reject(c.Id)); Assert.Equal(4d, product.DiemDanhGia);
        Assert.IsType<OkObjectResult>(await api.Reply(b.Id, new ReplyDto { PhanHoiAdmin = "Phản hồi QA" }));
        Assert.Equal("Phản hồi QA", b.PhanHoiAdmin);
        Assert.IsType<NoContentResult>(await api.Delete(a.Id)); Assert.Equal(3d, product.DiemDanhGia);
        Assert.IsType<OkObjectResult>(await api.Reject(b.Id)); Assert.Equal(0d, product.DiemDanhGia);
        Assert.Equal(2, await db.DanhGia.CountAsync());
    }
}
