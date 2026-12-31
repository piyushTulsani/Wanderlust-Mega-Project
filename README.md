# Wanderlust DevSecOps: CI/CD and GitOps on AWS EKS

![Last commit](https://img.shields.io/github/last-commit/piyushTulsani/Wanderlust-Mega-Project) ![Repo size](https://img.shields.io/github/repo-size/piyushTulsani/Wanderlust-Mega-Project)

End-to-end deployment of Wanderlust, a three-tier MERN travel blog (with Redis), on Amazon EKS. One Jenkins build scans the code, builds and pushes Docker images, updates the Kubernetes manifests in Git, and Argo CD rolls the change out to the cluster.

> The AWS infrastructure has been destroyed to avoid cost. The screenshots below show the working setup.

## Pipeline flow

![Animated CI/CD pipeline](pipeline.svg)

## Tech stack

| Area | Tools |
|---|---|
| Infrastructure | Terraform, AWS EC2, IAM, eksctl |
| CI/CD | Jenkins with a Shared Library, Argo CD (GitOps) |
| Code quality and security | SonarQube, Trivy (filesystem scan) |
| Containers and orchestration | Docker, Docker Hub, Kubernetes on EKS |
| Monitoring | Prometheus, Grafana (kube-prometheus-stack via Helm) |
| Notification | Gmail SMTP from Jenkins |

## Architecture

- **Jenkins controller (EC2):** Jenkins and SonarQube (in Docker).
- **Jenkins agent (EC2):** inbound WebSocket agent with Docker and Trivy.
- **EKS cluster:** two managed nodes running frontend, backend, MongoDB and Redis.

## What I did

- Provisioned the Jenkins controller and agent with Terraform.
- Configured a Jenkins Shared Library and credentials for Docker Hub, GitHub and SonarQube.
- Built the CI job ([ci-pipeline.groovy](ci-pipeline.groovy)) and the CD job ([GitOps/Jenkinsfile](GitOps/Jenkinsfile)). A successful CI run triggers CD automatically.
- Deployed the app through Argo CD with automated sync.
- Added cluster monitoring with Prometheus and Grafana.
- Accessed Jenkins, SonarQube, Argo CD and Grafana through SSH tunnels.

## Problems I solved

| Problem | Fix |
|---|---|
| Jenkins SSH agent launch failed; agent logged `parse key: invalid format` | Switched to an inbound agent over WebSocket, run as a systemd service |
| CD `git push` failed with `403` | Corrected the GitHub token used by Jenkins |
| EKS cluster was active but had no nodes | Created the managed nodegroup separately |
| Leftover CloudFormation stack failed to delete | Removed the orphaned security group blocking the VPC |

## Screenshots

### Application
![Application](screenshots/app.png)

### Jenkins CI
![Jenkins CI](screenshots/jenkins-ci.png)

### Jenkins CD
![Jenkins CD](screenshots/jenkins-cd.png)

### SonarQube
Static code analysis ran in the CI pipeline on every build.

### Argo CD
![Argo CD](screenshots/argocd.png)

### Grafana
![Grafana](screenshots/grafana.png)

### Email notification
![Email](screenshots/email.png)

## Known limitations and next steps

- OWASP Dependency-Check is configured but was not enabled in the pipeline runs.
- Trivy scans the filesystem only, not the built images, and does not fail the build.
- The SonarQube quality gate does not abort the pipeline.
- The application URL was set by hand from the node public IP. A load balancer with a domain would remove this step.
- The lab used a broad IAM role; a real setup needs least privilege.
