# Windows LAN shared-data architecture

## Confirmed requirement
All Windows workstations in one office must work against one authoritative business dataset over wired Ethernet even when the Internet connection is unavailable.

## Required topology
- One always-on Windows host is designated as the LAN server. It runs the Tajer LAN service and a local PostgreSQL database on the office LAN.
- Each Windows workstation runs the Tajer desktop client and connects to the LAN service over the private LAN using a fixed DHCP reservation/static private IP and a configured service port.
- Clients must never open a shared SQLite database file over SMB. SQLite is a per-device local cache only; placing one SQLite file on a network share is not a safe multi-user database architecture.
- The LAN server owns authoritative writes for organization data, inventory ledger, documents, journals, users, permissions, and numbering. It validates authorization and commits related effects atomically.
- Clients cache permitted data in local SQLite and queue offline work in a durable outbox. When LAN is reachable they submit commands to the LAN service; the service validates, deduplicates by idempotency key, and returns canonical results.
- When Internet is unavailable but Ethernet/LAN is healthy, all office workstations continue sharing the same central LAN database.
- When the LAN server itself is unavailable, clients may enter a restricted offline mode using local cache/outbox. They must show that data is pending and must not claim other users can see un-synced operations.
- Internet/Supabase sync is a separate upstream replication path. The LAN service remains operational without cloud access and syncs upstream later. Never expose Supabase service-role keys in client apps.

## Network and operations
- Use wired Ethernet and a private subnet; reserve the server IP in DHCP or configure a static address outside the DHCP pool.
- Expose only the LAN API port to the private subnet. Do not expose PostgreSQL port 5432 to every workstation unless a separately secured admin requirement exists.
- Use TLS for LAN API where practical, authenticated user/device sessions, role/branch/warehouse authorization, request audit, and firewall allow-listing.
- Server startup must include database readiness checks, schema migrations, health endpoint, structured logs, and automatic service restart.
- Back up PostgreSQL on the host to a separate disk or NAS; encrypt backups and test restoration. RAID is not a backup.
- Provide an admin setup screen for server address, connection test, host/server mode, backup location, and sync status.
- Support graceful shutdown and recovery after power loss; use PostgreSQL durability and tested backup/restore rather than shared-file database access.

## Acceptance tests
1. Two Windows clients connected by Ethernet create/edit allowed master data and both observe canonical updates.
2. Two clients post stock/sales/purchase transactions concurrently; no lost updates, duplicate document numbers, duplicate journal entries, or negative stock beyond configured policy.
3. Disconnect the Internet while LAN remains connected: all connected clients continue to read/write shared data.
4. Disconnect one client: it queues allowed offline commands; after reconnect, commands sync once, conflicts are surfaced, and audit history remains intact.
5. Stop the LAN server: clients clearly enter restricted local mode; no false success is shown for shared posting.
6. Restore server after abrupt power loss and verify database recovery, backups, and audit records.
7. Validate tenant, role, branch, warehouse, approval, and period-close isolation.

## Implementation status
This document defines the required architecture and acceptance gates. It is not evidence that the LAN server, network protocol, installer, or multi-client tests have already been implemented. Production LAN sharing must not be advertised until these gates pass.
