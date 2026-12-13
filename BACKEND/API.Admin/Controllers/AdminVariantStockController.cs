using System.Security.Claims;
using API.Admin.Data;
using API.Admin.DTOs;
using API.Admin.Models;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Shared.Authorization;

namespace API.Admin.Controllers;

[ApiController]
[Route("api/admin/variant-stock")]
[Authorize]
public class AdminVariantStockController(AdminDbContext db) : ControllerBase
{
    /// <summary>Danh sách tồn theo biến thể (có filter SP, low stock)</summary>
    [HttpGet]
    [HasPermission("inventory.view")]
    public async Task<IActionResult> GetAll(
        [FromQuery] int? sanPhamId,
        [FromQuery] string? search,
        [FromQuery] bool? lowStock,
        [FromQuery] int threshold = 5)
    {
        var q = from v in db.TonKhoBienThe
                join p in db.SanPham on v.SanPhamId equals p.Id
                select new { v, p };

        if (sanPhamId.HasValue) q = q.Where(x => x.v.SanPhamId == sanPhamId.Value);
        if (!string.IsNullOrEmpty(search))
            q = q.Where(x => x.p.TenSanPham.Contains(search) || x.p.MaSanPham.Contains(search));
        if (lowStock == true) q = q.Where(x => x.v.SoLuong <= threshold);

        var items = await q
            .OrderBy(x => x.v.SoLuong)
            .Select(x => new VariantStockDTO
            {
                Id = x.v.Id,
                SanPhamId = x.v.SanPhamId,
                TenSanPham = x.p.TenSanPham,
                HinhAnh = x.p.HinhAnh,
                MaSanPham = x.p.MaSanPham,
                KichCo = x.v.KichCo,
                MauSac = x.v.MauSac,
                SoLuong = x.v.SoLuong,
                SoLuongDaBan = x.v.SoLuongDaBan,
                GiaVonTrungBinh = x.v.GiaVonTrungBinh,
                NgayCapNhat = x.v.NgayCapNhat
            })
            .ToListAsync();
        return Ok(items);
    }

    /// <summary>Tổng tồn theo SP — để hiển thị card tóm tắt (theo biến thể)</summary>
    [HttpGet("by-product/{sanPhamId:int}")]
    [HasPermission("inventory.view")]
    public async Task<IActionResult> GetByProduct(int sanPhamId)
    {
        var sp = await db.SanPham.FindAsync(sanPhamId);
        if (sp is null) return NotFound();

        var variants = await db.TonKhoBienThe
            .Where(v => v.SanPhamId == sanPhamId)
            .OrderBy(v => v.MauSac).ThenBy(v => v.KichCo)
            .Select(v => new VariantStockDTO
            {
                Id = v.Id,
                SanPhamId = v.SanPhamId,
                TenSanPham = sp.TenSanPham,
                HinhAnh = sp.HinhAnh,
                MaSanPham = sp.MaSanPham,
                KichCo = v.KichCo,
                MauSac = v.MauSac,
                SoLuong = v.SoLuong,
                SoLuongDaBan = v.SoLuongDaBan,
                GiaVonTrungBinh = v.GiaVonTrungBinh,
                NgayCapNhat = v.NgayCapNhat
            })
            .ToListAsync();

        return Ok(new
        {
            sanPhamId,
            tenSanPham = sp.TenSanPham,
            tonKhoTong = sp.TonKho,
            tongTuBienThe = variants.Sum(v => v.SoLuong),
            soBienThe = variants.Count,
            variants
        });
    }

    /// <summary>Điều chỉnh tồn 1 biến thể (kiểm kê / sửa lệch)</summary>
    [HttpPut("{id:int}")]
    [HasPermission("inventory.manage")]
    public async Task<IActionResult> AdjustVariant(int id, [FromBody] AdjustVariantDTO dto)
    {
        if (dto.SoLuong < 0) return BadRequest(new { error = "Số lượng không được âm." });
        var mode = dto.LoaiThayDoi ?? "set";
        if (mode is not ("import" or "export" or "set"))
            return BadRequest(new { error = "Loại điều chỉnh không hợp lệ." });
        if (mode != "set" && dto.SoLuong == 0)
            return BadRequest(new { error = "Số lượng phải lớn hơn 0." });

        await using var transaction = await db.Database.BeginTransactionAsync(System.Data.IsolationLevel.Serializable);
        var v = await db.TonKhoBienThe.FindAsync(id);
        if (v is null) return NotFound();

        var sp = await db.SanPham.FindAsync(v.SanPhamId);
        if (sp is null) return NotFound(new { error = "Sản phẩm không tồn tại." });

        var oldQty = v.SoLuong;
        if (mode == "export" && dto.SoLuong > oldQty)
            return BadRequest(new { error = "Không đủ tồn kho biến thể." });
        if (mode == "import" && dto.SoLuong > int.MaxValue - oldQty)
            return BadRequest(new { error = "Số lượng vượt giới hạn." });
        var newQty = mode == "import" ? oldQty + dto.SoLuong :
                     mode == "export" ? oldQty - dto.SoLuong : dto.SoLuong;
        if (newQty < v.SoLuongDaGiu)
            return Conflict(new { error = "Không thể giảm tồn dưới số lượng đang được giữ trong giỏ hàng." });
        var diff = newQty - oldQty;
        var variantTotal = await db.TonKhoBienThe.Where(x => x.SanPhamId == sp.Id).SumAsync(x => (long)x.SoLuong);
        if (variantTotal != sp.TonKho)
            return Conflict(new { error = "Tồn tổng đang lệch biến thể. Cần đối soát trước khi điều chỉnh." });
        var newTotal = variantTotal + diff;
        if (newTotal < 0 || newTotal > int.MaxValue)
            return BadRequest(new { error = "Tồn tổng không hợp lệ." });

        v.SoLuong = newQty;
        v.NgayCapNhat = DateTime.UtcNow;

        var tonKhoTruoc = sp.TonKho;
        sp.TonKho = (int)newTotal;
        sp.NgayCapNhat = DateTime.UtcNow;
        if (sp.TonKho == 0 && sp.TrangThai == "active") sp.TrangThai = "out-of-stock";
        else if (sp.TonKho > 0 && sp.TrangThai == "out-of-stock") sp.TrangThai = "active";

        var adminName = User.FindFirstValue(ClaimTypes.Name) ?? "Admin";
        db.TonKhoLichSu.Add(new TonKhoLichSu
        {
            SanPhamId = v.SanPhamId,
            TenSanPham = sp.TenSanPham,
            LoaiThayDoi = mode,
            SoLuong = mode == "set" ? Math.Abs(diff) : dto.SoLuong,
            TonKhoTruoc = tonKhoTruoc,
            TonKhoSau = sp.TonKho,
            GhiChu = $"Điều chỉnh kiểm kê - Size {v.KichCo} / Màu {v.MauSac}: {oldQty} → {newQty}" +
                    (!string.IsNullOrEmpty(dto.LyDo) ? $" - Lý do: {dto.LyDo}" : ""),
            NguoiThucHien = adminName
        });

        await db.SaveChangesAsync();
        await transaction.CommitAsync();
        return Ok(new
        {
            v.Id, v.SanPhamId, v.KichCo, v.MauSac, v.SoLuong,
            tonKhoTongMoi = sp.TonKho
        });
    }
}

public class AdjustVariantDTO
{
    /// <summary>Số lượng tồn mới (đặt lại tuyệt đối)</summary>
    public int SoLuong { get; set; }
    public string? LyDo { get; set; }
    public string? LoaiThayDoi { get; set; } = "set";
}
