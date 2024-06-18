ALTER TABLE public."token" ALTER COLUMN active SET DEFAULT true;
ALTER TABLE public."token" ALTER COLUMN "timestamp" SET DEFAULT CURRENT_TIMESTAMP;

INSERT INTO "role" VALUES ('USER', 'user') ON CONFLICT (id) DO UPDATE set "name" = excluded."name";
INSERT INTO "role" VALUES ('DCTR', 'doctor') ON CONFLICT (id) DO UPDATE set "name" = excluded."name";
INSERT INTO "role" VALUES ('ASST', 'assistant') ON CONFLICT (id) DO UPDATE set "name" = excluded."name";
INSERT INTO "role" VALUES ('SUDO', 'sysadmin') ON CONFLICT (id) DO UPDATE set "name" = excluded."name";
INSERT INTO "role" VALUES ('PATN', 'patient') ON CONFLICT (id) DO UPDATE set "name" = excluded."name";

INSERT INTO "specialty" VALUES ('PEDT', 'Pediatría') ON CONFLICT DO NOTHING;
INSERT INTO "specialty" VALUES ('OTRR', 'Otorrinolaringología') ON CONFLICT DO NOTHING;
INSERT INTO "specialty" VALUES ('OPTM', 'Optometría') ON CONFLICT DO NOTHING;
INSERT INTO "specialty" VALUES ('CRDG', 'Cardiología') ON CONFLICT DO NOTHING;
INSERT INTO "specialty" VALUES ('DRTG', 'Dermatología') ON CONFLICT DO NOTHING;
INSERT INTO "specialty" VALUES ('NEUR', 'Neurología') ON CONFLICT DO NOTHING;
INSERT INTO "specialty" VALUES ('GAST', 'Gastroenterología') ON CONFLICT DO NOTHING;
INSERT INTO "specialty" VALUES ('ENDC', 'Endocrinología') ON CONFLICT DO NOTHING;
INSERT INTO "specialty" VALUES ('TROR', 'Traumatología') ON CONFLICT DO NOTHING;
INSERT INTO "specialty" VALUES ('PSIQ', 'Psiquiatría') ON CONFLICT DO NOTHING;

