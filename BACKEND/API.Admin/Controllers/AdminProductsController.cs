using API.Admin.Data;
using API.Admin.Models;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Shared.Authorization;

namespace API.Admin.Controllers;

[ApiController]
[Route("api/admin/products")]
[Authorize]
public class AdminProductsController(AdminDbContext db) : ControllerBase
{
    [HttpGet]
    [HasPermission("products.view")]
    public async Task<IActionResult> GetAll([FromQuery] string? search, [FromQuery] string? category,
        [FromQuery] string? status, [FromQuery] int page = 1, [FromQuery] int pageSize = 20)
    {
        var q = db.SanPham.AsQueryable();
        if (!string.IsNullOrEmpty(search))
            q = q.Where(p => p.TenSanPham.Contains(search) || p.MaSanPham.Contains(search));
        if (!string.IsNullOrEmpty(category)) q = q.Where(p => p.DanhMuc == category);
        if (!string.IsNullOrEmpty(status)) q = q.Where(p => p.TrangThai == status);

        var total = await q.CountAsync();
        var items = await q.OrderByDescending(p => p.NgayTao)
            .Skip((page - 1) * pageSize).Take(pageSize).ToListAsync();
        return Ok(new { items, total, page, pageSize });
    }

    [HttpGet("{id}")]
    [HasPermission("products.view")]
    public async Task<IActionResult> GetById(int id)
    {
        var sp = await db.SanPham.FindAsync(id);
        return sp is null ? NotFound() : Ok(sp);
    }

    [HttpPost]
    [HasPermission("products.create")]
    public async Task<IActionResult> Create([FromBody] SanPham sp)
    {
        if (sp.GioiTinh != "Tre em")
            return BadRequest(new { message = "KidStyle chỉ kinh doanh sản phẩm trẻ em." });
        var validation = await ValidateCatalogAsync(sp, null);
        if (validation is not null) return validation;
        sp.Menu = "treem";
        sp.NgayTao = DateTime.UtcNow;
        db.SanPham.Add(sp);
        await db.SaveChangesAsync();
        return Ok(sp);
    }

    [HttpPut("{id}")]
    [HasPermission("products.update")]
    public async Task<IActionResult> Update(int id, [FromBody] SanPham dto)
    {
        var sp = await db.SanPham.FindAsync(id);
        if (sp is null) return NotFound();

        if (dto.GioiTinh != "Tre em" && (dto.TrangThai == "active" || dto.GioiTinh != sp.GioiTinh))
            return BadRequest(new { message = "Không thể mở bán sản phẩm ngoài danh mục trẻ em." });
        var validation = await ValidateCatalogAsync(dto, id);
        if (validation is not null) return validation;
        sp.NhomTuoi = dto.NhomTuoi;
        sp.Menu = dto.GioiTinh == "Tre em" ? "treem" : sp.Menu;
        sp.TenSanPham = dto.TenSanPham; sp.DanhMucId = dto.DanhMucId; sp.DanhMuc = dto.DanhMuc;
        sp.DanhMucPhu = dto.DanhMucPhu; sp.PhongCach = dto.PhongCach; sp.GioiTinh = dto.GioiTinh;
        sp.Gia = dto.Gia; sp.GiaCu = dto.GiaCu; sp.TrangThai = dto.TrangThai;
        sp.HinhAnh = dto.HinhAnh; sp.DanhSachAnh = dto.DanhSachAnh; sp.MoTaNgan = dto.MoTaNgan;
        sp.MoTaChiTiet = dto.MoTaChiTiet; sp.MaSanPham = dto.MaSanPham; sp.Slug = dto.Slug;
        sp.LaSanPhamMoi = dto.LaSanPhamMoi; sp.DangGiamGia = dto.DangGiamGia;
        sp.BanChayNhat = dto.BanChayNhat; sp.DanhSachMau = dto.DanhSachMau;
        sp.DanhSachSize = dto.DanhSachSize; sp.BienThe = dto.BienThe;
        sp.ThongSoKyThuat = dto.ThongSoKyThuat;
        sp.MetaTitle = dto.MetaTitle; sp.MetaDescription = dto.MetaDescription;
        sp.NgayCapNhat = DateTime.UtcNow;

        await db.SaveChangesAsync();
        return Ok(sp);
    }

    private async Task<IActionResult?> ValidateCatalogAsync(SanPham product, int? existingId)
    {
        product.TenSanPham = product.TenSanPham.Trim();
        product.MaSanPham = product.MaSanPham.Trim().ToUpperInvariant();
        if (string.IsNullOrWhiteSpace(product.TenSanPham) || string.IsNullOrWhiteSpace(product.MaSanPham))
            return BadRequest(new { message = "Tên sản phẩm và SKU không được để trống." });
        if (product.Gia < 0 || (product.TrangThai != "draft" && product.Gia <= 0))
            return BadRequest(new { message = "Giá gốc phải lớn hơn 0 khi mở bán." });
        if (product.GiaCu.HasValue && product.GiaCu.Value <= product.Gia)
            return BadRequest(new { message = "Giá sale phải nhỏ hơn giá gốc." });
        if (await db.SanPham.AnyAsync(p => (!existingId.HasValue || p.Id != existingId.Value) && p.MaSanPham == product.MaSanPham))
            return Conflict(new { message = "SKU đã tồn tại. Vui lòng đổi SKU khác." });
        if (!string.IsNullOrWhiteSpace(product.Slug) && await db.SanPham.AnyAsync(p => (!existingId.HasValue || p.Id != existingId.Value) && p.Slug == product.Slug))
            return Conflict(new { message = "Slug đã tồn tại. Vui lòng đổi slug khác." });
        return null;
    }

    [HttpDelete("{id}")]
    [HasPermission("products.delete")]
    public async Task<IActionResult> Delete(int id)
    {
        var sp = await db.SanPham.FindAsync(id);
        if (sp is null) return NotFound();
        db.SanPham.Remove(sp);
        await db.SaveChangesAsync();
        return NoContent();
    }
}
// v1.1: Them GET chi tiet, POST tao moi
// v1.2: Them PUT cap nhat va DELETE xoa
