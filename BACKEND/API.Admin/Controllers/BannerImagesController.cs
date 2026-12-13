using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Shared.Authorization;

namespace API.Admin.Controllers;

[ApiController]
public class BannerImagesController(IWebHostEnvironment env, IConfiguration config) : ControllerBase
{
    private const int MaxBytes = 5 * 1024 * 1024;
    private string Root => Path.GetFullPath(config["BannerImages:Directory"] ?? Path.Combine(env.ContentRootPath, "App_Data", "banner-images"));

    private static string? ImageType(byte[] bytes) {
        if (bytes.Length >= 24 && bytes.AsSpan(0, 8).SequenceEqual(new byte[] {137,80,78,71,13,10,26,10})
            && bytes.AsSpan(12,4).SequenceEqual("IHDR"u8)) return "png";
        if (bytes.Length >= 4 && bytes[0] == 255 && bytes[1] == 216 && bytes[2] == 255
            && bytes[^2] == 255 && bytes[^1] == 217) return "jpg";
        if (bytes.Length >= 16 && bytes.AsSpan(0,4).SequenceEqual("RIFF"u8)
            && bytes.AsSpan(8,4).SequenceEqual("WEBP"u8)) return "webp";
        return null;
    }
    private static string Mime(string extension) => extension switch { "png" => "image/png", "jpg" => "image/jpeg", "webp" => "image/webp", _ => "application/octet-stream" };

    [HttpPost("/api/admin/banners/upload-image")]
    [Authorize]
    [HasPermission("banners.manage")]
    [RequestSizeLimit(MaxBytes + 65536)]
    [RequestFormLimits(MultipartBodyLengthLimit = MaxBytes + 65536)]
    public async Task<IActionResult> Upload([FromForm] IFormFile? file, CancellationToken ct)
    {
        if (file is null || file.Length <= 0 || file.Length > MaxBytes)
            return BadRequest(new { error = "Ảnh banner phải có dung lượng từ 1 byte đến 5 MB." });
        var ext = Path.GetExtension(file.FileName).ToLowerInvariant();
        var expected = ext switch { ".png" => "png", ".jpg" or ".jpeg" => "jpg", ".webp" => "webp", _ => null };
        if (expected is null) return BadRequest(new { error = "Định dạng không hỗ trợ. Chỉ chấp nhận PNG, JPG, JPEG, WebP." });
        using var buffer = new MemoryStream();
        await file.CopyToAsync(buffer, ct);
        var bytes = buffer.ToArray();
        if (bytes.Length > MaxBytes || ImageType(bytes) != expected || !string.Equals(file.ContentType, Mime(expected), StringComparison.OrdinalIgnoreCase))
            return BadRequest(new { error = "Nội dung tệp không phải ảnh hợp lệ." });
        Directory.CreateDirectory(Root);
        var name = Guid.NewGuid().ToString("N") + "." + expected;
        await using (var stream = new FileStream(Path.Combine(Root,name), FileMode.CreateNew, FileAccess.Write, FileShare.None))
            await stream.WriteAsync(bytes, ct);
        return Ok(new { url = "/api/banner-images/" + name });
    }

    [HttpGet("/api/banner-images/{name}")]
    [AllowAnonymous]
    public IActionResult Image(string name)
    {
        var extension = Path.GetExtension(name).TrimStart('.');
        if (extension is not ("png" or "jpg" or "webp") || !Guid.TryParseExact(Path.GetFileNameWithoutExtension(name), "N", out _))
            return NotFound();
        var path = Path.Combine(Root, name);
        if (!System.IO.File.Exists(path)) return NotFound();
        Response.Headers["X-Content-Type-Options"] = "nosniff";
        Response.Headers["Cache-Control"] = "public, max-age=86400";
        return PhysicalFile(path, Mime(extension));
    }
}
