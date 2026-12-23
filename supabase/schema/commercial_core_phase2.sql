-- Applied to Supabase project zdnblugdlqtueyjevtuo as commercial_core_phase2.
-- This file is the version-controlled SQL record of the remote schema change.

create table if not exists public.customers (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  code text not null,
  name text not null check (length(trim(name)) between 2 and 180),
  phone text, email text, address text, tax_number text,
  credit_limit numeric(18,4) not null default 0 check (credit_limit >= 0),
  opening_balance numeric(18,4) not null default 0,
  is_active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique (organization_id, id),
  unique (organization_id, code)
);

create table if not exists public.suppliers (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  code text not null,
  name text not null check (length(trim(name)) between 2 and 180),
  phone text, email text, address text, tax_number text,
  credit_limit numeric(18,4) not null default 0 check (credit_limit >= 0),
  opening_balance numeric(18,4) not null default 0,
  is_active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique (organization_id, id),
  unique (organization_id, code)
);

create table if not exists public.purchase_invoices (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null,
  supplier_id uuid not null,
  invoice_no text not null,
  invoice_date date not null,
  due_date date,
  status text not null default 'draft' check (status in ('draft','posted','cancelled','reversed')),
  subtotal numeric(18,4) not null default 0 check (subtotal >= 0),
  discount numeric(18,4) not null default 0 check (discount >= 0),
  tax numeric(18,4) not null default 0 check (tax >= 0),
  total numeric(18,4) not null default 0 check (total >= 0),
  notes text,
  created_by uuid references auth.users(id),
  created_at timestamptz not null default now(),
  unique (organization_id, id),
  unique (organization_id, branch_id, invoice_no),
  foreign key (organization_id, branch_id) references public.branches(organization_id, id),
  foreign key (organization_id, supplier_id) references public.suppliers(organization_id, id)
);

create table if not exists public.purchase_invoice_lines (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null,
  invoice_id uuid not null,
  item_unit_id uuid not null,
  quantity numeric(18,6) not null check (quantity > 0),
  unit_cost numeric(18,4) not null check (unit_cost >= 0),
  discount numeric(18,4) not null default 0 check (discount >= 0),
  tax numeric(18,4) not null default 0 check (tax >= 0),
  line_total numeric(18,4) not null check (line_total >= 0),
  foreign key (organization_id, invoice_id) references public.purchase_invoices(organization_id, id),
  foreign key (organization_id, item_unit_id) references public.item_units(organization_id, id)
);

create table if not exists public.cash_boxes (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null,
  account_id uuid,
  code text not null,
  name text not null,
  currency_code char(3) not null default 'YER',
  is_default boolean not null default false,
  is_active boolean not null default true,
  created_at timestamptz not null default now(),
  unique (organization_id, id),
  unique (organization_id, code),
  foreign key (organization_id, branch_id) references public.branches(organization_id, id),
  foreign key (organization_id, account_id) references public.accounts(organization_id, id)
);

create table if not exists public.bank_accounts (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null,
  account_id uuid,
  bank_name text not null,
  account_name text not null,
  account_number_masked text,
  iban_masked text,
  currency_code char(3) not null default 'YER',
  is_active boolean not null default true,
  created_at timestamptz not null default now(),
  unique (organization_id, id),
  foreign key (organization_id, branch_id) references public.branches(organization_id, id),
  foreign key (organization_id, account_id) references public.accounts(organization_id, id)
);

create table if not exists public.financial_transactions (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null,
  transaction_no text not null,
  transaction_date date not null,
  direction text not null check (direction in ('in','out')),
  payment_method text not null check (payment_method in ('cash','bank')),
  cash_box_id uuid,
  bank_account_id uuid,
  customer_id uuid,
  supplier_id uuid,
  amount numeric(18,4) not null check (amount > 0),
  currency_code char(3) not null default 'YER',
  reference_no text,
  description text,
  journal_entry_id uuid,
  status text not null default 'draft' check (status in ('draft','posted','reversed')),
  created_by uuid references auth.users(id),
  created_at timestamptz not null default now(),
  unique (organization_id, id),
  unique (organization_id, branch_id, transaction_no),
  foreign key (organization_id, branch_id) references public.branches(organization_id, id),
  foreign key (organization_id, cash_box_id) references public.cash_boxes(organization_id, id),
  foreign key (organization_id, bank_account_id) references public.bank_accounts(organization_id, id),
  foreign key (organization_id, customer_id) references public.customers(organization_id, id),
  foreign key (organization_id, supplier_id) references public.suppliers(organization_id, id),
  foreign key (organization_id, journal_entry_id) references public.journal_entries(organization_id, id),
  check ((payment_method = 'cash' and cash_box_id is not null and bank_account_id is null) or (payment_method = 'bank' and bank_account_id is not null and cash_box_id is null)),
  check (not (customer_id is not null and supplier_id is not null))
);

create table if not exists public.audit_events (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid,
  actor_user_id uuid references auth.users(id),
  device_id uuid,
  entity_type text not null,
  entity_id uuid not null,
  action text not null,
  occurred_at timestamptz not null default now(),
  metadata jsonb not null default '{}'::jsonb,
  foreign key (organization_id, branch_id) references public.branches(organization_id, id),
  foreign key (organization_id, device_id) references public.sync_devices(organization_id, id)
);

create index if not exists customers_org_name_idx on public.customers(organization_id, name);
create index if not exists suppliers_org_name_idx on public.suppliers(organization_id, name);
create index if not exists purchase_invoices_org_date_idx on public.purchase_invoices(organization_id, invoice_date desc);
create index if not exists financial_transactions_org_date_idx on public.financial_transactions(organization_id, transaction_date desc);
create index if not exists audit_events_org_time_idx on public.audit_events(organization_id, occurred_at desc);

do $$
declare t text;
begin
  foreach t in array array['customers','suppliers','purchase_invoices','purchase_invoice_lines','cash_boxes','bank_accounts','financial_transactions','audit_events']
  loop execute format('alter table public.%I enable row level security', t); end loop;
end $$;

do $$
declare t text;
begin
  foreach t in array array['customers','suppliers','purchase_invoices','purchase_invoice_lines','cash_boxes','bank_accounts','financial_transactions']
  loop
    execute format('create policy org_member_all on public.%I for all to authenticated using (exists (select 1 from public.organization_members m where m.organization_id = %I.organization_id and m.user_id = (select auth.uid()) and m.is_active)) with check (exists (select 1 from public.organization_members m where m.organization_id = %I.organization_id and m.user_id = (select auth.uid()) and m.is_active))', t, t, t);
  end loop;
end $$;

create policy audit_member_select on public.audit_events for select to authenticated
using (exists (select 1 from public.organization_members m where m.organization_id = audit_events.organization_id and m.user_id = (select auth.uid()) and m.is_active));

create policy audit_member_insert on public.audit_events for insert to authenticated
with check (actor_user_id = (select auth.uid()) and exists (select 1 from public.organization_members m where m.organization_id = audit_events.organization_id and m.user_id = (select auth.uid()) and m.is_active));

revoke update, delete on public.audit_events from anon, authenticated;
