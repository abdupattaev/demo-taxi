alter table ride_requests add column fare_amount_uzs bigint;
update ride_requests set fare_amount_uzs = 0 where fare_amount_uzs is null;
alter table ride_requests alter column fare_amount_uzs set not null;
