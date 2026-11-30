-- Chargement des CSV d'OULAD (${dir} = data/oulad). '?' désigne une valeur manquante.
INSERT INTO Module SELECT code_module, code_programme, code_domaine
  FROM CSVREAD('${dir}/hierarchie-module.csv', NULL, 'caseSensitiveColumnNames=true');
INSERT INTO courses SELECT code_module, code_presentation, CAST(module_presentation_length AS INTEGER)
  FROM CSVREAD('${dir}/courses.csv', NULL, 'caseSensitiveColumnNames=true');
INSERT INTO assessments SELECT CAST(id_assessment AS INTEGER), code_module, code_presentation, assessment_type,
  CAST(NULLIF("date", '?') AS INTEGER), CAST(weight AS DECIMAL(5,2))
  FROM CSVREAD('${dir}/assessments.csv', NULL, 'caseSensitiveColumnNames=true');
INSERT INTO vle SELECT CAST(id_site AS INTEGER), code_module, code_presentation, activity_type,
  CAST(NULLIF(week_from, '?') AS INTEGER), CAST(NULLIF(week_to, '?') AS INTEGER)
  FROM CSVREAD('${dir}/vle.csv', NULL, 'caseSensitiveColumnNames=true');
INSERT INTO studentInfo SELECT code_module, code_presentation, CAST(id_student AS INTEGER), gender, region,
  highest_education, NULLIF(imd_band, '?'), age_band, CAST(num_of_prev_attempts AS INTEGER),
  CAST(studied_credits AS INTEGER), disability, final_result
  FROM CSVREAD('${dir}/studentInfo.csv', NULL, 'caseSensitiveColumnNames=true');
INSERT INTO studentRegistration SELECT code_module, code_presentation, CAST(id_student AS INTEGER),
  CAST(NULLIF(date_registration, '?') AS INTEGER), CAST(NULLIF(date_unregistration, '?') AS INTEGER)
  FROM CSVREAD('${dir}/studentRegistration.csv', NULL, 'caseSensitiveColumnNames=true');
INSERT INTO studentAssessment SELECT CAST(id_assessment AS INTEGER), CAST(id_student AS INTEGER),
  CAST(date_submitted AS INTEGER), CAST(is_banked AS INTEGER), CAST(NULLIF(score, '?') AS INTEGER)
  FROM CSVREAD('${dir}/studentAssessment.csv', NULL, 'caseSensitiveColumnNames=true');
INSERT INTO studentVle SELECT code_module, code_presentation, CAST(id_student AS INTEGER), CAST(id_site AS INTEGER),
  CAST("date" AS INTEGER), CAST(sum_click AS INTEGER)
  FROM CSVREAD('${dir}/studentVle.csv', NULL, 'caseSensitiveColumnNames=true');
