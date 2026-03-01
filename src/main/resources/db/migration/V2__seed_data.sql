insert into cities (id, name, state, country, active, created_at, updated_at) values
('11111111-1111-1111-1111-111111111111', 'Andijan', 'Andijan Region', 'UZ', true, current_timestamp, current_timestamp),
('22222222-2222-2222-2222-222222222222', 'Tashkent', 'Tashkent', 'UZ', true, current_timestamp, current_timestamp),
('33333333-3333-3333-3333-333333333333', 'Samarkand', 'Samarkand Region', 'UZ', true, current_timestamp, current_timestamp);

insert into lanes (id, from_city_id, to_city_id, created_at, updated_at) values
('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', current_timestamp, current_timestamp),
('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2', '22222222-2222-2222-2222-222222222222', '33333333-3333-3333-3333-333333333333', current_timestamp, current_timestamp);

insert into drivers (id, full_name, phone, active, vehicle_capacity, created_at, updated_at) values
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb1', 'Azizbek Haydarov', '+998901110001', true, 6, current_timestamp, current_timestamp),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb2', 'Dilshod Karimov', '+998901110002', true, 4, current_timestamp, current_timestamp);

insert into driver_lanes (id, driver_id, lane_id) values
('cccccccc-cccc-cccc-cccc-ccccccccccc1', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb1', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1'),
('cccccccc-cccc-cccc-cccc-ccccccccccc2', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb2', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1'),
('cccccccc-cccc-cccc-cccc-ccccccccccc3', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb2', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2');

insert into riders (id, full_name, phone, created_at, updated_at) values
('dddddddd-dddd-dddd-dddd-ddddddddddd1', 'Alisher Rasulov', '+998935550001', current_timestamp, current_timestamp),
('dddddddd-dddd-dddd-dddd-ddddddddddd2', 'Madina Ortiqova', '+998935550002', current_timestamp, current_timestamp),
('dddddddd-dddd-dddd-dddd-ddddddddddd3', 'Sardor Ergashev', '+998935550003', current_timestamp, current_timestamp);
