using System.Text;
using API.Customer.Data;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace API.Customer.Controllers;

/// <summary>
/// Sitemap động cho SEO - liệt kê sản phẩm trẻ em còn active.
/// Truy cập tại GET /sitemap.xml. Cache 1 giờ.
/// </summary>
[ApiController]
public class SitemapController(CustomerDbContext db) : ControllerBase
{
    [HttpGet("/sitemap.xml")]
    [ResponseCache(Duration = 3600, Location = ResponseCacheLocation.Any)]
    public async Task<IActionResult> Get()
    {
        var baseUrl = $"{Request.Scheme}://{Request.Host}".TrimEnd('/');

        var products = await db.Products
            .Where(p => p.Status == "active" && p.Gender == "Tre em")
            .Select(p => new { p.Id, p.Slug, p.UpdatedAt, p.CreatedAt })
            .ToListAsync();

        var sb = new StringBuilder();
        sb.AppendLine("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        sb.AppendLine("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">");

        // Static pages
        var staticUrls = new[]
        {
            ("/", 1.0, "daily"),
            ("/products", 0.9, "daily"),
        };
        foreach (var (path, prio, freq) in staticUrls)
        {
            sb.Append("<url><loc>").Append(baseUrl).Append(path).Append("</loc>")
              .Append("<changefreq>").Append(freq).Append("</changefreq>")
              .Append("<priority>").Append(prio.ToString("0.0", System.Globalization.CultureInfo.InvariantCulture)).Append("</priority>")
              .AppendLine("</url>");
        }

        // Products
        foreach (var p in products)
        {
            var loc = $"{baseUrl}/product/{p.Id}";
            var lastmod = (p.UpdatedAt ?? p.CreatedAt).ToString("yyyy-MM-dd");
            sb.Append("<url><loc>").Append(loc).Append("</loc>")
              .Append("<lastmod>").Append(lastmod).Append("</lastmod>")
              .Append("<changefreq>weekly</changefreq><priority>0.6</priority>")
              .AppendLine("</url>");
        }

        sb.AppendLine("</urlset>");
        return Content(sb.ToString(), "application/xml", Encoding.UTF8);
    }

    [HttpGet("/robots.txt")]
    public IActionResult Robots()
    {
        var baseUrl = $"{Request.Scheme}://{Request.Host}".TrimEnd('/');
        var body = $@"User-agent: *
Allow: /

Disallow: /admin/
Disallow: /account
Disallow: /address
Disallow: /cart
Disallow: /checkout
Disallow: /wishlist
Disallow: /orders

Sitemap: {baseUrl}/sitemap.xml
";
        return Content(body, "text/plain", Encoding.UTF8);
    }
}
