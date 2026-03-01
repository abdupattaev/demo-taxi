create table cities (
    id uuid primary key,
    name varchar(120) not null,
    state varchar(120),
    country varchar(120) not null,
    active boolean not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table lanes (
    id uuid primary key,
    from_city_id uuid not null references cities(id),
    to_city_id uuid not null references cities(id),
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    constraint uk_lane_from_to unique(from_city_id, to_city_id)
);

create table drivers (
    id uuid primary key,
    full_name varchar(150) not null,
    phone varchar(40) not null,
    active boolean not null,
    vehicle_capacity int not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table driver_lanes (
    id uuid primary key,
    driver_id uuid not null references drivers(id),
    lane_id uuid not null references lanes(id),
    constraint uk_driver_lane unique(driver_id, lane_id)
);

create table riders (
    id uuid primary key,
    full_name varchar(150) not null,
    phone varchar(40) not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table ride_requests (
    id uuid primary key,
    rider_id uuid not null references riders(id),
    lane_id uuid not null references lanes(id),
    pickup_address varchar(255) not null,
    dropoff_address varchar(500) not null,
    desired_departure_time timestamp with time zone not null,
    seats int not null,
    status varchar(30) not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table trips (
    id uuid primary key,
    lane_id uuid not null references lanes(id),
    driver_id uuid references drivers(id),
    departure_time timestamp with time zone not null,
    status varchar(30) not null,
    capacity_seats int not null,
    min_to_confirm_seats int not null,
    max_seats int not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table trip_stops (
    id uuid primary key,
    trip_id uuid not null references trips(id),
    ride_request_id uuid not null references ride_requests(id),
    pickup_order int,
    dropoff_order int,
    seats int not null,
    constraint uk_trip_stop_ride_request unique(ride_request_id)
);

create unique index uk_lanes_from_to on lanes(from_city_id, to_city_id);
create index idx_ride_requests_lane_time_status on ride_requests(lane_id, desired_departure_time, status);
create index idx_trips_lane_time_status on trips(lane_id, departure_time, status);
create index idx_trip_stops_trip on trip_stops(trip_id);
