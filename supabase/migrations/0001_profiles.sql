-- ST Trader: user profiles
-- Run this migration in Supabase Dashboard -> SQL Editor.
-- The app must use only the publishable key; never expose service_role credentials.

create table if not exists public.profiles (
    id uuid primary key references auth.users (id) on delete cascade,
    display_name text,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

alter table public.profiles enable row level security;

drop policy if exists "Users can view their own profile" on public.profiles;
create policy "Users can view their own profile"
    on public.profiles
    for select
    to authenticated
    using ((select auth.uid()) = id);

drop policy if exists "Users can update their own profile" on public.profiles;
create policy "Users can update their own profile"
    on public.profiles
    for update
    to authenticated
    using ((select auth.uid()) = id)
    with check ((select auth.uid()) = id);

create or replace function public.handle_new_st_trader_user()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
    insert into public.profiles (id, display_name)
    values (
        new.id,
        nullif(trim(coalesce(new.raw_user_meta_data ->> 'display_name', '')), '')
    )
    on conflict (id) do nothing;
    return new;
end;
$$;

drop trigger if exists on_st_trader_auth_user_created on auth.users;
create trigger on_st_trader_auth_user_created
    after insert on auth.users
    for each row execute procedure public.handle_new_st_trader_user();

grant select, update on public.profiles to authenticated;
