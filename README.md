# OUSL Student Management Microservice (AWS Cloud & DevSecOps Lab)

Spring Boot 4 (Java 17) REST API connecting over SSL/TLS to Amazon RDS PostgreSQL, packaged via a multi-stage non-root `Dockerfile`, and automated with GitHub Actions, SonarCloud SAST, Aquasecurity Trivy, and Amazon ECR.

## 1. Local Verification
```bash
mvn clean verify
```

## 2. Configure SonarCloud & GitHub Secrets
1. Import this private repository into [SonarCloud](https://sonarcloud.io) and disable **Automatic Analysis** under **Administration -> Analysis Method**.
2. Update `sonar.projectKey` and `sonar.organization` in the `<properties>` section of `pom.xml`.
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

## 4. View Container Logs with Dozzle
[Dozzle](https://dozzle.dev) is a lightweight, read-only web UI for live Docker logs. Run it on the same EC2 host as `student-api`:
```bash
docker run -d --name dozzle --restart unless-stopped \
  -p 127.0.0.1:8888:8080 \
  -v /var/run/docker.sock:/var/run/docker.sock:ro \
  amir20/dozzle:v11.6.2
```

Dozzle is bound to `127.0.0.1` so it is **not** exposed to the internet (logs can contain sensitive data). Open it from your machine through an SSH tunnel:
```bash
ssh -i <your-key.pem> -L 8888:localhost:8888 ec2-user@<EC2_PUBLIC_IP>
```
Then browse to http://localhost:8888 and select the `student-api` container.
