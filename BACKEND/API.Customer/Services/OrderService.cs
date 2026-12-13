using API.Customer.Data;
using API.Customer.DTOs;
using API.Customer.Models;
using API.Customer.Services.Email;
using API.Customer.Services.Shipping;
using Microsoft.EntityFrameworkCore;

namespace API.Customer.Services;

public class OrderService(
    CustomerDbContext db,
    ICouponService couponService,
    IShippingService shippingService,
    IEmailService emailService,
    IConfiguration config) : IOrderService
{
    public async Task<OrderDTO> CreateOrderAsync(int userId, CreateOrderDTO dto)
    {
        if (string.IsNullOrWhiteSpace(dto.CustomerName) || string.IsNullOrWhiteSpace(dto.CustomerPhone) || string.IsNullOrWhiteSpace(dto.CustomerAddress) || string.IsNullOrWhiteSpace(dto.CustomerEmail))
            throw new InvalidOperationException("Thiếu thông tin giao hàng.");
        if (!System.Text.RegularExpressions.Regex.IsMatch(dto.CustomerPhone.Trim(), @"^[0-9]{10,11}$"))
            throw new InvalidOperationException("Số điện thoại không hợp lệ.");
        var payment = dto.PaymentMethod?.Trim().ToUpperInvariant();
        if (payment is not ("COD" or "ATM")) throw new InvalidOperationException("Phương thức thanh toán không hợp lệ.");
        if (!string.IsNullOrEmpty(dto.ShippingProvider) && dto.ShippingProvider != "mock")
            throw new InvalidOperationException("Chỉ hỗ trợ giao hàng nội bộ.");
        if (!string.IsNullOrEmpty(dto.ShippingServiceCode) && dto.ShippingServiceCode != "standard")
            throw new InvalidOperationException("Dịch vụ giao hàng không hợp lệ.");
        await using var tx = await db.Database.BeginTransactionAsync(System.Data.IsolationLevel.Serializable);
        var cartItems = await db.CartItems
            .Include(c => c.Product)
            .Where(c => c.UserId == userId)
            .ToListAsync();

        if (cartItems.Count == 0)
            throw new InvalidOperationException("Giỏ hàng trống");

        if (cartItems.Any(c => c.Product.Gender != "Tre em" || c.Product.Status != "active"))
            throw new InvalidOperationException("Giỏ hàng chứa sản phẩm không còn kinh doanh. Vui lòng xóa sản phẩm đó trước khi đặt hàng.");

        if (cartItems.Any(c => c.Quantity <= 0)) throw new InvalidOperationException("Số lượng trong giỏ không hợp lệ.");
        if (cartItems.GroupBy(c => c.ProductId).Any(g => g.Sum(c => (long)c.Quantity) > g.First().Product.Stock))
            throw new InvalidOperationException("Số lượng sản phẩm vượt tồn kho.");
        var subtotal = cartItems.Sum(c => c.Product.Price * c.Quantity);
        decimal discount = 0;

        if (!string.IsNullOrEmpty(dto.CouponCode))
        {
            var couponResult = await couponService.ValidateAsync(new CouponValidateDTO
            {
                Code = dto.CouponCode,
                OrderAmount = subtotal
            });
            if (!couponResult.IsValid) throw new InvalidOperationException(couponResult.Message ?? "Mã giảm giá không hợp lệ.");
            discount = Math.Clamp(Math.Round(couponResult.DiscountAmount, 0), 0m, subtotal);
        }

        var totalDiscount = discount;
        var shippingFee = MockShippingProvider.FlatFee;
        var total = subtotal - totalDiscount + shippingFee;
        if (total < 0) total = 0;

        var orderCode = $"KS-{DateTime.UtcNow:yyyyMMdd}-{Guid.NewGuid().ToString()[..6].ToUpper()}";

        var order = new Order
        {
            OrderCode = orderCode,
            UserId = userId,
            CustomerName = dto.CustomerName,
            CustomerPhone = dto.CustomerPhone,
            CustomerEmail = dto.CustomerEmail,
            CustomerAddress = dto.CustomerAddress,
            Subtotal = subtotal,
            ShippingFee = shippingFee,
            Discount = totalDiscount,
            Total = total,
            CouponCode = dto.CouponCode,
            PaymentMethod = payment!,
            Note = dto.Note,
            ShippingProvider = "mock",
            // Đơn ATM/VietQR: 15 phút để khách chuyển khoản, hết giờ tự hủy.
            // Đơn COD: PaymentExpiresAt = null (không cần thanh toán trước).
            PaymentExpiresAt = string.Equals(dto.PaymentMethod, "ATM", StringComparison.OrdinalIgnoreCase)
                ? DateTime.UtcNow.AddMinutes(15)
                : null,
            ShippingServiceCode = "standard",
            LeadTimeHours = MockShippingProvider.StandardLeadTimeHours,
            Items = cartItems.Select(c => new OrderItem
            {
                ProductId = c.ProductId,
                ProductName = c.Product.Name,
                ProductImage = c.Product.Image,
                Price = c.Product.Price,
                Size = c.Size,
                Color = c.Color,
                Quantity = c.Quantity
            }).ToList()
        };

        db.Orders.Add(order);

        // Trừ stock thật + giải phóng phần Reserved trên variant (đã được giữ lúc add to cart)
        var variantKeys = cartItems
            .Select(c => new { c.ProductId, c.Size, c.Color })
            .Distinct()
            .ToList();
        var productIdsForVariant = variantKeys.Select(k => k.ProductId).Distinct().ToList();
        var variants = await db.VariantStocks
            .Where(v => productIdsForVariant.Contains(v.ProductId))
            .ToListAsync();

        foreach (var group in cartItems.GroupBy(c => new { c.ProductId, c.Size, c.Color }))
        {
            var variant = variants.FirstOrDefault(v => v.ProductId == group.Key.ProductId && v.Size == group.Key.Size && v.Color == group.Key.Color);
            if ((variant is null && variants.Any(v => v.ProductId == group.Key.ProductId)) ||
                (variant is not null && group.Sum(c => (long)c.Quantity) > variant.Stock))
                throw new InvalidOperationException("Size, màu hoặc tồn kho không còn hợp lệ.");
        }

        foreach (var item in cartItems)
        {
            item.Product.Stock -= item.Quantity;
            item.Product.SoldCount += item.Quantity;
            if (item.Product.Stock <= 0)
                item.Product.Status = "out-of-stock";

            // Variant: trừ Stock thật, trả Reserved (đã giữ trước đó)
            var v = variants.FirstOrDefault(x =>
                x.ProductId == item.ProductId && x.Size == item.Size && x.Color == item.Color);
            if (v != null)
            {
                v.Stock = Math.Max(0, v.Stock - item.Quantity);
                v.Reserved = Math.Max(0, v.Reserved - item.Quantity);
                v.SoldCount += item.Quantity;
                v.UpdatedAt = DateTime.UtcNow;
            }
        }

        db.CartItems.RemoveRange(cartItems);

        if (!string.IsNullOrEmpty(dto.CouponCode))
        {
            var coupon = await db.Coupons.FirstOrDefaultAsync(c => c.Code == dto.CouponCode);
            if (coupon is not null) coupon.UsedCount++;
        }

        await db.SaveChangesAsync();
        await tx.CommitAsync();

        // Lưu lịch sử "đã đặt hàng"
        await shippingService.AppendHistoryAsync(order.Id, "order_placed",
            $"Đơn hàng {order.OrderCode} đã được tạo", "Hệ thống KidStyle");

        // COD → tạo vận đơn ngay; ATM/online → đợi xác nhận thanh toán
        if (string.Equals(order.PaymentMethod, "COD", StringComparison.OrdinalIgnoreCase))
        {
            try
            {
                await shippingService.CreateShippingOrderAsync(
                    order.Id,
                    order.ShippingProvider ?? "mock",
                    order.ShippingServiceCode ?? "standard");
            }
            catch
            {
                // Không chặn luồng tạo đơn nếu shipping fail
            }
        }

        // Email xác nhận đơn — fire and forget, không chặn flow
        var frontendUrl = (config["Frontend:BaseUrl"] ?? "http://localhost:5173").TrimEnd('/');
        var trackingUrl = $"{frontendUrl}/orders";
        _ = emailService.SendAsync(order.CustomerEmail,
            $"[KidStyle] Xác nhận đơn hàng {order.OrderCode}",
            EmailMessageBuilder.OrderConfirmation(
                order.CustomerName,
                order.OrderCode,
                order.Total,
                order.PaymentMethod,
                trackingUrl));

        return MapToDTO(order);
    }

    public async Task<List<OrderDTO>> GetOrdersByUserAsync(int userId)
    {
        var orders = await db.Orders
            .Where(o => o.UserId == userId)
            .Include(o => o.Items)
            .OrderByDescending(o => o.CreatedAt)
            .ToListAsync();

        // Lấy tất cả review (orderId, productId) của user trong 1 query
        var orderIds = orders.Select(o => o.Id).ToList();
        var reviewedSet = await db.Reviews
            .Where(r => r.UserId == userId && orderIds.Contains(r.OrderId))
            .Select(r => new { r.OrderId, r.ProductId })
            .ToListAsync();
        var reviewedKeys = reviewedSet
            .Select(x => $"{x.OrderId}:{x.ProductId}")
            .ToHashSet();

        return orders.Select(o => MapToDTO(o, reviewedKeys)).ToList();
    }

    public async Task<OrderDTO?> GetOrderByIdAsync(int userId, int orderId)
    {
        var order = await db.Orders
            .Include(o => o.Items)
            .FirstOrDefaultAsync(o => o.Id == orderId && o.UserId == userId);
        if (order is null) return null;

        var reviewedSet = await db.Reviews
            .Where(r => r.UserId == userId && r.OrderId == orderId)
            .Select(r => r.ProductId)
            .ToListAsync();
        var reviewedKeys = reviewedSet
            .Select(pid => $"{orderId}:{pid}")
            .ToHashSet();

        return MapToDTO(order, reviewedKeys);
    }

    public async Task<bool> CancelOrderAsync(int userId, int orderId)
    {
        var order = await db.Orders
            .Include(o => o.Items)
            .FirstOrDefaultAsync(o => o.Id == orderId && o.UserId == userId);

        if (order is null) return false;

        // Cho phép hủy khi đơn còn trong giai đoạn chờ xử lý hoặc shipper CHƯA lấy hàng.
        // Một khi đã "picked" (shipper đã lấy hàng từ shop) thì không cho hủy nữa.
        var canCancel = order.Status is "pending" or "confirmed"
                        && order.ShippingStatus is null or "ready_to_pick" or "picking";
        if (!canCancel) return false;

        order.Status = "cancelled";
        order.ShippingStatus = "cancelled";
        order.UpdatedAt = DateTime.UtcNow;

        // Hoàn kho cả 2 cấp (product + variant) — fix BUG #1
        await InventoryRestoreHelper.RestoreStockAsync(db, order.Items);

        // Hoàn lại lượt dùng coupon nếu đơn có áp mã
        await RestoreCouponUsageAsync(order.CouponCode);

        await db.SaveChangesAsync();
        await shippingService.AppendHistoryAsync(order.Id, "cancelled",
            "Khách hàng đã hủy đơn", null);
        return true;
    }

    /// <summary>
    /// Hoàn lại 1 lượt dùng coupon khi đơn bị huỷ (fix BUG #2).
    /// Không cho UsedCount âm.
    /// </summary>
    private async Task RestoreCouponUsageAsync(string? couponCode)
    {
        if (string.IsNullOrEmpty(couponCode)) return;
        var coupon = await db.Coupons.FirstOrDefaultAsync(c => c.Code == couponCode);
        if (coupon is not null && coupon.UsedCount > 0)
            coupon.UsedCount--;
    }

    private static OrderDTO MapToDTO(Order o) => MapToDTO(o, null);

    private static OrderDTO MapToDTO(Order o, HashSet<string>? reviewedKeys) => new()
    {
        Id = o.Id,
        OrderCode = o.OrderCode,
        CustomerName = o.CustomerName,
        CustomerPhone = o.CustomerPhone,
        CustomerEmail = o.CustomerEmail,
        CustomerAddress = o.CustomerAddress,
        Subtotal = o.Subtotal,
        ShippingFee = o.ShippingFee,
        Discount = o.Discount,
        Total = o.Total,
        CouponCode = o.CouponCode,
        PaymentMethod = o.PaymentMethod,
        Status = o.Status,
        Note = o.Note,
        CreatedAt = o.CreatedAt,
        TrackingCode = o.TrackingCode,
        TrackingUrl = o.TrackingUrl,
        ShippingStatus = o.ShippingStatus,
        ShippingProvider = o.ShippingProvider,
        ShippingServiceCode = o.ShippingServiceCode,
        LeadTimeHours = o.LeadTimeHours,
        Items = o.Items.Select(i => new OrderDetailDTO
        {
            ProductId = i.ProductId,
            ProductName = i.ProductName,
            ProductImage = i.ProductImage,
            Price = i.Price,
            Size = i.Size,
            Color = i.Color,
            Quantity = i.Quantity,
            HasReviewed = reviewedKeys != null && reviewedKeys.Contains($"{o.Id}:{i.ProductId}"),
        }).ToList()
    };
}
// v1.3: Tich hop IShippingService — luu phi/provider, tao van don khi COD
