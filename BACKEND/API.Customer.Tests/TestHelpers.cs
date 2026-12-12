using API.Customer.Data;
using Microsoft.Data.Sqlite;
using Microsoft.EntityFrameworkCore;

namespace API.Customer.Tests;

/// <summary>Tạo CustomerDbContext trên SQLite in-memory (relational → hỗ trợ ExecuteUpdate).</summary>
public sealed class TestDb : IDisposable
{
    private readonly SqliteConnection _conn;
    public CustomerDbContext Context { get; }

    public TestDb()
    {
        _conn = new SqliteConnection("DataSource=:memory:");
        _conn.Open();
        var options = new DbContextOptionsBuilder<CustomerDbContext>()
            .UseSqlite(_conn)
            .Options;
        Context = new CustomerDbContext(options);
        Context.Database.EnsureCreated();
    }

    public CustomerDbContext NewContext()
    {
        var options = new DbContextOptionsBuilder<CustomerDbContext>()
            .UseSqlite(_conn)
            .Options;
        return new CustomerDbContext(options);
    }

    public void Dispose()
    {
        Context.Dispose();
        _conn.Dispose();
    }
}

