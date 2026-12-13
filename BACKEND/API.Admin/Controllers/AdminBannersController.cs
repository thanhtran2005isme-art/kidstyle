using API.Admin.Data;
using API.Admin.Models;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Shared.Authorization;

namespace API.Admin.Controllers;

[ApiController]
[Route("api/admin/banners")]
[Authorize]
[HasPermission("banners.manage")]
public class AdminBannersController(AdminDbContext db) : ControllerBase
{
    [HttpGet]
    public async Task<IActionResult> GetAll() =>
        Ok(await db.Banner.OrderBy(b => b.ThuTu).ToListAsync());

    private static string? Validate(Banner b)
    {
        if (string.IsNullOrWhiteSpace(b.TieuDe) || string.IsNullOrWhiteSpace(b.HinhAnh))
            return "Tiêu đề và hình ảnh banner là bắt buộc.";
        if (b.TieuDe.Length > 200 || b.HinhAnh.Length > 500 || b.LienKet?.Length > 500)
            return "Thông tin banner vượt độ dài cho phép.";
        if (b.TrangThai is not ("active" or "inactive") || b.LoaiBanner is not ("slider" or "banner"))
            return "Loại hoặc trạng thái banner không hợp lệ.";
        if (b.NgayBatDau.HasValue && b.NgayKetThuc.HasValue && b.NgayKetThuc < b.NgayBatDau)
            return "Khoảng thời gian banner không hợp lệ.";
        return null;
    }

    [HttpPost]
    public async Task<IActionResult> Create([FromBody] Banner b)
    {
        var error = Validate(b); if (error != null) return BadRequest(new { error });
        b.Id = 0; b.NgayTao = DateTime.UtcNow;
        db.Banner.Add(b); await db.SaveChangesAsync(); return Ok(b);
    }

    [HttpPut("{id}")]
    public async Task<IActionResult> Update(int id, [FromBody] Banner dto)
    {
        var error = Validate(dto); if (error != null) return BadRequest(new { error });
        var b = await db.Banner.FindAsync(id);
        if (b is null) return NotFound();
        b.TieuDe = dto.TieuDe; b.TieuDePhu = dto.TieuDePhu; b.MoTa = dto.MoTa;
        b.HinhAnh = dto.HinhAnh; b.LienKet = dto.LienKet; b.LoaiBanner = dto.LoaiBanner;
        b.ViTri = dto.ViTri; b.ThuTu = dto.ThuTu; b.TrangThai = dto.TrangThai;
        b.NgayBatDau = dto.NgayBatDau; b.NgayKetThuc = dto.NgayKetThuc;
        await db.SaveChangesAsync(); return Ok(b);
    }

    [HttpDelete("{id}")]
    public async Task<IActionResult> Delete(int id)
    {
        var b = await db.Banner.FindAsync(id);
        if (b is null) return NotFound();
        db.Banner.Remove(b); await db.SaveChangesAsync(); return NoContent();
    }
}
