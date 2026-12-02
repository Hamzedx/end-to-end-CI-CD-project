curl -i http://localhost:8081/actuator/health
curl -i http://localhost:8082/actuator/health
curl -i http://localhost:8083/actuator/health
curl -i http://localhost:8084/actuator/health

curl -i -X POST http://localhost:8080/api/jobs \
-H "Content-Type: application/json" \
-d '{
  "companyId": 99999,
  "title": "DevOps Engineer",
  "description": "Docker, Kubernetes and AWS",
  "location": "Remote",
  "employmentType": "FULL_TIME"
}'

curl -i -X POST http://localhost:8080/api/companies \
-H "Content-Type: application/json" \
-d '{
  "name": "Tech Corp",
  "email": "hr@techcorp.com",
  "website": "https://techcorp.com",
  "description": "Software Engineering Company"
}'

curl -i -X POST http://localhost:8080/api/jobs \
-H "Content-Type: application/json" \
-d '{
  "companyId": 1,
  "title": "DevOps Engineer",
  "description": "Docker, Kubernetes and AWS",
  "location": "Remote",
  "employmentType": "FULL_TIME"
}'

curl -i -X POST http://localhost:8081/api/users \
-H "Content-Type: application/json" \
-d '{
  "fullName": "Mohamed Elsayed",
  "email": "mohamed.test@example.com",
  "title": "DevOps Engineer"
}'


curl -i http://localhost:8081/api/users
curl -i http://localhost:8080/api/companies
curl -i http://localhost:8080/api/jobs


curl -i -X POST http://localhost:8084/api/applications \
-H "Content-Type: application/json" \
-d '{
  "userId": 1,
  "jobId": 1
}'


curl -i http://localhost:8084/api/applications

curl -i -X PATCH "http://localhost:8084/api/applications/1/status?status=IN_REVIEW"

curl -i -X POST http://localhost:8084/api/applications \
-H "Content-Type: application/json" \
-d '{"userId":99999,"jobId":1}'
