-- Schema para el microservicio Client Service
-- Base de datos para información de clientes

-- Eliminación de tablas existentes (en orden correcto por dependencias)
DROP TABLE IF EXISTS client_audit;
DROP TABLE IF EXISTS clients;

-- Tabla principal de clientes
CREATE TABLE clients (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         unique_code VARCHAR(255) NOT NULL UNIQUE,
                         first_name VARCHAR(255) NOT NULL,
                         last_name VARCHAR(255) NOT NULL,
                         document_type VARCHAR(10) NOT NULL,
                         document_number VARCHAR(20) NOT NULL UNIQUE,
                         active BOOLEAN DEFAULT TRUE,
                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Tabla de auditoría para tracking de cambios
CREATE TABLE client_audit (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              client_id BIGINT NOT NULL,
                              action VARCHAR(50) NOT NULL,
                              old_values JSON,
                              new_values JSON,
                              tracking_id VARCHAR(100),
                              user_id VARCHAR(100),
                              timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                              FOREIGN KEY (client_id) REFERENCES clients(id)
);

-- Índices para optimización de consultas
CREATE INDEX idx_clients_unique_code ON clients(unique_code);
CREATE INDEX idx_clients_document_number ON clients(document_number);
CREATE INDEX idx_clients_active ON clients(active);
CREATE INDEX idx_clients_created_at ON clients(created_at);
CREATE INDEX idx_client_audit_client_id ON client_audit(client_id);
CREATE INDEX idx_client_audit_tracking_id ON client_audit(tracking_id);

