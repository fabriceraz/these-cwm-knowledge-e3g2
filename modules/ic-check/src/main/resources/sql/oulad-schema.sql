-- Schéma relationnel d'OULAD pour l'expérience E1 (chapitre 4).
-- Clés et contraintes tirées de OULAD.names : identifiants (clés primaires), liens
-- module-présentation (clés étrangères), plages documentées (CHECK). Les colonnes
-- qui contiennent '?' dans les CSV sont nullables ; les autres sont NOT NULL.
-- Module : table de la dimension Module (code 4.9), alimentée par data/oulad/hierarchie-module.csv.

CREATE TABLE Module (
  code_module VARCHAR(10) PRIMARY KEY,
  programme VARCHAR(10) NOT NULL,
  domaine VARCHAR(10) NOT NULL
);

CREATE TABLE courses (
  code_module VARCHAR(10) NOT NULL REFERENCES Module(code_module),
  code_presentation VARCHAR(10) NOT NULL,
  module_presentation_length INTEGER NOT NULL,
  PRIMARY KEY (code_module, code_presentation)
);

CREATE TABLE assessments (
  id_assessment INTEGER PRIMARY KEY,
  code_module VARCHAR(10) NOT NULL,
  code_presentation VARCHAR(10) NOT NULL,
  assessment_type VARCHAR(10) NOT NULL,
  "date" INTEGER,
  weight DECIMAL(5,2) NOT NULL CHECK (weight BETWEEN 0 AND 100), -- OULAD.names : integer ; 14 valeurs décimales (7.5)
  FOREIGN KEY (code_module, code_presentation) REFERENCES courses(code_module, code_presentation)
);

CREATE TABLE vle (
  id_site INTEGER PRIMARY KEY,
  code_module VARCHAR(10) NOT NULL,
  code_presentation VARCHAR(10) NOT NULL,
  activity_type VARCHAR(20) NOT NULL,
  week_from INTEGER,
  week_to INTEGER,
  FOREIGN KEY (code_module, code_presentation) REFERENCES courses(code_module, code_presentation)
);

CREATE TABLE studentInfo (
  code_module VARCHAR(10) NOT NULL,
  code_presentation VARCHAR(10) NOT NULL,
  id_student INTEGER NOT NULL,
  gender VARCHAR(1) NOT NULL,
  region VARCHAR(50) NOT NULL,
  highest_education VARCHAR(50) NOT NULL,
  imd_band VARCHAR(10),
  age_band VARCHAR(10) NOT NULL,
  num_of_prev_attempts INTEGER NOT NULL,
  studied_credits INTEGER NOT NULL,
  disability VARCHAR(1) NOT NULL,
  final_result VARCHAR(15) NOT NULL,
  PRIMARY KEY (code_module, code_presentation, id_student),
  FOREIGN KEY (code_module, code_presentation) REFERENCES courses(code_module, code_presentation)
);

CREATE TABLE studentRegistration (
  code_module VARCHAR(10) NOT NULL,
  code_presentation VARCHAR(10) NOT NULL,
  id_student INTEGER NOT NULL,
  date_registration INTEGER,
  date_unregistration INTEGER,
  PRIMARY KEY (code_module, code_presentation, id_student),
  FOREIGN KEY (code_module, code_presentation, id_student)
    REFERENCES studentInfo(code_module, code_presentation, id_student)
);

CREATE TABLE studentAssessment (
  id_assessment INTEGER NOT NULL REFERENCES assessments(id_assessment),
  id_student INTEGER NOT NULL,
  date_submitted INTEGER NOT NULL,
  is_banked INTEGER NOT NULL CHECK (is_banked IN (0, 1)),
  score INTEGER CHECK (score BETWEEN 0 AND 100),
  PRIMARY KEY (id_assessment, id_student)
);

CREATE TABLE studentVle (
  code_module VARCHAR(10) NOT NULL,
  code_presentation VARCHAR(10) NOT NULL,
  id_student INTEGER NOT NULL,
  id_site INTEGER NOT NULL REFERENCES vle(id_site),
  "date" INTEGER NOT NULL,
  sum_click INTEGER NOT NULL,
  FOREIGN KEY (code_module, code_presentation, id_student)
    REFERENCES studentInfo(code_module, code_presentation, id_student)
);
