# DevOps Infrastructure Implementation Plan

This plan outlines the steps to set up the complete DevOps pipeline, Kubernetes orchestration, and monitoring as per your handwritten notes and requirements.

## ⚠️ User Review Required

Please review the following plan. Setting up Kubernetes (kubeadm), Jenkins, SonarQube, Prometheus, and Grafana locally can be extremely resource-intensive. Ensure your machine has sufficient RAM (at least 16GB, preferably 32GB) and CPU cores. 

Also, please confirm your **DockerHub username** and ensure you have a **SonarQube server** ready (or I can set one up via Docker).

## ❓ Open Questions

1.  **DockerHub Credentials**: I will need your DockerHub credentials configured in Jenkins to push images. Do you want me to set up a mock pipeline first, or will you provide the credentials manually in Jenkins?
2.  **SonarQube**: Do you already have a SonarQube server running, or should I add a SonarQube container to our `docker-compose` setup?
3.  **Kubernetes Environment**: Setting up `kubeadm` inside WSL can be tricky due to systemd and networking limitations in WSL2. An alternative is using `minikube` or `kind`, which are standard for local development. Would you prefer `minikube`/`kind` for a smoother experience, or strictly `kubeadm`? (Note: Your notes mention `kubeadm: VM locale`, which typically implies a separate Virtual Machine, but you also mentioned using WSL).
4.  **GitHub Push**: You requested pushing to your GitHub repository. Since I don't have your SSH keys or personal access tokens, you will need to execute the final `git push` command, or provide a token securely.

## Proposed Architecture & Workflow

1.  **CI Pipeline (Jenkins)**:
    *   **Trigger**: Manual or Webhook.
    *   **Stage 1: Checkout**: Pull code from GitHub.
    *   **Stage 2: Unit Tests & JaCoCo**: Run `mvn clean test` to generate JaCoCo coverage reports.
    *   **Stage 3: SonarQube**: Run `mvn sonar:sonar` for static analysis.
    *   **Stage 4: Build**: Create the executable `.jar` file.
    *   **Stage 5: Docker Build & Push**: Build the Docker image using the `Dockerfile` and push it to DockerHub.
    *   **Post-Action**: Trigger the CD pipeline on success.

2.  **CD Pipeline (Jenkins)**:
    *   **Trigger**: Automatically triggered by CI success.
    *   **Action**: Deploy the new image to the Kubernetes cluster using `kubectl apply`.

3.  **Kubernetes Orchestration**:
    *   Create Deployment and Service YAML files.
    *   Scale replicas: 14 Backend Pods, 14 Database Pods, 1 Frontend Pod. (Note: Running 14 DB replicas usually requires a StatefulSet or Galera cluster; for simplicity, we will create the deployments as requested).

4.  **Monitoring**:
    *   Deploy Prometheus and Grafana to supervise the cluster, backend, and frontend.

## Implementation Steps

### Phase 1: Tooling & Configuration Setup
1.  **Jenkins**: Set up Jenkins via Docker on port `8081` (since 8080 is used by Keycloak/others).
2.  **SonarQube**: Set up SonarQube via Docker on port `9000`.
3.  **Maven Configuration**: Update the `pom.xml` files (e.g., in `Certifications-Service` and `portfolio-service`) to include the **JaCoCo** plugin.

### Phase 2: Jenkins Pipelines
1.  Create `Jenkinsfile-CI` for the Certification Service.
2.  Create `Jenkinsfile-CD` for the Certification Service.
3.  Configure the pipelines to link together (CI triggers CD).

### Phase 3: Kubernetes Manifests
1.  Create a `k8s/` directory.
2.  Write `backend-deployment.yaml` (14 replicas).
3.  Write `db-deployment.yaml` (14 replicas).
4.  Write `frontend-deployment.yaml` (1 replica).

### Phase 4: Monitoring
1.  Create deployment files for Prometheus and Grafana.

## Verification Plan
1.  Verify Jenkins is running on `http://localhost:8081`.
2.  Verify SonarQube is running on `http://localhost:9000`.
3.  Run a test build of the CI pipeline in Jenkins and ensure it successfully executes unit tests, generates a JaCoCo report, and passes the SonarQube gate.
4.  Apply Kubernetes manifests locally and check pod status (`kubectl get pods`).
