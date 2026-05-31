INSERT INTO users (email, password_hash, display_name, role)
VALUES
    ('user@example.com', 'demo-password-hash', 'Demo User', 'USER'),
    ('owner@example.com', 'demo-password-hash', 'Demo Owner', 'BAR_OWNER'),
    ('admin@example.com', 'demo-password-hash', 'Demo Admin', 'ADMIN');

INSERT INTO bars (name, description, address, latitude, longitude, opening_hours, owner_id)
VALUES
    ('Demo Bar', 'Example bar for development', 'Krakow, Rynek Glowny 1', 50.061430, 19.936580, '12:00-02:00', 2);

INSERT INTO events (bar_id, title, description, start_time, end_time, category, max_participants, status)
VALUES
    (
        1,
        'Quiz Night',
        'Demo event for participation testing',
        CURRENT_TIMESTAMP + INTERVAL '7 days',
        CURRENT_TIMESTAMP + INTERVAL '7 days' + INTERVAL '2 hours',
        'QUIZ',
        3,
        'ACTIVE'
    );