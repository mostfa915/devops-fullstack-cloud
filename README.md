# DevOps Manager – Full Stack & Cloud Project

<p align="center">
  <strong>A Full Stack application with a DevOps-oriented infrastructure</strong>
</p>

<p align="center">
  Java 21 · Spring Boot · Angular · PostgreSQL · Docker · Kubernetes · Terraform · Ansible
</p>

---

## Overview

**DevOps Manager** is a Full Stack application designed to manage projects through a web interface, supported by a containerized infrastructure and a DevOps toolchain.

The project combines a REST API built with Spring Boot, an Angular frontend, PostgreSQL persistence, containerization, Kubernetes deployment manifests, Infrastructure as Code and CI/CD automation.

It demonstrates the integration of application development and infrastructure automation in a single project.

## Architecture

```mermaid
flowchart TB
    USER[User / Browser]

    subgraph APP["Application Layer"]
        FRONT[Angular Frontend]
        BACK[Spring Boot REST API]
        DB[(PostgreSQL 16)]
    end

    subgraph DEVOPS["DevOps & Infrastructure"]
        DOCKER[Docker / Docker Compose]
        K8S[Kubernetes]
        TF[Terraform]
        ANS[Ansible]
    end

    subgraph MON["Monitoring & CI/CD"]
        ACT[Spring Boot Actuator]
        PROM[Prometheus]
        GRAF[Grafana]
        GHA[GitHub Actions]
        SONAR[SonarQube]
    end

    USER --> FRONT
    FRONT --> BACK
    BACK --> DB
    DOCKER --> FRONT
    DOCKER --> BACK
    DOCKER --> DB
    K8S --> FRONT
    K8S --> BACK
    K8S --> DB
    TF --> DEVOPS
    ANS --> DEVOPS
    BACK --> ACT
    ACT --> PROM
    PROM --> GRAF
    GHA --> SONAR
```

## Technology Stack

| Area | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 4 |
| Security | Spring Security, JWT, OAuth2 Resource Server |
| Persistence | Spring Data JPA, Hibernate, PostgreSQL |
| API | REST, SpringDoc OpenAPI |
| Frontend | Angular 22, TypeScript, RxJS |
| Web server | Nginx |
| Containers | Docker, Docker Compose |
| Orchestration | Kubernetes, Helm |
| Infrastructure as Code | Terraform |
| Configuration management | Ansible |
| CI/CD | GitHub Actions |
| Code quality | SonarQube |
| Monitoring | Spring Boot Actuator, Micrometer, Prometheus, Grafana |

## Application Features

### Authentication and Security
- User registration and login.
- JWT-based authentication.
- Spring Security configuration.
- Protected frontend routes.
- HTTP authentication interceptor.

### Project Management
- Project creation and management through REST endpoints.
- Project listing and dashboard interface.
- Dedicated service, repository, DTO and mapper layers.
- Centralized exception handling.

### API Documentation
The backend integrates SpringDoc OpenAPI for API documentation.

When the backend is running, the Swagger UI is expected at:

`http://localhost:8080/swagger-ui/index.html`

## Project Structure

```text
devops-fullstack-cloud/
│
├── .github/
│   └── workflows/
│       └── ci.yml
│
├── backend/
│   ├── src/
│   │   ├── main/java/com/devopsmanager/backend/
│   │   │   ├── auth/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── exception/
│   │   │   ├── mapper/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── test/
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/
│   ├── src/app/
│   │   ├── core/
│   │   │   ├── guards/
│   │   │   ├── interceptors/
│   │   │   └── services/
│   │   └── features/
│   │       ├── auth/
│   │       ├── dashboard/
│   │       └── projects/
│   ├── Dockerfile
│   └── package.json
│
├── ansible/
│   ├── inventory/
│   └── playbooks/
│
├── terraform/
│   └── main.tf
│
├── k8s/
│   ├── backend.yaml
│   ├── frontend.yaml
│   ├── postgres.yaml
│   └── backend-servicemonitor.yaml
│
├── kube-prometheus-stack/
├── docker-compose.yml
└── monitoring-values.yaml
```

## Getting Started

### Prerequisites

Install the following tools:

- Java 21
- Maven (or use the included Maven Wrapper)
- Node.js 22 and npm
- Docker and Docker Compose
- Git

### 1. Clone the repository

```bash
git clone https://github.com/mostfa915/devops-fullstack-cloud.git
cd devops-fullstack-cloud
```

### 2. Configure environment variables

Create a `.env` file in the project root:

```env
POSTGRES_DB=devops_manager
POSTGRES_USER=devops_user
POSTGRES_PASSWORD=change_me
JWT_SECRET=replace_with_a_secure_secret
```

