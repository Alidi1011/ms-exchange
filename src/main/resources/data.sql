IF NOT EXISTS (
    SELECT 1 FROM transactions
    WHERE user_id = '76279570'
      AND initial_amount = 50
      AND origin_currency = 'USD'
      AND destiny_currency = 'PEN'
)
    INSERT INTO transactions (user_id, initial_amount, final_amount, exchange_rate, origin_currency, destiny_currency)
    VALUES ('76279570', 50, 188.07, 3.76, 'USD', 'PEN');

IF NOT EXISTS (
    SELECT 1 FROM transactions
    WHERE user_id = '76279570'
      AND initial_amount = 50
      AND origin_currency = 'PEN'
      AND destiny_currency = 'USD'
)
    INSERT INTO transactions (user_id, initial_amount, final_amount, exchange_rate, origin_currency, destiny_currency)
    VALUES ('76279570', 50, 13.29, 0.27, 'PEN', 'USD');

EXEC(N'DECLARE @UltimoId BIGINT = (SELECT ISNULL(MAX(id), 0) FROM dbo.transactions);
DECLARE @DbccSql NVARCHAR(MAX) =
    N''DBCC CHECKIDENT (''''dbo.transactions'''', RESEED, '' +
    CONVERT(NVARCHAR(20), @UltimoId) +
    N'');'';
EXEC(@DbccSql);');
