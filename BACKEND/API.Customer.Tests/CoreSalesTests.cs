using API.Customer.DTOs;
using API.Customer.Models;
using API.Customer.Services;
using API.Customer.Services.Email;
using API.Customer.Services.Shipping;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.Logging.Abstractions;
using Microsoft.EntityFrameworkCore;
using Xunit;

namespace API.Customer.Tests;

public sealed class CoreSalesTests
{
    private static async Task<(Product Product, VariantStock Variant)> Seed(TestDb t, int stock = 5)
    {
        var product = new Product { Name = "Áo QA", Slug = "qa-shirt", Sku = "QA-001", Category = "Bé trai",
            Gender = "Tre em", Status = "active", Stock = stock, Price = 100000 };
        t.Context.Products.Add(product);
        await t.Context.SaveChangesAsync();
        var variant = new VariantStock { ProductId = product.Id, Size = "110", Color = "Trắng", Stock = stock };
        t.Context.VariantStocks.Add(variant);
        t.Context.Users.Add(new User { Id = 1, Name = "QA Customer", Email = "qa@kidstyle.test" });
        await t.Context.SaveChangesAsync();
        return (product, variant);
    }

    private static AddToCartDTO Cart(Product p, int quantity = 1, string size = "110")
        => new() { ProductId = p.Id, Size = size, Color = "Trắng", Quantity = quantity };

    private static CreateOrderDTO Order(string? coupon = null) => new()
    {
        CustomerName = "QA Customer", CustomerPhone = "0000000001", CustomerAddress = "Địa chỉ QA",
        CustomerEmail = "qa@kidstyle.test", PaymentMethod = "COD", ShippingProvider = "mock",
        ShippingServiceCode = "standard", ShippingFee = 0, CouponCode = coupon
    };

    private static OrderService Orders(TestDb t)
    {
        var config = new ConfigurationBuilder().Build();
        var shipping = new ShippingService(t.Context, new[] { new MockShippingProvider() }, config, NullLogger<ShippingService>.Instance);
        return new OrderService(t.Context, new CouponService(t.Context), shipping, new NoEmail(), config);
    }

    private sealed class NoEmail : IEmailService
    {
        public Task SendAsync(string toEmail, string subject, string htmlBody, CancellationToken ct = default)
            => Task.CompletedTask;
    }

    [Theory]
    [InlineData(0)]
    [InlineData(-1)]
    public async Task Cart_RejectsNonpositiveQuantity(int quantity)
    {
        using var t = new TestDb();
        var (p, v) = await Seed(t);
        await Assert.ThrowsAsync<InvalidOperationException>(() => new CartService(t.Context).AddToCartAsync(1, Cart(p, quantity)));
        Assert.Empty(t.Context.CartItems);
        Assert.Equal(0, v.Reserved);
    }

    [Fact]
    public async Task Cart_RejectsUnknownVariantAndExcessStock()
    {
        using var t = new TestDb();
        var (p, v) = await Seed(t);
        var cart = new CartService(t.Context);
        await Assert.ThrowsAsync<InvalidOperationException>(() => cart.AddToCartAsync(1, Cart(p, 1, "999")));
        await Assert.ThrowsAsync<InvalidOperationException>(() => cart.AddToCartAsync(1, Cart(p, 6)));
        Assert.Empty(t.Context.CartItems);
        Assert.Equal(0, v.Reserved);
    }

    [Fact]
    public async Task Cart_AddUpdateRemove_ReleasesReservation()
    {
        using var t = new TestDb();
        var (p, v) = await Seed(t);
        var cart = new CartService(t.Context);
        var item = await cart.AddToCartAsync(1, Cart(p, 2));
        Assert.Equal(2, v.Reserved);
        Assert.Equal(3, (await cart.UpdateQuantityAsync(1, item.Id, 3))!.Quantity);
        Assert.Equal(3, v.Reserved);
        await Assert.ThrowsAsync<InvalidOperationException>(() => cart.UpdateQuantityAsync(1, item.Id, 6));
        Assert.True(await cart.RemoveFromCartAsync(1, item.Id));
        Assert.Equal(0, v.Reserved);
        Assert.Equal(5, p.Stock);
    }

    [Fact]
    public async Task Checkout_AppliesCouponAndServerShipping_CancelRestoresStock()
    {
        using var t = new TestDb();
        var (p, v) = await Seed(t);
        var coupon = new Coupon { Code = "QA10", Type = "percent", Value = 10, UsageLimit = 2,
            StartDate = DateTime.UtcNow.AddDays(-1), EndDate = DateTime.UtcNow.AddDays(1) };
        t.Context.Coupons.Add(coupon);
        await t.Context.SaveChangesAsync();
        await new CartService(t.Context).AddToCartAsync(1, Cart(p, 2));
        var service = Orders(t);
        var order = await service.CreateOrderAsync(1, Order("QA10"));
        Assert.Equal(200000m, order.Subtotal);
        Assert.Equal(20000m, order.Discount);
        Assert.Equal(MockShippingProvider.FlatFee, order.ShippingFee);
        Assert.Equal(210000m, order.Total);
        Assert.Equal(3, p.Stock);
        Assert.Equal(3, v.Stock);
        Assert.Equal(0, v.Reserved);
        Assert.Equal(1, coupon.UsedCount);
        Assert.Empty(t.Context.CartItems);
        Assert.NotNull(await service.GetOrderByIdAsync(1, order.Id));
        Assert.Null(await service.GetOrderByIdAsync(999, order.Id));
        Assert.True(await service.CancelOrderAsync(1, order.Id));
        Assert.False(await service.CancelOrderAsync(1, order.Id));
        Assert.Equal(5, p.Stock);
        Assert.Equal(5, v.Stock);
        Assert.Equal(0, coupon.UsedCount);
    }

    [Fact]
    public async Task Checkout_RejectsInvalidCouponWithoutCreatingOrder()
    {
        using var t = new TestDb();
        var (p, v) = await Seed(t);
        await new CartService(t.Context).AddToCartAsync(1, Cart(p, 2));
        await Assert.ThrowsAsync<InvalidOperationException>(() => Orders(t).CreateOrderAsync(1, Order("MISSING")));
        Assert.Empty(t.Context.Orders);
        Assert.Single(t.Context.CartItems);
        Assert.Equal(5, p.Stock);
        Assert.Equal(2, v.Reserved);
    }
}
