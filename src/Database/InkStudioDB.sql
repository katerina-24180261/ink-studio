CREATE DATABASE InkStudioDB;
GO

USE InkStudioDB;
GO

CREATE TABLE dbo.Appointments (
    id INT IDENTITY(1,1) PRIMARY KEY,
    clientName NVARCHAR(100),
    artistName NVARCHAR(100),
    tattooDescription NVARCHAR(500),
    price DECIMAL(10,2),
    appointmentDate DATE
);
GO