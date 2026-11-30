-- Fragment relationnel du cas d'étude (chapitre 4, code 4.9), identifiants sans accents.
-- Etudiant : table référencée par Evaluation mais non définie dans le code 4.9 (écart D-18) ;
-- elle est réduite ici à sa clé.
CREATE TABLE Etudiant (
  id_etudiant INTEGER PRIMARY KEY
);
CREATE TABLE Module (
  code_module VARCHAR(10) PRIMARY KEY,
  programme VARCHAR(10) NOT NULL,
  domaine VARCHAR(10) NOT NULL
);
CREATE TABLE Evaluation (
  id_eval INTEGER PRIMARY KEY,
  id_etudiant INTEGER NOT NULL REFERENCES Etudiant(id_etudiant),
  code_module VARCHAR(10) NOT NULL REFERENCES Module(code_module),
  note DECIMAL(4,2) NOT NULL CHECK (note BETWEEN 0 AND 20)
);
