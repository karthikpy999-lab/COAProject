# MySQL Setup (RAILCORE COA)

## Database
- MySQL 8.x
- Default DB name: `railcore_coa`
- Credentials: provided via environment variables (`DB_USERNAME`, `DB_PASSWORD`)

## Scripts
1. `database/01_create_database.sql` - creates database
2. `database/02_schema.sql` - creates tables/indexes/constraints
3. `database/03_seed_dev.sql` - minimal dev-only config presets

## Notes
- No real railway data is stored.
- Seed data contains simulation config presets only (no secrets).
- `spring.jpa.hibernate.ddl-auto=validate` expects schema to exist.
