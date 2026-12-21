-- No password hash in the dataset: each account gets the property it reads its password from.
-- Order matters: an eppn may contain several of these texts.
UPDATE principal SET password_hash = '${seeder.principal.'
  || CASE
       WHEN eppn ILIKE '%IA.USMB%' THEN 'ia-usmb.'
       WHEN eppn ILIKE '%ULILLE%' THEN 'ulille.'
       WHEN eppn ILIKE '%RPLTK%' THEN 'rpltk.'
       WHEN eppn ILIKE '%USMB%' THEN 'usmb.'
       WHEN eppn ILIKE '%UTLN%' THEN 'utln.'
       WHEN eppn ILIKE '%AMU%' THEN 'amu.'
       WHEN eppn ILIKE '%UBO%' THEN 'ubo.'
       WHEN eppn ILIKE '%NU%' THEN 'nu.'
       WHEN eppn ILIKE '%ANR%' THEN 'anr.'
       ELSE ''
     END
  || 'default-password}';
