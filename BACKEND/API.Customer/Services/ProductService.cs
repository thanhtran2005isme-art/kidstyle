using System.Text.Json;
using API.Customer.Data;
using API.Customer.DTOs;
using API.Customer.Models;
using Microsoft.EntityFrameworkCore;

namespace API.Customer.Services;

public class ProductService(CustomerDbContext db) : IProductService
{
    public async Task<PagedResult<ProductDTO>> GetAllAsync(ProductFilterDTO filter)
    {
        var query = db.Products.Where(p => p.Status == "active" && p.Gender == "Tre em").AsQueryable();

        if (!string.IsNullOrEmpty(filter.Category))
            query = query.Where(p => p.Category == filter.Category || p.Subcategory == filter.Category);

        if (!string.IsNullOrWhiteSpace(filter.Gender) &&
            filter.Gender.Trim().ToLowerInvariant() is not ("tre em" or "trẻ em" or "treem" or "kids"))
            query = query.Where(p => false);

        if (!string.IsNullOrWhiteSpace(filter.Subcategory))
            query = query.Where(p => p.Subcategory == filter.Subcategory);

        if (!string.IsNullOrWhiteSpace(filter.AgeGroup))
            query = query.Where(p => p.AgeGroup == filter.AgeGroup);

        if (!string.IsNullOrEmpty(filter.Search))
            query = query.Where(p => p.Name.Contains(filter.Search) || p.Description.Contains(filter.Search));

        if (filter.MinPrice.HasValue)
            query = query.Where(p => p.Price >= filter.MinPrice.Value);

        if (filter.MaxPrice.HasValue)
            query = query.Where(p => p.Price <= filter.MaxPrice.Value);

        if (filter.IsNew == true)
            query = query.Where(p => p.IsNew);

        if (filter.IsSale == true)
            query = query.Where(p => p.IsSale);

        if (filter.IsBestSeller == true)
            query = query.Where(p => p.IsBestSeller);

        var sizes = ParseFilterValues(filter.Sizes);
        var colors = ParseFilterValues(filter.Colors);
        if (sizes.Length > 0 || colors.Length > 0)
        {
            // OR within one filter, AND across filters on the same available variant.
            query = query.Where(p => db.VariantStocks.Any(v => v.ProductId == p.Id &&
                v.Stock > v.Reserved &&
                (sizes.Length == 0 || sizes.Contains(v.Size)) &&
                (colors.Length == 0 || colors.Contains(v.Color))));
        }

        if (filter.MinRating.HasValue)
            query = query.Where(p => p.Rating >= filter.MinRating.Value);

        query = filter.SortBy switch
        {
            "price-asc" => query.OrderBy(p => p.Price),
            "price-desc" => query.OrderByDescending(p => p.Price),
            "newest" => query.OrderByDescending(p => p.CreatedAt),
            "bestseller" => query.OrderByDescending(p => p.SoldCount),
            "rating" => query.OrderByDescending(p => p.Rating),
            _ => query.OrderByDescending(p => p.Id)
        };

        query = ((IOrderedQueryable<Product>)query).ThenBy(p => p.Id);
        var totalCount = await query.CountAsync();
        var items = await query
            .Skip((filter.Page - 1) * filter.PageSize)
            .Take(filter.PageSize)
            .Select(p => MapToDTO(p))
            .ToListAsync();

        return new PagedResult<ProductDTO>
        {
            Items = items,
            TotalCount = totalCount,
            Page = filter.Page,
            PageSize = filter.PageSize
        };
    }

    public async Task<ProductDetailDTO?> GetByIdAsync(int id)
    {
        var product = await db.Products
            .Include(p => p.Reviews.Where(r => r.Status == "approved"))
            .FirstOrDefaultAsync(p => p.Id == id && (p.Status == "active" || p.Status == "out-of-stock") && p.Gender == "Tre em");

        return product is null ? null : MapToDetailDTO(product);
    }

    public async Task<ProductDetailDTO?> GetBySlugAsync(string slug)
    {
        var product = await db.Products
            .Include(p => p.Reviews.Where(r => r.Status == "approved"))
            .FirstOrDefaultAsync(p => p.Slug == slug && (p.Status == "active" || p.Status == "out-of-stock") && p.Gender == "Tre em");

        return product is null ? null : MapToDetailDTO(product);
    }

