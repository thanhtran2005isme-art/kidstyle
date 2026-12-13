using API.Admin.Data;
using API.Admin.Models;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Shared.Authorization;

namespace API.Admin.Controllers;

[ApiController]
[Route("api/admin/coupons")]
[Authorize]
[HasPermission("coupons.manage")]
public class AdminCouponsController(AdminDbContext db) : ControllerBase
{
    [HttpGet]
    public async Task<IActionResult> GetAll() =>
        Ok(await db.MaGiamGia.OrderByDescending(m => m.NgayTao).ToListAsync());

    private static string? Validate(MaGiamGia value)
    {
        if (string.IsNullOrWhiteSpace(value.MaCoupon)) return "Mã coupon bắt buộc.";
        if (value.LoaiGiamGia is not ("percent" or "fixed")) return "Loại giảm giá không hợp lệ.";
        if (value.GiaTri <= 0 || (value.LoaiGiamGia == "percent" && value.GiaTri > 100)) return "Giá trị giảm giá không hợp lệ.";
        if (value.DonToiThieu < 0 || value.GiamToiDa < 0 || value.SoLuotDung < 0) return "Điều kiện giảm giá không hợp lệ.";
        if (value.NgayBatDau == default || value.NgayKetThuc <= value.NgayBatDau) return "Ngày hết hạn phải sau ngày bắt đầu.";
        return null;
    }

    [HttpPost]
    public async Task<IActionResult> Create([FromBody] MaGiamGia mg)
    {
        var error = Validate(mg);
        if (error != null) return BadRequest(new { error });
        mg.MaCoupon = mg.MaCoupon.Trim().ToUpperInvariant();
        await using var transaction = await db.Database.BeginTransactionAsync(System.Data.IsolationLevel.Serializable);
        if (await db.MaGiamGia.AnyAsync(x => x.MaCoupon.ToUpper() == mg.MaCoupon))
            return Conflict(new { error = "Mã coupon đã tồn tại." });
        mg.Id = 0; mg.DaSuDung = 0; mg.NgayTao = DateTime.UtcNow;
        db.MaGiamGia.Add(mg); await db.SaveChangesAsync(); await transaction.CommitAsync(); return Ok(mg);
    }

    [HttpPut("{id}")]
    public async Task<IActionResult> Update(int id, [FromBody] MaGiamGia dto)
    {
        var error = Validate(dto);
        if (error != null) return BadRequest(new { error });
        dto.MaCoupon = dto.MaCoupon.Trim().ToUpperInvariant();
        await using var transaction = await db.Database.BeginTransactionAsync(System.Data.IsolationLevel.Serializable);
        var mg = await db.MaGiamGia.FindAsync(id);
        if (mg is null) return NotFound();
        if (await db.MaGiamGia.AnyAsync(x => x.Id != id && x.MaCoupon.ToUpper() == dto.MaCoupon))
            return Conflict(new { error = "Mã coupon đã tồn tại." });
        if (mg.MaCoupon != dto.MaCoupon && (mg.DaSuDung > 0 || await db.DonHang.AnyAsync(d => d.MaGiamGia == mg.MaCoupon)))
            return Conflict(new { error = "Không thể đổi mã coupon đã phát sinh đơn." });
        if (dto.SoLuotDung > 0 && dto.SoLuotDung < mg.DaSuDung)
            return BadRequest(new { error = "Giới hạn thấp hơn số lượt đã dùng." });
        mg.MaCoupon = dto.MaCoupon; mg.LoaiGiamGia = dto.LoaiGiamGia; mg.GiaTri = dto.GiaTri;
        mg.DonToiThieu = dto.DonToiThieu; mg.GiamToiDa = dto.GiamToiDa; mg.SoLuotDung = dto.SoLuotDung;
        mg.NgayBatDau = dto.NgayBatDau; mg.NgayKetThuc = dto.NgayKetThuc;
        mg.TrangThai = dto.TrangThai; mg.MoTa = dto.MoTa;
        await db.SaveChangesAsync(); await transaction.CommitAsync(); return Ok(mg);
    }

    [HttpDelete("{id}")]
    public async Task<IActionResult> Delete(int id)
    {
        var mg = await db.MaGiamGia.FindAsync(id);
        if (mg is null) return NotFound();
        if (mg.DaSuDung > 0 || await db.DonHang.AnyAsync(d => d.MaGiamGia == mg.MaCoupon))
            return Conflict(new { error = "Không thể xóa coupon đã phát sinh đơn." });
        db.MaGiamGia.Remove(mg); await db.SaveChangesAsync(); return NoContent();
    }
}
