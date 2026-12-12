using API.Customer.Data;
using API.Customer.Services;
using API.Customer.Services.Shipping;
using DbHelper;
using Shared.Authorization;
using Shared.Extensions;

var builder = WebApplication.CreateBuilder(args);

builder.Services.AddMySqlDb<CustomerDbContext>(builder.Configuration);
builder.Services.AddJwtAuthentication(builder.Configuration);

// Preserve permission-based authorization for retained APIs.
builder.Services.AddPermissionAuthorization();

builder.Services.AddCors(options =>
{
    options.AddPolicy("AllowFrontend", policy =>
    {
        policy.WithOrigins(
                "http://localhost:5173",
                "http://localhost:5174",
                "http://localhost:3000",
                "http://127.0.0.1:5173"
            )
            .AllowAnyHeader()
            .AllowAnyMethod()
            .AllowCredentials();
    });
});

builder.Services.AddScoped<IProductService, ProductService>();
builder.Services.AddScoped<ISearchService, SearchService>();

builder.Services.AddScoped<ICartService, CartService>();
builder.Services.AddScoped<IComboDiscountService, ComboDiscountService>();
builder.Services.AddScoped<API.Customer.Services.Email.IEmailService, API.Customer.Services.Email.SmtpEmailService>();
builder.Services.AddScoped<IOrderService, OrderService>();
builder.Services.AddScoped<IWishlistService, WishlistService>();
builder.Services.AddScoped<IReviewService, ReviewService>();
builder.Services.AddScoped<IAddressService, AddressService>();
builder.Services.AddScoped<ICouponService, CouponService>();

// Single-store internal shipping only.
builder.Services.AddSingleton<IShippingConfigService, ShippingConfigService>();
builder.Services.AddScoped<IShippingProvider, MockShippingProvider>();
builder.Services.AddScoped<IShippingService, ShippingService>();

// The core store uses manual order processing. Automatic shipping is an opt-in demo only.
if (builder.Configuration.GetValue<bool>("Shipping:Simulator:Enabled"))
    builder.Services.AddHostedService<ShippingStatusSimulator>();
builder.Services.AddHostedService<API.Customer.Services.PaymentExpirySweeper>();
builder.Services.AddHostedService<API.Customer.Services.CartReservationSweeper>();

builder.Services.AddControllers();
builder.Services.AddOpenApi();

var app = builder.Build();

if (app.Environment.IsDevelopment())
{
    app.MapOpenApi();
}

app.UseStaticFiles();
app.UseCors("AllowFrontend");
app.UseRequestLogging();
app.UseGlobalExceptionHandler();

app.UseAuthentication();
app.UseAuthorization();

app.MapControllers();

app.Logger.LogInformation("KidStyle: internal delivery only; chat and image AI disabled.");

app.Run();
