-- Einmalig auf einer bereits eingerichteten DB ausführen (z. B. Supabase).
-- Fügt die Stückzahl "Anzahl" zu Sonderwunsch_has_Haus hinzu
-- (Heizkörper 5.1-5.3, Glasausschnitte Innentüren) und rechnet in den
-- Views mit Preis * Anzahl. Vorhandene Auswahlen bekommen Anzahl = 1.
-- Das Skript kann mehrfach ausgeführt werden.

BEGIN;

ALTER TABLE Sonderwunsch_has_Haus
    ADD COLUMN IF NOT EXISTS Anzahl INT NOT NULL DEFAULT 1;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'ck_swhh_anzahl') THEN
        ALTER TABLE Sonderwunsch_has_Haus
            ADD CONSTRAINT ck_swhh_anzahl CHECK (Anzahl >= 1);
    END IF;
END $$;

DROP VIEW IF EXISTS v_kunde_gesamtpreis;
DROP VIEW IF EXISTS v_kunde_preis_pro_kategorie;
DROP VIEW IF EXISTS v_kunde_sonderwuensche;

-- Alle gewählten Sonderwünsche je Kunde (US 3, 6, 7)
-- Preis = Einzelpreis, Gesamtpreis = Preis * Anzahl
CREATE VIEW v_kunde_sonderwuensche AS
SELECT k.idKunde,
       k.Vorname,
       k.Nachname,
       h.Hausnr,
       swk.idSonderwunschkategorie,
       swk.Kategorie,
       sw.idSonderwunsch,
       sw.Beschreibung AS Sonderwunsch,
       sw.Preis,
       swh.Anzahl,
       COALESCE(sw.Preis, 0) * swh.Anzahl AS Gesamtpreis
FROM Kunde k
JOIN Haus                  h   ON h.Hausnr = k.Haus_Hausnr
JOIN Sonderwunsch_has_Haus swh ON swh.Haus_Hausnr = h.Hausnr
JOIN Sonderwunsch          sw  ON sw.idSonderwunsch = swh.Sonderwunsch_idSonderwunsch
JOIN Sonderwunschkategorie swk ON swk.idSonderwunschkategorie = sw.Sonderwunschkategorie_idSonderwunschkategorie;

-- Preis je Kategorie und Kunde (z. B. Gesamtpreis nur für "Heizungen")
-- Anzahl = Summe der Stückzahlen, Summe = Summe aus Preis * Anzahl
CREATE VIEW v_kunde_preis_pro_kategorie AS
SELECT idKunde,
       Hausnr,
       idSonderwunschkategorie,
       Kategorie,
       SUM(Anzahl)       AS Anzahl,
       SUM(Gesamtpreis)  AS Summe
FROM v_kunde_sonderwuensche
GROUP BY idKunde, Hausnr, idSonderwunschkategorie, Kategorie;

-- Gesamtpreis aller Sonderwünsche je Kunde (auch Kunden ohne Wünsche -> 0)
CREATE VIEW v_kunde_gesamtpreis AS
SELECT k.idKunde,
       k.Vorname,
       k.Nachname,
       k.Haus_Hausnr AS Hausnr,
       COALESCE(SUM(COALESCE(sw.Preis, 0) * swh.Anzahl), 0) AS Gesamtpreis
FROM Kunde k
LEFT JOIN Sonderwunsch_has_Haus swh ON swh.Haus_Hausnr = k.Haus_Hausnr
LEFT JOIN Sonderwunsch          sw  ON sw.idSonderwunsch = swh.Sonderwunsch_idSonderwunsch
GROUP BY k.idKunde, k.Vorname, k.Nachname, k.Haus_Hausnr;

COMMIT;
