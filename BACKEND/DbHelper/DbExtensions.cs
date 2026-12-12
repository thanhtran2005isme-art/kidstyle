using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;

namespace DbHelper;

/// <summary>
/// Extension methods de dang ky DbContext trong Program.cs
/// </summary>
public static class DbExtensions
{
    /// <summary>
    /// Dang ky DbContext voi MySQL/MariaDB + AuditInterceptor
    /// Usage: builder.Services.AddMySqlDb&lt;MyDbContext&gt;(config);
    /// </summary>
    public static IServiceCollection AddMySqlDb<TContext>(
        this IServiceCollection services,
        IConfiguration config,
        string connectionStringName = "DefaultConnection")
        where TContext : DbContext
    {
        var connectionString = config.GetConnectionString(connectionStringName)
            ?? throw new InvalidOperationException($"Connection string '{connectionStringName}' not found");

        // XAMPP normally ships MariaDB. An explicit version permits offline builds.
        var version = Version.Parse(config["Database:ServerVersion"] ?? "10.4.32");
        ServerVersion serverVersion = string.Equals(config["Database:Engine"], "mysql", StringComparison.OrdinalIgnoreCase)
            ? new MySqlServerVersion(version)
            : new MariaDbServerVersion(version);

        services.AddDbContext<TContext>(options =>
        {
            options.UseMySql(connectionString, serverVersion);
            options.AddInterceptors(new AuditInterceptor());
        });

        return services;
    }
}
