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

    [Fact]
    public async Task Catalog_FiltersExactAvailableVariantBeforePaging()
    {
        using var test = new TestDb();
        var a = NewProduct("Tre em", "match");
        var b = NewProduct("Tre em", "different-pair");
        var c = NewProduct("Tre em", "reserved");
        var d = NewProduct("Nam", "adult");
        var e = NewProduct("Tre em", "shoe", category: "Giày dép");
        test.Context.Products.AddRange(a,b,c,d,e);
        await test.Context.SaveChangesAsync();
        test.Context.VariantStocks.AddRange(
            new VariantStock { ProductId=a.Id, Size="56", Color="Đen", Stock=4 },
            new VariantStock { ProductId=b.Id, Size="56", Color="Trắng", Stock=4 },
            new VariantStock { ProductId=b.Id, Size="156", Color="Đen", Stock=4 },
            new VariantStock { ProductId=c.Id, Size="56", Color="Đen", Stock=4, Reserved=4 },
            new VariantStock { ProductId=d.Id, Size="56", Color="Đen", Stock=4 },
            new VariantStock { ProductId=e.Id, Size="29", Color="Đen", Stock=1 });
        await test.Context.SaveChangesAsync();
        var service = new ProductService(test.Context);
        var result = await service.GetAllAsync(new ProductFilterDTO { Sizes="56", Colors="Đen", PageSize=1 });
        Assert.Equal(1, result.TotalCount);
        Assert.Equal(a.Id, Assert.Single(result.Items).Id);
        Assert.Equal(2, (await service.GetAllAsync(new ProductFilterDTO { Sizes="56" })).TotalCount);
        Assert.Equal(3, (await service.GetAllAsync(new ProductFilterDTO { Colors="Đen" })).TotalCount);
        Assert.Equal(3, (await service.GetAllAsync(new ProductFilterDTO { Sizes="56,29" })).TotalCount);
        Assert.Equal(e.Id, Assert.Single((await service.GetAllAsync(new ProductFilterDTO { Sizes="29" })).Items).Id);
        Assert.Empty((await service.GetAllAsync(new ProductFilterDTO { Sizes="999" })).Items);
        Assert.Empty((await service.GetAllAsync(new ProductFilterDTO { MinRating=4 })).Items);
    }
}
