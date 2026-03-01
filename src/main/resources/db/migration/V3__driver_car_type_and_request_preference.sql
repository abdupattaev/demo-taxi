alter table drivers add column car_type varchar(30);
update drivers set car_type = 'SEDAN' where id = 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb1';
update drivers set car_type = 'VAN' where id = 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb2';
update drivers set car_type = 'SEDAN' where car_type is null;
alter table drivers alter column car_type set not null;

alter table ride_requests add column preferred_car_type varchar(30);
