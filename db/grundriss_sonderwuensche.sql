-- Nach dem Datenbankschema bzw. einmalig auf einer bereits eingerichteten DB ausführen.
-- Vorhandene Grundriss-Einträge mit diesen Bezeichnungen und deren Preise bleiben erhalten.
INSERT INTO Sonderwunsch (Beschreibung, Preis, Sonderwunschkategorie_idSonderwunschkategorie)
SELECT stammdaten.Beschreibung, stammdaten.Preis, 20
FROM (VALUES
    ('Wand zwischen Küche und Essbereich', 300),
    ('Tür in der Wand zwischen Küche und Essbereich', 300),
    ('Großes Zimmer im OG statt zwei kleiner Zimmer', 0),
    ('Abgetrennter Treppenraum im DG', 890),
    ('Vorbereitung eines Badezimmers im DG', 990),
    ('Ausführung eines Badezimmers im DG', 8990)
) AS stammdaten (Beschreibung, Preis)
WHERE NOT EXISTS (
    SELECT 1
    FROM Sonderwunsch sw
    WHERE sw.Sonderwunschkategorie_idSonderwunschkategorie = 20
      AND sw.Beschreibung = stammdaten.Beschreibung
);