Use a strong secret for JWT signing. Never commit your real `.env` file or credentials to GitHub.

### 3. Run with Docker Compose

The Docker Compose configuration uses the published application images.

```bash
docker compose pull
docker compose up -d
```

Check running containers:

```bash
docker compose ps
```

View application logs:

```bash
docker compose logs -f backend
```

The configured services are:

| Service | Port |
|---|---:|
| Frontend | 80 |
| Backend API | 8080 |
| PostgreSQL | 5432 (internal) |

The PostgreSQL data is persisted using a Docker named volume.

## Backend Development

```bash
cd backend
chmod +x mvnw
./mvnw clean verify
```

Run the application:

```bash
./mvnw spring-boot:run
```

The backend requires a PostgreSQL database and the corresponding Spring datasource and security configuration.

## Frontend Development

```bash
cd frontend
npm ci
npm start
```

Build the frontend:

```bash
npm run build
```

Run frontend tests:

```bash
npm test
```

The frontend development server uses the configured proxy file `proxy.conf.json`.

## Kubernetes Deployment

The repository contains Kubernetes manifests for:

- Backend Deployment and Service.
- Frontend Deployment and Service.
- PostgreSQL Deployment, Service and PersistentVolumeClaim.
- Backend ServiceMonitor.

Create the application namespace:

```bash
kubectl create namespace devops
```

Create the Kubernetes Secret using a properly configured local `.env` file:

```bash
kubectl create secret generic devops-secrets \
  --namespace devops \
  --from-env-file=.env
```

Apply the manifests:

```bash
kubectl apply -f k8s/postgres.yaml
kubectl apply -f k8s/backend.yaml
kubectl apply -f k8s/frontend.yaml
```

Check deployments and services:

```bash
kubectl get pods -n devops
kubectl get services -n devops
kubectl get deployments -n devops
```

**Note:** Verify the Kubernetes backend environment variable mapping and database configuration before deployment. The manifests and Docker Compose configuration should use consistent application settings.

## Infrastructure as Code

### Terraform

The `terraform/` directory contains AWS provider configuration and infrastructure resource definitions, including:

- S3 bucket.
- IAM user.
- EC2 instance.

The current provider configuration points to local service endpoints on port `4566`, rather than a standard live AWS endpoint.

Initialize and validate:

```bash
cd terraform
terraform init
terraform validate
terraform plan
```

Review the provider endpoints and resource configuration before applying any infrastructure changes. The current AMI value is a placeholder and must be replaced with a valid image ID for a real deployment.

### Ansible

The `ansible/` directory contains playbooks for server setup, infrastructure configuration, Docker and PostgreSQL tasks.

Example:

```bash
ansible-playbook -i ansible/inventory/hosts.ini \
  ansible/playbooks/server-info.yml
```

Check inventory and connection settings before executing playbooks against a server.

## Monitoring and Observability

The backend includes:

- Spring Boot Actuator.
- Micrometer Prometheus registry.
- Health endpoint used by container and Kubernetes health checks.
- Kubernetes ServiceMonitor manifest.

The repository also includes a `kube-prometheus-stack/` Helm chart directory and `monitoring-values.yaml` for monitoring configuration.

## CI/CD Pipeline

The GitHub Actions workflow is defined in:

`.github/workflows/ci.yml`

It includes:

1. Backend build and verification using Java 21 and Maven.
2. Frontend dependency installation and Angular build using Node.js 22.
3. SonarQube code analysis after the application build jobs.

The pipeline runs on pushes and pull requests targeting the `main` branch.

## Testing

Backend tests are located in:

`backend/src/test/java/`

Run them with:

```bash
cd backend
./mvnw test
```

Frontend test configuration and test files are located in:

`frontend/`

Run frontend tests with:

```bash
cd frontend
npm test
```

## Screenshots

Screenshots of the application can be added here to demonstrate the user interface and main features.

<!-- Add screenshots here when available. -->

## Future Improvements

- Add automated container image build and publishing to the CI/CD pipeline.
- Improve deployment automation.
- Extend monitoring dashboards and alerting.
- Add application screenshots and deployment documentation.
- Strengthen secrets and environment configuration management.

## Author

**Mostfa WARRAD**

Software Engineer – Full Stack & Cloud / DevOps

- GitHub: https://github.com/mostfa915
- LinkedIn: https://linkedin.com/in/mostfa-warad
- Portfolio: https://mostfa915.github.io/

---

<p align="center">
  Built with Java, Angular and DevOps technologies.
</p>