    public async Task<List<ProductDTO>> GetNewArrivalsAsync(int count = 8)
    {
        return await db.Products
            .Where(p => p.Status == "active" && p.Gender == "Tre em" && p.IsNew)
            .OrderByDescending(p => p.CreatedAt)
            .Take(count)
            .Select(p => MapToDTO(p))
            .ToListAsync();
    }

    public async Task<List<ProductDTO>> GetBestSellersAsync(int count = 8)
    {
        return await db.Products
            .Where(p => p.Status == "active" && p.Gender == "Tre em" && p.IsBestSeller)
            .OrderByDescending(p => p.SoldCount)
            .Take(count)
            .Select(p => MapToDTO(p))
            .ToListAsync();
    }

    public async Task<List<ProductDTO>> GetSaleProductsAsync(int count = 8)
    {
        return await db.Products
            .Where(p => p.Status == "active" && p.Gender == "Tre em" && p.IsSale)
            .OrderByDescending(p => p.OldPrice - p.Price)
            .Take(count)
            .Select(p => MapToDTO(p))
            .ToListAsync();
    }

    public async Task<List<ProductDTO>> GetRelatedAsync(int productId, int count = 4)
    {
        var product = await db.Products.FirstOrDefaultAsync(p => p.Id == productId && p.Status == "active" && p.Gender == "Tre em");
        if (product is null) return [];

        return await db.Products
            .Where(p => p.Status == "active" && p.Gender == "Tre em" && p.Id != productId && p.Category == product.Category)
            .OrderByDescending(p => p.SoldCount)
            .Take(count)
            .Select(p => MapToDTO(p))
            .ToListAsync();
    }

    private static ProductDTO MapToDTO(Product p) => new()
    {
        Id = p.Id,
        Name = p.Name,
        Category = p.Category,
        Subcategory = p.Subcategory,
        AgeGroup = p.AgeGroup,
        Gender = p.Gender,
        Price = p.Price,
        OldPrice = p.OldPrice,
        Stock = p.Stock,
        Status = p.Status,
        Image = p.Image,
        ShortDescription = p.ShortDescription,
        Sku = p.Sku,
        Slug = p.Slug,
        IsNew = p.IsNew,
        IsSale = p.IsSale,
        IsBestSeller = p.IsBestSeller,
        Rating = p.Rating,
        SoldCount = p.SoldCount,
        Colors = Deserialize<List<string>>(p.Colors) ?? [],
        Sizes = Deserialize<List<string>>(p.Sizes) ?? []
    };

    private static ProductDetailDTO MapToDetailDTO(Product p) => new()
    {
        Id = p.Id,
        Name = p.Name,
        Category = p.Category,
        Subcategory = p.Subcategory,
        Style = p.Style,
        AgeGroup = p.AgeGroup,
        Gender = p.Gender,
        Price = p.Price,
        OldPrice = p.OldPrice,
        Stock = p.Stock,
        Status = p.Status,
        Image = p.Image,
        Images = Deserialize<List<string>>(p.Images) ?? [],
        ShortDescription = p.ShortDescription,
        Description = p.Description,
        Sku = p.Sku,
        Slug = p.Slug,
        Menu = p.Menu,

        Specs = p.Specs,
        IsNew = p.IsNew,
        IsSale = p.IsSale,
        IsBestSeller = p.IsBestSeller,
        Rating = p.Rating,
        SoldCount = p.SoldCount,
        Colors = Deserialize<List<string>>(p.Colors) ?? [],
        Sizes = Deserialize<List<string>>(p.Sizes) ?? [],
        Variants = Deserialize<List<ProductVariantDTO>>(p.Variants) ?? [],
        Reviews = p.Reviews.Select(r => new ReviewDTO
        {
            Id = r.Id,
            ProductId = r.ProductId,
            CustomerName = r.CustomerName,
            Rating = r.Rating,
            Comment = r.Comment,
            CreatedAt = r.CreatedAt
        }).ToList(),
        CreatedAt = p.CreatedAt
    };

    private static string[] ParseFilterValues(string? value) =>
        (value ?? string.Empty).Split(',', StringSplitOptions.TrimEntries | StringSplitOptions.RemoveEmptyEntries)
            .Distinct().ToArray();

    private static T? Deserialize<T>(string? json)
    {
        if (string.IsNullOrEmpty(json)) return default;
        try { return JsonSerializer.Deserialize<T>(json); }
        catch { return default; }
    }
}
// v1.1: Them GetById, GetBySlug
// v1.2: Them GetNewArrivals, GetBestSellers, GetSaleProducts, GetRelated
// v1.3: Them JSON deserialization an toan cho Colors, Sizes, Variants
