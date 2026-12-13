using API.Admin.Controllers;
using API.Admin.Data;
using API.Admin.Models;
using Microsoft.AspNetCore.Http;
using Microsoft.AspNetCore.Mvc;
using Microsoft.Data.Sqlite;
using Microsoft.EntityFrameworkCore;
using Xunit;

namespace API.Customer.Tests;

public sealed class AdminInventoryCorrectionTests
{
    [Fact]
    public async Task VariantCorrection_UpdatesTotalAndHistory_RejectsInvalidAndReservedAmounts()
    {
        using var conn = new SqliteConnection("Data Source=:memory:");
        await conn.OpenAsync();
        using var db = new AdminDbContext(new DbContextOptionsBuilder<AdminDbContext>().UseSqlite(conn).Options);
        await db.Database.EnsureCreatedAsync();
        var product = new SanPham { TenSanPham = "QA", MaSanPham = "QA-UNIT", TonKho = 6, TrangThai = "active", GioiTinh = "Tre em" };
        db.SanPham.Add(product);
        await db.SaveChangesAsync();
        var v = new TonKhoBienThe { SanPhamId = product.Id, KichCo = "110", MauSac = "Trắng", SoLuong = 6, SoLuongDaGiu = 2 };
        db.TonKhoBienThe.Add(v);
        await db.SaveChangesAsync();
        var controller = new AdminVariantStockController(db) { ControllerContext = new ControllerContext { HttpContext = new DefaultHttpContext() } };
        async Task<IActionResult> Apply(string mode, int amount) =>
            await controller.AdjustVariant(v.Id, new AdjustVariantDTO { LoaiThayDoi = mode, SoLuong = amount, LyDo = "QA" });
        Assert.IsType<OkObjectResult>(await Apply("import", 5));
        Assert.Equal(11, v.SoLuong);
        Assert.Equal(11, product.TonKho);
        Assert.IsType<OkObjectResult>(await Apply("export", 3));
        Assert.Equal(8, v.SoLuong);
        Assert.IsType<OkObjectResult>(await Apply("set", 10));
        Assert.Equal(10, product.TonKho);
        Assert.IsType<BadRequestObjectResult>(await Apply("import", -2));
        Assert.IsType<BadRequestObjectResult>(await Apply("export", 11));
        Assert.IsType<ConflictObjectResult>(await Apply("set", 1));
        Assert.Equal(10, v.SoLuong);
        Assert.Equal(10, product.TonKho);
        var history = await db.TonKhoLichSu.OrderBy(h => h.Id).ToListAsync();
        Assert.Equal(new[] { "import", "export", "set" }, history.Select(h => h.LoaiThayDoi));
        Assert.Equal(new[] { 6, 11, 8 }, history.Select(h => h.TonKhoTruoc));
        Assert.Equal(new[] { 11, 8, 10 }, history.Select(h => h.TonKhoSau));
        v.SoLuongDaGiu = 0;
        await db.SaveChangesAsync();
        Assert.IsType<OkObjectResult>(await Apply("set", 0));
        Assert.Equal("out-of-stock", product.TrangThai);
        Assert.Equal(0, product.TonKho);
        Assert.Equal(0, v.SoLuong);
    }

    [Fact]
    public async Task Categories_RejectDeletingCategoryReferencedByProduct()
    {
        using var conn = new SqliteConnection("Data Source=:memory:");
        await conn.OpenAsync();
        using var db = new AdminDbContext(new DbContextOptionsBuilder<AdminDbContext>().UseSqlite(conn).Options);
        await db.Database.EnsureCreatedAsync();
        var category = new DanhMuc { TenDanhMuc = "QA linked", Slug = "qa-linked" };
        db.DanhMuc.Add(category);
        await db.SaveChangesAsync();
        db.SanPham.Add(new SanPham { TenSanPham = "QA", MaSanPham = "QA-LINKED", DanhMucPhu = category.TenDanhMuc });
        await db.SaveChangesAsync();
        var controller = new AdminCategoriesController(db);
        Assert.IsType<ConflictObjectResult>(await controller.Delete(category.Id));
        Assert.NotNull(await db.DanhMuc.FindAsync(category.Id));
        Assert.Single(await db.SanPham.ToListAsync());
    }
}
