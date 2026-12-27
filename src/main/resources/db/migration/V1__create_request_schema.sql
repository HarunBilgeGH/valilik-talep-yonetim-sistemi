CREATE SEQUENCE request_number_seq;

CREATE TABLE departments (
    id text PRIMARY KEY,
    name text NOT NULL,
    active boolean NOT NULL
);
CREATE UNIQUE INDEX unique_department ON departments (lower(name));

CREATE TABLE app_users (
    id text PRIMARY KEY,
    username text NOT NULL,
    password_hash text NOT NULL,
    full_name text NOT NULL,
    role text NOT NULL,
    department_id text NOT NULL REFERENCES departments,
    active boolean NOT NULL
);
CREATE UNIQUE INDEX unique_username ON app_users (lower(username));

CREATE TABLE requests (
    id text PRIMARY KEY,
    version bigint NOT NULL,
    request_number text UNIQUE NOT NULL,
    title text NOT NULL,
    description text NOT NULL,
    category text NOT NULL,
    priority text NOT NULL,
    status text NOT NULL,
    created_by_id text NOT NULL REFERENCES app_users,
    assigned_to_id text REFERENCES app_users,
    department_id text NOT NULL REFERENCES departments,
    created_at timestamp NOT NULL,
    updated_at timestamp NOT NULL,
    deadline timestamp NOT NULL,
    completed_at timestamp
);
CREATE UNIQUE INDEX unique_active_title ON requests (created_by_id, lower(title))
    WHERE status NOT IN ('COMPLETED','REJECTED','CANCELLED');
CREATE INDEX assigned_requests ON requests (assigned_to_id);

CREATE TABLE comments (
    id text PRIMARY KEY,
    request_id text NOT NULL REFERENCES requests,
    text text NOT NULL,
    author_id text NOT NULL REFERENCES app_users,
    created_at timestamp NOT NULL
);
CREATE INDEX request_comments ON comments (request_id);

CREATE TABLE status_history (
    id text PRIMARY KEY,
    request_id text NOT NULL REFERENCES requests,
    old_status text NOT NULL,
    new_status text NOT NULL,
    changed_by_id text NOT NULL REFERENCES app_users,
    changed_at timestamp NOT NULL,
    explanation text
);
CREATE INDEX request_history ON status_history (request_id);

CREATE TABLE notifications (
    id text PRIMARY KEY,
    receiver_id text NOT NULL REFERENCES app_users,
    type text NOT NULL,
    message text NOT NULL,
    created_at timestamp NOT NULL,
    is_read boolean NOT NULL
);
CREATE INDEX receiver_notifications ON notifications (receiver_id);
