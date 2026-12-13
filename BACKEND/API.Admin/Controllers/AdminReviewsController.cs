using API.Admin.Data;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Shared.Authorization;

namespace API.Admin.Controllers;

[ApiController]
[Route("api/admin/reviews")]
[Authorize]
public class AdminReviewsController(AdminDbContext db) : ControllerBase
{
    [HttpGet]
    [HasPermission("reviews.view")]
    public async Task<IActionResult> GetAll([FromQuery] string? status, [FromQuery] int page = 1, [FromQuery] int pageSize = 20)
    {
        var q = db.DanhGia.AsQueryable();
        if (!string.IsNullOrEmpty(status)) q = q.Where(d => d.TrangThai == status);
        var total = await q.CountAsync();
        var items = await q.OrderByDescending(d => d.NgayTao)
            .Skip((page - 1) * pageSize).Take(pageSize)
            .Select(d => new {
                d.Id, d.SanPhamId, d.NguoiDungId, d.TenKhachHang, d.DonHangId, d.SoSao, d.NoiDung,
                d.TrangThai, d.PhanHoiAdmin, d.NgayTao,
                TenSanPham = db.SanPham.Where(p => p.Id == d.SanPhamId).Select(p => p.TenSanPham).FirstOrDefault(),
                Email = db.NguoiDung.Where(u => u.Id == d.NguoiDungId).Select(u => u.Email).FirstOrDefault()
            }).ToListAsync();
        return Ok(new { items, total, page, pageSize });
    }

    private async Task RefreshRating(int productId)
    {
        var product = await db.SanPham.FindAsync(productId);
        if (product == null) return;
        product.DiemDanhGia = Math.Round(await db.DanhGia.Where(r => r.SanPhamId == productId && r.TrangThai == "approved").AverageAsync(r => (double?)r.SoSao) ?? 0, 1);
        await db.SaveChangesAsync();
    }

    [HttpPut("{id}/approve")]
    [HasPermission("reviews.moderate")]
    public async Task<IActionResult> Approve(int id)
    {
        var dg = await db.DanhGia.FindAsync(id);
        if (dg is null) return NotFound();
        await using var transaction = await db.Database.BeginTransactionAsync(System.Data.IsolationLevel.Serializable);
        dg.TrangThai = "approved";
        await db.SaveChangesAsync();
        await RefreshRating(dg.SanPhamId);
        await transaction.CommitAsync();
        return Ok(dg);
    }

    [HttpPut("{id}/reject")]
    [HasPermission("reviews.moderate")]
    public async Task<IActionResult> Reject(int id)
    {
        var dg = await db.DanhGia.FindAsync(id);
        if (dg is null) return NotFound();
        await using var transaction = await db.Database.BeginTransactionAsync(System.Data.IsolationLevel.Serializable);
        dg.TrangThai = "rejected";
        await db.SaveChangesAsync();
        await RefreshRating(dg.SanPhamId);
        await transaction.CommitAsync();
        return Ok(dg);
    }

    [HttpPut("{id}/reply")]
    [HasPermission("reviews.moderate")]
    public async Task<IActionResult> Reply(int id, [FromBody] ReplyDto dto)
    {
        var dg = await db.DanhGia.FindAsync(id);
        if (dg is null) return NotFound();
        dg.PhanHoiAdmin = dto.PhanHoiAdmin;
        await db.SaveChangesAsync();
        return Ok(dg);
    }

    [HttpDelete("{id}")]
    [HasPermission("reviews.moderate")]
    public async Task<IActionResult> Delete(int id)
    {
        var dg = await db.DanhGia.FindAsync(id);
        if (dg is null) return NotFound();
        await using var transaction = await db.Database.BeginTransactionAsync(System.Data.IsolationLevel.Serializable);
        db.DanhGia.Remove(dg); await db.SaveChangesAsync();
        await RefreshRating(dg.SanPhamId); await transaction.CommitAsync(); return NoContent();
    }
}

public class ReplyDto { public string PhanHoiAdmin { get; set; } = string.Empty; }
