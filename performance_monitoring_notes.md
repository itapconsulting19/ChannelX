# Infrastructure & Performance Monitoring Reference Guide

This document serves as a high-level reference for the tooling stack used to containerize, load-test, and monitor your Java Spring Boot application.

---

## 1. Docker & Docker Compose
**What it is:** A platform that uses OS-level virtualization to deliver software in packages called "containers."
**What it does here:** It hosts your underlying infrastructure (PostgreSQL, Prometheus, Grafana) so you don't have to install them manually on your Windows machine.

* **Image:** A lightweight, standalone, executable package of software (e.g., the official `postgres:15-alpine` image).
* **Container:** A running instance of an image. It is fully isolated from your host computer.
* **Volume:** A mechanism to save data persistently. If you delete a database container, a Volume ensures your actual data isn't destroyed.
* **Docker Compose:** A tool for defining and running multi-container Docker applications via a single `docker-compose.yml` file.

**Commands to remember:**
- `docker-compose up -d` : Start all services in the background.
- `docker-compose down` : Stop and remove the containers.

---

## 2. Spring Boot Actuator (The Internal Monitor)
**What it is:** A sub-project of Spring Boot that brings production-ready features to your application.
**What it does here:** It quietly monitors the inner workings of your Java application. 

* It exposes secure endpoints (like `/actuator/metrics`) that provide real-time reporting on CPU usage, Memory consumption, Garbage Collection pauses, active HTTP requests, and Database Connection Pool availability (HikariCP).
* **Is it a dashboard?** No. Actuator only produces raw, text-based data (usually in JSON format). It requires an external database to make sense of the data.

---

## 3. Prometheus (The Time-Series Database)
**What it is:** An open-source systems monitoring and alerting toolkit. 
**What it does here:** It acts as the bridge (or the database) between your Spring Boot app and your Dashboard.

* **How it works:** Prometheus uses a "pull" model. Every 5 seconds (as defined in `prometheus.yml`), Prometheus reaches out to `host.docker.internal:8080/actuator/prometheus` and scrapes the raw metrics.
* **Why we need it:** Actuator only knows what is happening *right now*. Prometheus saves that data to a timeline so you can look back and see what happened 10 minutes ago.

---

## 4. Grafana (The Dashboard)
**What it is:** A multi-platform open-source analytics and interactive visualization web application.
**What it does here:** It provides the beautiful UI. 

* Grafana connects directly to Prometheus (as a "Data Source"). 
* It takes the dense, unreadable metrics stored in Prometheus and translates them into live, colorful graphs, gauges, and tables. 
* You can import pre-built community dashboards (like JVM Micrometer Dashboard `4701`) so you don't have to build complex charts yourself.

---

## 5. Apache JMeter (The Load Generator)
**What it is:** Pure Java open-source software designed to load test functional behavior and measure performance.
**What it does here:** It is the "Attacker". It simulates thousands of users using your application simultaneously to see where your code breaks.

* **Threads:** In JMeter, a Thread represents a single virtual user. Setting 2,000 threads means 2,000 parallel connections hitting your API simultaneously.
* **Test Plan (.jmx files):** The configuration file where you define what URL to hit (`/api/users`), what HTTP method to use (`GET`), how many users to simulate, and how long the test should run.
* **The Goal:** You run JMeter to create intentional chaos, and then you look at Grafana to find out exactly which part of your system failed first under that pressure (was it the database? the Java memory? the CPU?).
