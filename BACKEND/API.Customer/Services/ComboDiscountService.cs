using API.Customer.Data;
using API.Customer.DTOs;
using API.Customer.Models;
using Microsoft.EntityFrameworkCore;

namespace API.Customer.Services;

/// <summary>
/// Quy tắc combo: giỏ hàng có ≥2 sản phẩm KHÁC NHAU cùng danh mục (Category)
/// → giảm thêm <see cref="ComboPercent"/>% trên tổng giá trị các sản phẩm thuộc danh mục đó.
/// Đây là rule "Mua kèm giảm thêm" thật sự — kiểm tra & tính ở backend.
/// </summary>
public interface IComboDiscountService
{
    Task<ComboDiscountResultDTO> EvaluateAsync(int userId);
    Task<ComboDiscountResultDTO> EvaluateForItemsAsync(IEnumerable<CartItem> items);
}

// Compatibility response for old clients; only explicit coupon discounts remain.
public class ComboDiscountService : IComboDiscountService
{
    public Task<ComboDiscountResultDTO> EvaluateAsync(int userId)
        => Task.FromResult(new ComboDiscountResultDTO { Eligible = false });
    public Task<ComboDiscountResultDTO> EvaluateForItemsAsync(IEnumerable<CartItem> items)
        => Task.FromResult(new ComboDiscountResultDTO { Eligible = false });
}
