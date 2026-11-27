# Community Service Management System

A source portfolio for a community services platform built on RuoYi. It includes a Java/Spring Boot backend with MyBatis, a Vue admin dashboard, and a uni-app client.

## Features

| Workflow | What to look for |
| --- | --- |
| Community activities | Activity listings, capacity checks, duplicate-signup checks, and signup cancellation |
| Points and redemptions | Points history, item and SKU inventory, and redemption records |
| Scheduled points | Monthly rules, Excel import, and scheduled job integration |

## Source layout

| Path | Contents |
| --- | --- |
| `server-and-admin/ruoyi-admin` | Spring Boot entry point and HTTP controllers |
| `server-and-admin/ruoyi-system` | Business services and MyBatis SQL mappings |
| `server-and-admin/ruoyi-ui` | Vue admin dashboard |
| `mobile` | uni-app client and H5 development configuration |
| `server-and-admin/sql` | Tables from the RuoYi base schema and Quartz schema |

The original RuoYi-Vue and RuoYi-App MIT license notices are in their respective directories.

## Local setup status

This is a source preview. To run the full workflows, supply the missing database setup below. No database rows or demo accounts are bundled. Use synthetic data with the local demo.

1. Create an empty `community_demo` MySQL database. Import `sql/base-schema.sql` from `server-and-admin`. The `sql/quartz.sql` script contains the separate Quartz table definitions.
2. Add the missing schema and demo setup. Configure a local MySQL user with access to that database, and start Redis.
3. From `server-and-admin`, package the backend with JDK 17 and Maven using `mvn clean package -DskipTests`. Set the environment variables below and start `ruoyi-admin/target/ruoyi-admin.jar` with `java -jar`.
4. Open `server-and-admin/ruoyi-ui` with Node.js 24. Install the locked dependencies with `npm ci --legacy-peer-deps`. On macOS or Linux, start the admin dashboard with `NODE_OPTIONS="--openssl-legacy-provider --dns-result-order=ipv4first" npm run dev -- --host 127.0.0.1 --port 8081`. Open the local URL printed by the dev server.
5. In `mobile`, install its npm dependencies, open the project in HBuilderX and run the H5 target. The H5 config uses port 9090 and proxies `/prod-api` to the backend on port 8080. Native and mini-program targets need a locally registered app ID and their own API configuration.

| Environment variable | Value for a local demo |
| --- | --- |
| `DEMO_DB_USER` | MySQL username, defaults to `community_demo` |
| `DEMO_DB_PASSWORD` | Your local MySQL user's password |
| `DEMO_DB_URL` | Override if MySQL is not at `127.0.0.1:3306/community_demo` |
| `DEMO_JWT_SECRET` | A fresh Base64-encoded 64-byte random value. On macOS or Linux, use `openssl rand -base64 64 \| tr -d '\n'` |
| `DEMO_REDIS_HOST`, `DEMO_REDIS_PORT`, `DEMO_REDIS_PASSWORD` | Local Redis connection overrides |

The backend defaults to loopback. It generates a new RSA key pair on startup, and the clients fetch the public key before encrypting passwords. The admin dashboard can remember the username in the browser.

### Database setup still needed

- Schema-only definitions for `community_activity`, `community_activity_signup`, `supermarket_item`, `ys_item_sku`, `aid_order`, `user_points`, `user_points_record`, and `monthly_points_rule`.
- The project-specific `sys_user` schema or migration, including `id_card`, `community_name`, `detail_address`, and `person_type`.
- Minimal synthetic setup for a fresh local account, roles, menu permissions, dictionaries, system settings, and scheduled points jobs. Use invented activities and inventory for testing.

`SHOW CREATE TABLE` output or schema-only migrations are enough to supply the missing structure. Review the exported DDL for internal names in comments and defaults before sharing it.

## Sanitized assets and configuration

Project images have been replaced with demo placeholders. Historical database rows, upload files, logs, build outputs, private keys, embedded credentials and external app IDs were removed. Local development uses the included proxy settings.
