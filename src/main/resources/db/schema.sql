CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255),
    created_at DATETIME
);

CREATE TABLE IF NOT EXISTS destinations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    country VARCHAR(100),
    state VARCHAR(100),
    category VARCHAR(50),
    description TEXT,
    highlights TEXT,
    attractions TEXT,
    things_to_do TEXT,
    local_food TEXT,
    best_time VARCHAR(100),
    weather VARCHAR(50),
    recommended_days INT,
    budget_min INT,
    budget_max INT,
    accommodation_cost INT,
    food_cost INT,
    transport_cost INT,
    image_url VARCHAR(500),
    latitude DOUBLE,
    longitude DOUBLE,
    tips TEXT,
    created_at DATETIME,
    UNIQUE KEY uk_dest_name (name)
);

CREATE TABLE IF NOT EXISTS user_preferences (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    origin VARCHAR(100),
    budget INT,
    travel_days INT,
    travel_companion VARCHAR(50),
    destination_type VARCHAR(50),
    weather VARCHAR(50),
    experience VARCHAR(50),
    distance VARCHAR(50),
    created_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS recommendations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    destination_id BIGINT,
    score INT,
    explanation TEXT,
    created_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (destination_id) REFERENCES destinations(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS saved_destinations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    destination_id BIGINT,
    saved_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (destination_id) REFERENCES destinations(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_dest (user_id, destination_id)
);

CREATE TABLE IF NOT EXISTS itineraries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    destination_id BIGINT,
    travel_days INT,
    total_cost INT,
    plan TEXT,
    created_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (destination_id) REFERENCES destinations(id) ON DELETE CASCADE
);