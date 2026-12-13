using API.Admin.Controllers;
using API.Admin.Data;
using API.Admin.Models;
using Microsoft.AspNetCore.Mvc;
using Microsoft.Data.Sqlite;
using Microsoft.EntityFrameworkCore;
using Xunit;

namespace API.Customer.Tests;

public sealed class AdminOrderWorkflowTests
{
    [Theory]
    [InlineData("pending")]
    [InlineData("confirmed")]
    public async Task Cancellation_RestoresStockAndCouponOnce(string initial)
    {
        using var conn = new SqliteConnection("Data Source=:memory:");
        await conn.OpenAsync();
        using var db = new AdminDbContext(new DbContextOptionsBuilder<AdminDbContext>().UseSqlite(conn).Options);
        await db.Database.EnsureCreatedAsync();
        var customer = new NguoiDung { HoTen = "QA", Email = "qa@kidstyle.test" };
        var product = new SanPham { TenSanPham = "QA", MaSanPham = "QA-ORDER", TonKho = 3, SoLuongDaBan = 2, TrangThai = "active" };
        var coupon = new MaGiamGia { MaCoupon = "QA10", DaSuDung = 1, SoLuotDung = 100, NgayBatDau = DateTime.UtcNow.AddDays(-1), NgayKetThuc = DateTime.UtcNow.AddDays(1) };
        db.AddRange(customer, product, coupon);
        await db.SaveChangesAsync();
        var variant = new TonKhoBienThe { SanPhamId = product.Id, KichCo = "110", MauSac = "Trắng", SoLuong = 3, SoLuongDaBan = 2 };
        var order = new DonHang { MaDonHang = "QA-CANCEL", NguoiDungId = customer.Id, TrangThai = initial, MaGiamGia = "QA10",
            ChiTiet = [new ChiTietDonHang { SanPhamId = product.Id, TenSanPham = "QA", KichCo = "110", MauSac = "Trắng", SoLuong = 2, DonGia = 100000 }] };
        db.AddRange(variant, order);
        await db.SaveChangesAsync();
        var controller = new AdminOrdersController(db);
        async Task<IActionResult> Move(string status) => await controller.UpdateStatus(order.Id, new UpdateStatusDto { TrangThai = status });
        Assert.IsType<OkObjectResult>(await Move("cancelled"));
        Assert.Equal(5, product.TonKho);
        Assert.Equal(5, variant.SoLuong);
        Assert.Equal(0, coupon.DaSuDung);
        Assert.IsType<OkObjectResult>(await Move("cancelled"));
        Assert.IsType<ConflictObjectResult>(await Move("confirmed"));
        Assert.Equal(5, product.TonKho);
        Assert.Equal(5, variant.SoLuong);
        Assert.Equal(0, coupon.DaSuDung);
        Assert.Equal("cancelled", order.TrangThai);
    }

    [Fact]
    public async Task CompletedOrder_RejectsBackwardTransitionsAndPreservesTimestamp()
    {
        using var conn = new SqliteConnection("Data Source=:memory:");
        await conn.OpenAsync();
        using var db = new AdminDbContext(new DbContextOptionsBuilder<AdminDbContext>().UseSqlite(conn).Options);
        await db.Database.EnsureCreatedAsync();
        var customer = new NguoiDung { HoTen = "QA", Email = "qa@kidstyle.test" };
        db.Add(customer);
        await db.SaveChangesAsync();
        var order = new DonHang { MaDonHang = "QA-WORKFLOW", NguoiDungId = customer.Id, TrangThai = "pending", TongTien = 129000 };
        db.Add(order);
        await db.SaveChangesAsync();
        var controller = new AdminOrdersController(db);
        async Task<IActionResult> Move(string status) => await controller.UpdateStatus(order.Id, new UpdateStatusDto { TrangThai = status });
        Assert.IsType<ConflictObjectResult>(await Move("completed"));
        Assert.IsType<OkObjectResult>(await Move("confirmed"));
        var confirmedAt = order.NgayXacNhan;
        Assert.IsType<OkObjectResult>(await Move("confirmed"));
        Assert.Equal(confirmedAt, order.NgayXacNhan);
        Assert.IsType<OkObjectResult>(await Move("shipping"));
        Assert.IsType<OkObjectResult>(await Move("completed"));
        var completedAt = order.NgayHoanThanh;
        Assert.IsType<OkObjectResult>(await Move("completed"));
        Assert.Equal(completedAt, order.NgayHoanThanh);
        Assert.IsType<ConflictObjectResult>(await Move("cancelled"));
        Assert.IsType<ConflictObjectResult>(await Move("pending"));
        Assert.Equal("completed", order.TrangThai);
        Assert.Equal(129000m, order.TongTien);
        Assert.Single(db.DonHang);
    }
}
