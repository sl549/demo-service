## Prerequisite 
* Java 21
* PostgreSQL 17
* Setup with DB user, DB password

## How to run the project
* Import the project 
* Run command 
``./gradlew clean build``
* Configure with Env variables 
  * DB_USER
  * DB_PWD
  * DB_URL
  * JWT_SECRET
  ```
  DB_PWD=<YOUR_DB_PWD>;DB_URL="<YOUR_DB_URL>";DB_USER=<YOUR_DB_USER;JWT_SECRET=<YOUR_JWT_SECRET
  ```
  * Helper command to generate JWT
  ```
  node -e "console.log(require('crypto').randomBytes(32).toString('hex'))"
  ```
  * Run ```with Gradle configuration as bootRun```