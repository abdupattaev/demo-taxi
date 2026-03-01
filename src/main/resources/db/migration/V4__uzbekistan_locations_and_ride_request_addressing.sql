create table uz_regions (
    id uuid primary key,
    name_uz varchar(160) not null,
    name_en varchar(160) not null,
    name_ru varchar(160),
    type varchar(30) not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    constraint uk_uz_regions_name_uz unique(name_uz),
    constraint uk_uz_regions_name_en unique(name_en)
);

create table uz_districts (
    id uuid primary key,
    region_id uuid not null references uz_regions(id),
    name_uz varchar(160) not null,
    name_en varchar(160) not null,
    name_ru varchar(160),
    type varchar(30) not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    constraint uk_uz_districts_region_name_uz unique(region_id, name_uz)
);

create index idx_uz_districts_region on uz_districts(region_id);
create index idx_uz_districts_type on uz_districts(type);

alter table ride_requests
    add column pickup_region_id uuid references uz_regions(id);
alter table ride_requests
    add column pickup_district_id uuid references uz_districts(id);
alter table ride_requests
    add column pickup_street varchar(255);
alter table ride_requests
    add column pickup_address_type varchar(30);

alter table ride_requests
    add column dropoff_region_id uuid references uz_regions(id);
alter table ride_requests
    add column dropoff_district_id uuid references uz_districts(id);
alter table ride_requests
    add column dropoff_street varchar(255);
alter table ride_requests
    add column dropoff_address_type varchar(30);
