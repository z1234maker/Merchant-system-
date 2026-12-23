# Tajer System — Product Requirements & Delivery Plan

## Product identity
- Product: نظام التاجر | TAJER SYSTEM
- Visual identity: navy, teal, white, restrained amber accents; Arabic-first RTL; clear typography; accessible contrast.
- Platforms: Android and Windows desktop from shared Kotlin Multiplatform + Compose code.
- Operating modes: local-first/offline with controlled synchronization to Supabase.
- This document is the product baseline. A feature is not complete until its workflow, permissions, accounting/inventory effects, tests, and recovery behaviour are verified.

## Core design principles
1. Every business document has a lifecycle: draft -> approved (where required) -> posted -> reversed/credited. Posted financial documents are never silently edited or deleted.
2. Posting is atomic and idempotent. Repeating a request cannot duplicate stock movements, ledger entries, or payments.
3. Stock balances are derived from an immutable movement ledger, not manually overwritten.
4. Every stock movement and journal line is traceable to its source document, user, branch, warehouse, and timestamp.
5. Offline operations use durable local transactions and an outbox; sync conflicts are explicit and auditable. Financial conflicts must never use blind last-write-wins.
6. Organization/tenant isolation is enforced server-side with RLS and authorization checks, not merely hidden UI.
7. Currency, tax, fiscal year, rounding, and document numbering are configurable; country-specific tax behaviour must be validated before production deployment.
8. Backups, restore drills, migration paths, observability, and exportability are release requirements.

## Confirmed business model: mixed retail, wholesale, and distribution
- A single shared item/customer/stock/accounting core serves all three channels.
- Retail: POS, barcode checkout, quick cash/card/mixed tender, receipt printing, cashier shifts and returns.
- Wholesale: customer-specific price lists, quantity breaks, credit limits, quotations, orders, delivery notes, partial invoicing and collections.
- Distribution: sales representatives, route/territory assignment, van/route stock, dispatch/return settlement, customer visits, collections and commission controls.
- Channel, branch, salesperson, warehouse, and cost center are reportable dimensions; channel-specific pricing and permissions must not fork the inventory ledger.
- A single sale/return posting engine handles all channels and produces consistent stock, receivable, revenue, tax, and COGS effects.

## Functional scope

### 1. Organization, branches, users, and security
- Organization profile, legal/trade identity, logo, address, contacts, fiscal year, base currency, timezone, language, number formats.
- Multiple branches, warehouses, cashboxes, bank accounts, and cost centers.
- User accounts, roles, granular permissions, branch/warehouse scope, approval limits, session management, password reset, optional MFA/PIN/biometric unlock.
- Separation of duties for purchasing, stock adjustment, payment approval, journal posting, period close, and administration.
- Audit log for login, configuration, master-data changes, document lifecycle, permission changes, exports, and sync actions.
- Device registration, session revocation, backup policy, secure local storage, encrypted transport.

### 2. Item and catalog management
- Categories and nested categories; SKU/internal code; multiple barcodes; descriptions; brand; images; active/inactive status.
- Base, purchase, sales, and alternate units with exact conversion ratios and controlled rounding.
- Unit-specific purchase/sales prices, price lists, customer groups, discounts, tax profiles, minimum/maximum/reorder quantities.
- Variants (size/color), bundles/kits, service items, non-stock items.
- Batch/lot, serial number, expiry date, warranty, and item traceability where enabled.
- Import/export templates, duplicate detection, barcode label printing, bulk price changes with approval.

### 3. Warehouses and inventory
- Multiple warehouses and bin/zone locations; available, reserved, in-transit, damaged, quarantined, and consigned quantities.
- Receipts, issues, transfers, transfer-in-transit, warehouse receipt confirmation, partial transfer and variance.
- Opening stock with quantity and cost; stock card; movement history; valuation by warehouse/item.
- Physical count, blind count, cycle count, recount, count freeze/snapshot, variance approval, adjustment document.
- Stock settlement/reconciliation with reason codes, evidence, approval, and automatic accounting effects.
- Reorder points, min/max, safety stock, replenishment suggestions, negative-stock policy.
- Costing policy: moving weighted average and FIFO where appropriate; landed-cost allocation (freight, customs, handling) and cost recalculation rules.
- Stock aging, slow/obsolete stock, expiry alerts, shrinkage and damaged goods write-off.

### 4. Sales and receivables
- Quotations, sales orders, delivery notes, invoices, POS/cash sales, credit sales, installments, customer advances.
- Price lists, customer-specific pricing, discount limits, credit limits, sales reps/commissions, approval workflows.
- Sales returns and credit notes linked to original invoice; restock/inspection/damaged return disposition.
- Receipts, allocations, partial payments, customer statements, aging, reminders, balances.
- Automatic stock issue, revenue, tax, receivable/cash, and cost-of-goods-sold postings according to configured policy.
- POS shifts, opening float, cash/card/bank/mixed tender, cash count, shift close, variance report, offline queue.
- Thermal/A4/PDF printing, preview, templates, reprint log, QR/barcode where required.

