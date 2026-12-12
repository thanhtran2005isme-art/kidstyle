using API.Customer.DTOs;
using API.Customer.Models;
using API.Customer.Services;
using Xunit;

namespace API.Customer.Tests;

public sealed class KidStyleCatalogTests
{
    private static Product NewProduct(string gender, string slug, string status = "active", string age = "3-5 tuổi", string category = "Ao", string subcategory = "Áo bé trai") => new()
    {
        Name = slug, Gender = gender, Slug = slug, Sku = slug, Status = status,
        AgeGroup = age, Category = category, Subcategory = subcategory, Price = 100000,
        Stock = 10, IsNew = true, IsBestSeller = true, IsSale = true,
    };

    [Fact]
    public async Task PublicCatalog_ExcludesAdultAndDraftBeforePagination()
    {
        using var test = new TestDb();
        var child = NewProduct("Tre em", "child");
        test.Context.Products.AddRange(child, NewProduct("Nam", "adult-men"),
            NewProduct("Nu", "adult-women"), NewProduct("Unisex", "adult-unisex"),
            NewProduct("Tre em", "draft", "draft"));
        await test.Context.SaveChangesAsync();
        var service = new ProductService(test.Context);

        var result = await service.GetAllAsync(new ProductFilterDTO { PageSize = 1 });
        Assert.Equal(1, result.TotalCount);
        Assert.Equal(child.Id, Assert.Single(result.Items).Id);
        Assert.Equal(child.Id, Assert.Single(await service.GetNewArrivalsAsync()).Id);
        Assert.Equal(child.Id, Assert.Single(await service.GetBestSellersAsync()).Id);
        Assert.Empty((await service.GetAllAsync(new ProductFilterDTO { Gender = "Nam" })).Items);
        Assert.Equal(child.Id, Assert.Single((await service.GetAllAsync(new ProductFilterDTO { Gender = "Trẻ em" })).Items).Id);
    }

    [Fact]
    public async Task PublicDetailsAndRelated_CannotExposeAdultProducts()
    {
        using var test = new TestDb();
        var child = NewProduct("Tre em", "child");
        var related = NewProduct("Tre em", "related");
        var adult = NewProduct("Nam", "adult");
        test.Context.Products.AddRange(child, related, adult);
        await test.Context.SaveChangesAsync();
        var service = new ProductService(test.Context);

        Assert.Null(await service.GetByIdAsync(adult.Id));
        Assert.Null(await service.GetBySlugAsync("adult"));
        Assert.Empty(await service.GetRelatedAsync(adult.Id));
        Assert.NotNull(await service.GetByIdAsync(child.Id));
        Assert.Equal(related.Id, Assert.Single(await service.GetRelatedAsync(child.Id)).Id);
    }

    [Fact]
    public async Task PublicCatalog_FiltersAgeAndSubcategoryAndReturnsAge()
    {
        using var test = new TestDb();
        var child = NewProduct("Tre em", "child");
        test.Context.Products.AddRange(child, NewProduct("Tre em", "older", age: "6-8 tuổi"),
            NewProduct("Tre em", "other", subcategory: "Áo bé gái"));
        await test.Context.SaveChangesAsync();
        var service = new ProductService(test.Context);

        var result = await service.GetAllAsync(new ProductFilterDTO { AgeGroup = "3-5 tuổi", Category = "Áo bé trai" });
        Assert.Equal(1, result.TotalCount);
        var item = Assert.Single(result.Items);
        Assert.Equal(child.Id, item.Id);
        Assert.Equal("3-5 tuổi", item.AgeGroup);
    }
}
