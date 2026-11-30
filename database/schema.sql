IF DB_ID(N'quan_ly_thu_vien') IS NULL
BEGIN
    CREATE DATABASE [quan_ly_thu_vien];
END
GO

USE [quan_ly_thu_vien];
GO

IF OBJECT_ID(N'dbo.Roles', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[Roles] (
        [roleId] NVARCHAR(64) NOT NULL PRIMARY KEY,
        [roleName] NVARCHAR(100) NOT NULL,
        [description] NVARCHAR(1000) NULL
    );
END
GO

IF OBJECT_ID(N'dbo.Permissions', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[Permissions] (
        [permissionId] NVARCHAR(64) NOT NULL PRIMARY KEY,
        [permissionCode] NVARCHAR(100) NULL,
        [permissionName] NVARCHAR(200) NULL,
        [description] NVARCHAR(1000) NULL
    );
END
GO

IF OBJECT_ID(N'dbo.RolePermissions', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[RolePermissions] (
        [roleId] NVARCHAR(64) NOT NULL,
        [permissionId] NVARCHAR(64) NOT NULL,
        CONSTRAINT [PK_RolePermissions] PRIMARY KEY ([roleId], [permissionId]),
        CONSTRAINT [FK_RolePermissions_Roles] FOREIGN KEY ([roleId])
            REFERENCES [dbo].[Roles] ([roleId]),
        CONSTRAINT [FK_RolePermissions_Permissions] FOREIGN KEY ([permissionId])
            REFERENCES [dbo].[Permissions] ([permissionId])
    );
END
GO

IF OBJECT_ID(N'dbo.Users', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[Users] (
        [userId] NVARCHAR(64) NOT NULL PRIMARY KEY,
        [roleId] NVARCHAR(64) NULL,
        [username] NVARCHAR(100) NOT NULL,
        [email] NVARCHAR(255) NULL,
        [passwordHash] NVARCHAR(255) NULL,
        [fullName] NVARCHAR(200) NULL,
        [phone] NVARCHAR(30) NULL,
        [dateOfBirth] DATE NULL,
        [active] BIT NOT NULL CONSTRAINT [DF_Users_active] DEFAULT (1),
        [createdAt] DATETIME2(0) NULL,
        [updatedAt] DATETIME2(0) NULL,
        CONSTRAINT [FK_Users_Roles] FOREIGN KEY ([roleId])
            REFERENCES [dbo].[Roles] ([roleId])
    );
END
GO

IF OBJECT_ID(N'dbo.Authors', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[Authors] (
        [authorId] NVARCHAR(64) NOT NULL PRIMARY KEY,
        [fullName] NVARCHAR(200) NULL,
        [biography] NVARCHAR(MAX) NULL,
        [country] NVARCHAR(100) NULL
    );
END
GO

IF OBJECT_ID(N'dbo.Publishers', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[Publishers] (
        [publisherId] NVARCHAR(64) NOT NULL PRIMARY KEY,
        [publisherName] NVARCHAR(200) NULL,
        [description] NVARCHAR(MAX) NULL,
        [country] NVARCHAR(100) NULL,
        [contactInfo] NVARCHAR(500) NULL
    );
END
GO

IF OBJECT_ID(N'dbo.Categories', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[Categories] (
        [categoryId] NVARCHAR(64) NOT NULL PRIMARY KEY,
        [categoryName] NVARCHAR(200) NULL,
        [description] NVARCHAR(1000) NULL,
        [parentCategoryId] NVARCHAR(64) NULL,
        CONSTRAINT [FK_Categories_Parent] FOREIGN KEY ([parentCategoryId])
            REFERENCES [dbo].[Categories] ([categoryId])
    );
END
GO

IF OBJECT_ID(N'dbo.Books', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[Books] (
        [bookId] NVARCHAR(64) NOT NULL PRIMARY KEY,
        [isbn] NVARCHAR(32) NULL,
        [title] NVARCHAR(500) NULL,
        [authorId] NVARCHAR(64) NULL,
        [description] NVARCHAR(MAX) NULL,
        [publicationYear] INT NOT NULL,
        [language] NVARCHAR(50) NULL,
        [publisherId] NVARCHAR(64) NULL,
        [categoryId] NVARCHAR(64) NULL,
        [active] BIT NOT NULL CONSTRAINT [DF_Books_active] DEFAULT (1),
        CONSTRAINT [FK_Books_Authors] FOREIGN KEY ([authorId])
            REFERENCES [dbo].[Authors] ([authorId]),
        CONSTRAINT [FK_Books_Publishers] FOREIGN KEY ([publisherId])
            REFERENCES [dbo].[Publishers] ([publisherId]),
        CONSTRAINT [FK_Books_Categories] FOREIGN KEY ([categoryId])
            REFERENCES [dbo].[Categories] ([categoryId])
    );
END
GO

IF OBJECT_ID(N'dbo.Readers', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[Readers] (
        [readerId] NVARCHAR(64) NOT NULL PRIMARY KEY,
        [userId] NVARCHAR(64) NOT NULL,
        [registeredAt] DATE NULL,
        [borrowingBlocked] BIT NOT NULL CONSTRAINT [DF_Readers_borrowingBlocked] DEFAULT (0),
        CONSTRAINT [FK_Readers_Users] FOREIGN KEY ([userId])
            REFERENCES [dbo].[Users] ([userId])
    );
END
GO

IF OBJECT_ID(N'dbo.BookCopies', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[BookCopies] (
        [copyId] NVARCHAR(64) NOT NULL PRIMARY KEY,
        [bookId] NVARCHAR(64) NOT NULL,
        [barcode] NVARCHAR(100) NULL,
        [shelfLocation] NVARCHAR(100) NULL,
        [location] NVARCHAR(200) NULL,
        [status] NVARCHAR(50) NULL,
        [condition] NVARCHAR(50) NULL,
        CONSTRAINT [FK_BookCopies_Books] FOREIGN KEY ([bookId])
            REFERENCES [dbo].[Books] ([bookId])
    );
END
GO

IF OBJECT_ID(N'dbo.BorrowRequests', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[BorrowRequests] (
        [requestId] NVARCHAR(64) NOT NULL PRIMARY KEY,
        [readerId] NVARCHAR(64) NOT NULL,
        [copyId] NVARCHAR(64) NOT NULL,
        [requestedAt] DATETIME2(0) NULL,
        [status] NVARCHAR(30) NULL,
        [reviewedByUserId] NVARCHAR(64) NULL,
        [approvedDate] DATETIME2(0) NULL,
        [decisionNote] NVARCHAR(1000) NULL,
        CONSTRAINT [FK_BorrowRequests_Readers] FOREIGN KEY ([readerId])
            REFERENCES [dbo].[Readers] ([readerId]),
        CONSTRAINT [FK_BorrowRequests_BookCopies] FOREIGN KEY ([copyId])
            REFERENCES [dbo].[BookCopies] ([copyId]),
        CONSTRAINT [FK_BorrowRequests_Reviewers] FOREIGN KEY ([reviewedByUserId])
            REFERENCES [dbo].[Users] ([userId])
    );
END
GO

IF OBJECT_ID(N'dbo.BorrowRecords', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[BorrowRecords] (
        [loanId] NVARCHAR(64) NOT NULL PRIMARY KEY,
        [requestId] NVARCHAR(64) NULL,
        [readerId] NVARCHAR(64) NOT NULL,
        [copyId] NVARCHAR(64) NOT NULL,
        [borrowedAt] DATE NULL,
        [dueAt] DATE NULL,
        [returnedAt] DATE NULL,
        [returnCondition] NVARCHAR(100) NULL,
        [status] NVARCHAR(30) NULL,
        CONSTRAINT [FK_BorrowRecords_BorrowRequests] FOREIGN KEY ([requestId])
            REFERENCES [dbo].[BorrowRequests] ([requestId]),
        CONSTRAINT [FK_BorrowRecords_Readers] FOREIGN KEY ([readerId])
            REFERENCES [dbo].[Readers] ([readerId]),
        CONSTRAINT [FK_BorrowRecords_BookCopies] FOREIGN KEY ([copyId])
            REFERENCES [dbo].[BookCopies] ([copyId])
    );
END
GO

IF OBJECT_ID(N'dbo.Fines', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[Fines] (
        [fineId] NVARCHAR(64) NOT NULL PRIMARY KEY,
        [loanId] NVARCHAR(64) NULL,
        [readerId] NVARCHAR(64) NOT NULL,
        [amount] DECIMAL(19, 4) NULL,
        [reason] NVARCHAR(1000) NULL,
        [issuedAt] DATE NULL,
        [createdAt] DATETIME2(0) NULL,
        [paidAt] DATE NULL,
        [paymentStatus] NVARCHAR(30) NULL,
        CONSTRAINT [FK_Fines_BorrowRecords] FOREIGN KEY ([loanId])
            REFERENCES [dbo].[BorrowRecords] ([loanId]),
        CONSTRAINT [FK_Fines_Readers] FOREIGN KEY ([readerId])
            REFERENCES [dbo].[Readers] ([readerId])
    );
END
GO

IF OBJECT_ID(N'dbo.RenewalRequests', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[RenewalRequests] (
        [renewalRequestId] NVARCHAR(64) NOT NULL PRIMARY KEY,
        [loanId] NVARCHAR(64) NOT NULL,
        [requestedAt] DATETIME2(0) NULL,
        [proposedDueAt] DATE NULL,
        [status] NVARCHAR(20) NULL,
        [reviewedByUserId] NVARCHAR(64) NULL,
        CONSTRAINT [FK_RenewalRequests_BorrowRecords] FOREIGN KEY ([loanId])
            REFERENCES [dbo].[BorrowRecords] ([loanId]),
        CONSTRAINT [FK_RenewalRequests_Reviewers] FOREIGN KEY ([reviewedByUserId])
            REFERENCES [dbo].[Users] ([userId])
    );
END
GO

IF OBJECT_ID(N'dbo.BookImports', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[BookImports] (
        [importId] NVARCHAR(64) NOT NULL PRIMARY KEY,
        [receivedByUserId] NVARCHAR(64) NULL,
        [supplier] NVARCHAR(200) NULL,
        [receivedAt] DATE NULL,
        [totalAmount] DECIMAL(19, 4) NULL,
        [status] NVARCHAR(30) NULL,
        CONSTRAINT [FK_BookImports_Users] FOREIGN KEY ([receivedByUserId])
            REFERENCES [dbo].[Users] ([userId])
    );
END
GO

IF OBJECT_ID(N'dbo.BookImportItems', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[BookImportItems] (
        [importItemId] NVARCHAR(64) NOT NULL PRIMARY KEY,
        [importId] NVARCHAR(64) NOT NULL,
        [bookId] NVARCHAR(64) NOT NULL,
        [quantity] INT NOT NULL,
        [unitCost] DECIMAL(19, 4) NOT NULL,
        [subtotal] DECIMAL(19, 4) NOT NULL,
        CONSTRAINT [FK_BookImportItems_BookImports] FOREIGN KEY ([importId])
            REFERENCES [dbo].[BookImports] ([importId]),
        CONSTRAINT [FK_BookImportItems_Books] FOREIGN KEY ([bookId])
            REFERENCES [dbo].[Books] ([bookId])
    );
END
GO

IF OBJECT_ID(N'dbo.Notifications', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[Notifications] (
        [notificationId] NVARCHAR(64) NOT NULL PRIMARY KEY,
        [userId] NVARCHAR(64) NOT NULL,
        [title] NVARCHAR(200) NULL,
        [message] NVARCHAR(MAX) NULL,
        [createdAt] DATETIME2(0) NULL,
        [readAt] DATETIME2(0) NULL,
        CONSTRAINT [FK_Notifications_Users] FOREIGN KEY ([userId])
            REFERENCES [dbo].[Users] ([userId])
    );
END
GO

IF OBJECT_ID(N'dbo.AuditLogs', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[AuditLogs] (
        [auditLogId] NVARCHAR(64) NOT NULL PRIMARY KEY,
        [userId] NVARCHAR(64) NULL,
        [action] NVARCHAR(100) NULL,
        [entityType] NVARCHAR(100) NULL,
        [entityId] NVARCHAR(64) NULL,
        [createdAt] DATETIME2(0) NULL,
        [details] NVARCHAR(MAX) NULL,
        [ipAddress] NVARCHAR(45) NULL,
        CONSTRAINT [FK_AuditLogs_Users] FOREIGN KEY ([userId])
            REFERENCES [dbo].[Users] ([userId])
    );
END
GO

IF OBJECT_ID(N'dbo.LibraryPolicies', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[LibraryPolicies] (
        [policyId] NVARCHAR(64) NOT NULL PRIMARY KEY,
        [maxBooksPerReader] INT NOT NULL,
        [loanPeriodDays] INT NOT NULL,
        [maxRenewals] INT NOT NULL,
        [maxRenewalDays] INT NOT NULL,
        [finePerOverdueDay] DECIMAL(19, 4) NULL,
        [renewalEnabled] BIT NOT NULL,
        [renewalConditions] NVARCHAR(2000) NULL
    );
END
GO

IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE [object_id] = OBJECT_ID(N'dbo.Books') AND [name] = N'IX_Books_title'
)
    CREATE INDEX [IX_Books_title] ON [dbo].[Books] ([title]);
GO
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE [object_id] = OBJECT_ID(N'dbo.BookCopies') AND [name] = N'IX_BookCopies_bookId'
)
    CREATE INDEX [IX_BookCopies_bookId] ON [dbo].[BookCopies] ([bookId]);
GO
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE [object_id] = OBJECT_ID(N'dbo.BorrowRecords') AND [name] = N'IX_BorrowRecords_readerId'
)
    CREATE INDEX [IX_BorrowRecords_readerId] ON [dbo].[BorrowRecords] ([readerId]);
GO
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE [object_id] = OBJECT_ID(N'dbo.BorrowRequests') AND [name] = N'IX_BorrowRequests_readerId'
)
    CREATE INDEX [IX_BorrowRequests_readerId] ON [dbo].[BorrowRequests] ([readerId]);
GO
