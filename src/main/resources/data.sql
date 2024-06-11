ALTER TABLE public."token" ALTER COLUMN active SET DEFAULT true;
ALTER TABLE public."token" ALTER COLUMN "timestamp" SET DEFAULT CURRENT_TIMESTAMP;

INSERT INTO "role" VALUES ('USER', 'user') ON CONFLICT (id) DO UPDATE set "name" = excluded."name";
INSERT INTO "role" VALUES ('DCTR', 'doctor') ON CONFLICT (id) DO UPDATE set "name" = excluded."name";
INSERT INTO "role" VALUES ('ASST', 'assistant') ON CONFLICT (id) DO UPDATE set "name" = excluded."name";
INSERT INTO "role" VALUES ('SUDO', 'sysadmin') ON CONFLICT (id) DO UPDATE set "name" = excluded."name";
INSERT INTO "role" VALUES ('PTNT', 'patient') ON CONFLICT (id) DO UPDATE set "name" = excluded."name";

INSERT INTO "specialty" VALUES ('TEST', 'test specialty') ON CONFLICT DO NOTHING
