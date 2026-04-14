INSERT INTO users (
    account_locked,
    created_at,
    email,
    email_verified,
    enabled,
    failed_login_attempts,
    password,
    role,
    updated_at
)
SELECT
    false,
    NOW(),
    'superadmin@raynx.com',
    true,
    true,
    0,
    '$2a$10$7QJ5kK9QYzF1WQw8QyY7pOe6WQJz0kFQZyQJzQyQJzQyQJzQyQJzQ',
    'SUPER_ADMIN',
    NOW()
    WHERE NOT EXISTS (
  SELECT 1 FROM users WHERE email = 'superadmin@raynx.com'
);