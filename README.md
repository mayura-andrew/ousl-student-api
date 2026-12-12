# OUSL Student Management Microservice (AWS Cloud & DevSecOps Lab)

Spring Boot 3 (Java 17) REST API connecting over SSL/TLS to Amazon RDS PostgreSQL, packaged via a multi-stage non-root `Dockerfile`, and automated with GitHub Actions, SonarCloud SAST, Aquasecurity Trivy, and Amazon ECR.

## 1. Local Verification
```bash
mvn clean verify
```

## 2. Configure SonarCloud & GitHub Secrets
1. Import this private repository into [SonarCloud](https://sonarcloud.io) and disable **Automatic Analysis** under **Administration -> Analysis Method**.
2. Update `sonar.projectKey` and `sonar.organization` inside `sonar-project.properties`.
3. Add the following repository secrets in GitHub (**Settings -> Secrets and variables -> Actions**):
   - `AWS_ACCESS_KEY_ID`
   - `AWS_SECRET_ACCESS_KEY`
   - `AWS_REGION` (e.g., `ap-southeast-2`)
   - `ECR_REPOSITORY` (e.g., `ousl-student-api`)
   - `SONAR_TOKEN`
4. Push to `main` to trigger `.github/workflows/devsecops.yml`.

## 3. Deploy Container on EC2 (`ousl-app-server`)
```bash
# Authenticate Docker on EC2 to Amazon ECR
aws ecr get-login-password --region ap-southeast-2 | \
  docker login --username AWS --password-stdin <AWS_ACCOUNT_ID>.dkr.ecr.ap-southeast-2.amazonaws.com

# Pull and run the validated image tagged with your Git commit SHA
docker run -d --name student-api -p 8080:8080 \
  -e DB_HOST=<YOUR_RDS_ENDPOINT> \
  -e DB_NAME=studentdb \
  -e DB_USER=postgres \
  -e DB_PASSWORD=<YOUR_RDS_PASSWORD> \
  <AWS_ACCOUNT_ID>.dkr.ecr.ap-southeast-2.amazonaws.com/ousl-student-api:<GIT_COMMIT_SHA>

# Verify non-root execution and RDS database health
docker exec student-api whoami
curl http://localhost:8080/actuator/health
```
