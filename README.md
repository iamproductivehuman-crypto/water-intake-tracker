# Smart Water Intake Tracker

Spring Boot 4.1, Java 21, Maven, Thymeleaf, Spring Security and MySQL.
The pages and the backend are one application.

## Features

Users: register and sign in (no OTP), log water, remove entries, daily goal with a
suggestion from body weight, reminders, 7 day chart, streak, 30 day history,
CSV download, password change.

Admins: overview of today's activity, user search, per-user history, disable,
enable and delete users, password change.

## Run locally

Needs JDK 21, Maven 3.9 and a running MySQL server.

    export MYSQLUSER=root
    export MYSQLPASSWORD=your_password
    mvn spring-boot:run

Open http://localhost:8080. The `water_tracker` database and its tables are created
automatically.

## Deploy on Railway

1. Push this folder to a GitHub repository. `pom.xml` and `Dockerfile` must be at
   the repository root.
2. In Railway, create a new project and add a MySQL database.
3. In the same project, add a service from your GitHub repository.
4. Open the app service, go to Variables and add the following. Replace `MySQL`
   if your database service has a different name.

        MYSQLHOST=${{MySQL.MYSQLHOST}}
        MYSQLPORT=${{MySQL.MYSQLPORT}}
        MYSQLUSER=${{MySQL.MYSQLUSER}}
        MYSQLPASSWORD=${{MySQL.MYSQLPASSWORD}}
        MYSQLDATABASE=${{MySQL.MYSQLDATABASE}}
        ADMIN_MASTER_PASSWORD=admin@123
        APP_TIMEZONE=Asia/Kolkata

5. Deploy, then go to Settings, Networking and generate a domain.

## Create the first admin

Open `/admin/register` (also linked from the sign in page) and enter the master
password.

## Before making the site public

- Change `ADMIN_MASTER_PASSWORD`. Anyone who knows it can create an admin who can
  see and delete user accounts.
- There is no limit on repeated sign in or master password attempts.
- There is no forgotten password flow, because no email or OTP service is used.
