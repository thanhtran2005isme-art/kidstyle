using API.Customer.Data;
using API.Customer.DTOs;
using API.Customer.Services.Shipping;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace API.Customer.Controllers;

[ApiController]
[Route("api/shipping")]
public class ShippingController(
    IShippingService shipping,
    CustomerDbContext db) : ControllerBase
{
    /// <summary>Danh sách nhà vận chuyển đang bật trong hệ thống</summary>
    [HttpGet("providers")]
    public async Task<ActionResult<List<ShippingProviderDTO>>> GetProviders()
        => Ok(await shipping.GetProvidersAsync());

    /// <summary>Tính phí ship — public, không cần đăng nhập</summary>
    [HttpPost("quote")]
    public async Task<ActionResult<ShippingQuoteResponseDTO>> Quote([FromBody] ShippingQuoteRequestDTO req)
        => Ok(await shipping.QuoteAsync(req));

    /// <summary>Tracking đơn hàng theo orderCode (public)</summary>
    [HttpGet("track/{orderCode}")]
    public async Task<ActionResult<ShippingTrackingDTO>> Track(string orderCode)
    {
        var order = await db.Orders
            .Include(o => o.ShippingHistories)
            .FirstOrDefaultAsync(o => o.OrderCode == orderCode);

        if (order is null) return NotFound(new { message = "Không tìm thấy đơn hàng" });

        var dto = new ShippingTrackingDTO
        {
            OrderId = order.Id,
            OrderCode = order.OrderCode,
            MaVanDon = order.TrackingCode,
            NhaVanChuyen = order.ShippingProvider,
            LinkTracking = order.TrackingUrl,
            TrangThaiVanChuyen = order.ShippingStatus ?? "pending",
            TrangThaiDonHang = order.Status,
            LeadTimeHours = order.LeadTimeHours,
            CreatedAt = order.CreatedAt,
            History = order.ShippingHistories
                .OrderBy(h => h.Time)
                .Select(h => new ShippingTrackingHistoryDTO
                {
                    Id = h.Id,
                    TrangThai = h.Status,
                    MoTa = h.Description,
                    ViTri = h.Location,
                    ThoiGian = h.Time
                }).ToList()
        };
        return Ok(dto);
    }

}