### 5. Purchasing and payables
- Purchase requests, RFQs, supplier quotations, purchase orders, goods receipts, purchase invoices, landed costs.
- Partial receipt, over/under receipt tolerances, quality inspection, supplier backorders.
- Purchase returns and debit notes linked to original receipt/invoice; stock and payable corrections.
- Supplier advances, payments, allocations, partial settlement, statements, aging.
- Automatic inventory/AP/tax/cash/bank postings and variance handling.

### 6. General accounting and finance
- Configurable chart of accounts with account types, hierarchy, control accounts, and posting restrictions.
- Double-entry general ledger, journal vouchers, recurring journals, reversing journals, opening balances.
- Accounts receivable/payable subledgers reconciled to control accounts.
- Cashboxes, bank accounts, transfers, receipts, payments, petty cash, bank reconciliation.
- Multi-currency transactions, exchange rates, realized/unrealized exchange differences, rounding rules.
- Cost centers, projects, branches, departments, budgets, allocations.
- Fixed assets, acquisition, depreciation schedules, disposals, gains/losses.
- Tax configuration and reports only after local legal requirements are confirmed.
- Trial balance, general ledger, balance sheet, profit & loss, cash flow, account statements, aging, budget variance.
- Period locks, year-end close, retained earnings, controlled reopen, audit trail.

### 7. Other operational modules
- Employees, attendance/leave/payroll as a separately configurable module; payroll tax/labour rules require local validation.
- Expenses, recurring expenses, approvals, attachments.
- Optional manufacturing: BOM, work orders, consumption, finished goods, production variance.
- Optional delivery/routes, sales representatives, customer visits, commissions.
- Notifications, reminders, task inbox, approvals, low-stock/expiry/credit-limit alerts.
- Dashboard and reports with filters, drill-down to source document, export to PDF/Excel/CSV.

## Critical posting rules
- A posting transaction must commit document status, stock movements, journal entries, subledger effects, and audit record atomically.
- Journal debits equal credits; control accounts cannot be edited through ordinary manual journals unless explicitly authorized.
- A posted document is corrected by reversal/credit and replacement, never destructive edit/delete.
- Returns reference original documents and preserve traceability; returned goods can be sellable, damaged, or quarantined.
- Transfers have dispatch and receipt legs; in-transit stock is visible and reconciled.
- Count differences create approved adjustment documents; never overwrite on-hand quantities.
- Closed periods reject backdated posting unless a controlled reopen is authorized and audited.
- Each posting command carries a unique idempotency key and source document identifier.
- Inventory valuation and COGS reconcile to the general ledger.

## Offline and synchronization
- Local SQLite database is the operational cache/source for permitted offline workflows.
- Transactional outbox with stable UUIDs, retry/backoff, idempotent server endpoints, sync cursor, conflict queue.
- Server-side authorization is rechecked on sync; revoked users/devices cannot continue posting.
- Master data conflicts use explicit resolution rules; posted financial/stock transactions are immutable events.
- Show sync state, last successful sync, pending queue, rejected items, and actionable retry details.
- Never store service-role/secret keys in mobile or desktop clients.

## Non-functional and release requirements
- Android touch-first navigation and responsive forms; Windows desktop navigation, keyboard shortcuts, dense tables, multi-window-friendly layout.
- RTL Arabic by default with a path to English; localized dates, numbers, and currencies.
- Performance targets established with representative data volumes and low-end Android hardware.
- Automated unit, integration, migration, RLS isolation, idempotency, accounting balance, stock valuation, offline/retry, and UI workflow tests.
- CI builds Android APK and Windows installer; versioned database migrations; signed production releases.
- Backup/restore tested, monitoring and error reporting enabled, documented operator/admin guides.
- Accessibility, secure storage, TLS, dependency review, and OWASP MASVS-based verification.

## Delivery gates
A module is releasable only when:
1. Its full user workflow exists (not a static screen).
2. Validation and role permissions are enforced.
3. Local persistence and server sync behaviour are defined and tested.
4. Accounting and stock side effects reconcile.
5. Failure, retry, duplicate submission, and reversal cases are tested.
6. Reports and audit drill-down work.
7. Android and Windows builds pass, with a manual acceptance checklist.

## Initial delivery sequence
1. Design system, app shell, Arabic RTL navigation, identity and icon assets.
2. Organization/users/roles + item catalog/units/barcodes.
3. Warehouses, stock ledger, transfers, counts, settlements and valuation.
4. Sales, POS, returns, customers, receipts.
5. Purchasing, supplier returns, payables and payments.
6. General ledger, cash/banks, period close and financial statements.
7. Reporting, assets, expenses, optional HR/manufacturing, hardening and release.

## Decisions to confirm before production configuration
- Business model: retail, wholesale, distribution, or mixed.
- Base currency and whether foreign currencies are used.
- Applicable tax/invoicing regime and legal reporting obligations.
- Number of companies, branches, warehouses, users, and expected daily documents.
- Whether batch/expiry/serial tracking and manufacturing are needed.
- Whether payroll, delivery, and POS peripherals are in the first release.
