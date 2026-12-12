using API.Customer.DTOs;

namespace API.Customer.Services.Shipping;

/// <summary>One local QA delivery option; no carrier integration.</summary>
public class MockShippingProvider : IShippingProvider
{
    public const decimal FlatFee = 30000m;
    public const int StandardLeadTimeHours = 72;
    public string Code => "mock";
    public string DisplayName => "KidStyle (Giao nội bộ)";
    public bool Enabled => true;
    public Task<List<ShippingQuoteOptionDTO>> CalculateFeeAsync(ShippingQuoteRequestDTO req)
        => Task.FromResult(new List<ShippingQuoteOptionDTO>
        {
            new() { Provider = Code, ServiceCode = "standard", ServiceName = "Giao hàng tiêu chuẩn",
                Fee = FlatFee, InsuranceFee = 0, LeadTimeHours = StandardLeadTimeHours, DeliveryType = "road" }
        });
}
