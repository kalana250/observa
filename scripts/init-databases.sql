-- Create all databases
CREATE DATABASE observa_auth;
CREATE DATABASE observa_metrics;
CREATE DATABASE observa_alerts;
CREATE DATABASE observa_containers;

-- Grant permissions
GRANT ALL PRIVILEGES ON DATABASE observa_auth TO observa_user;
GRANT ALL PRIVILEGES ON DATABASE observa_metrics TO observa_user;
GRANT ALL PRIVILEGES ON DATABASE observa_alerts TO observa_user;
GRANT ALL PRIVILEGES ON DATABASE observa_containers TO observa_user;