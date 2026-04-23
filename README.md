# Smart Campus Sensor & Room Management API

## Overview
This project is a RESTful backend API developed using JAX-RS (Jersey) and deployed on Apache Tomcat.

The system manages:
- Rooms
- Sensors
- Sensor Readings

## Github Repo 
https://github.com/chenulBimsath/smart-campus-api

## Base URL
http://localhost:8080/smart-campus-api/api/v1

## Run Instructions
1. mvn clean package
2. Copy WAR to Tomcat webapps
3. Start Tomcat
4. Open API in browser

## Endpoints

### Rooms
GET /rooms  
POST /rooms  
GET /rooms/{id}  
DELETE /rooms/{id}

### Sensors
GET /sensors  
POST /sensors  
GET /sensors/{id}  

### Filtering
GET /sensors?type=CO2  
GET /sensors?status=ACTIVE  

### Readings
GET /sensors/{id}/readings  
POST /sensors/{id}/readings  

## Status Codes
200 OK  
201 Created  
400 Bad Request  
403 Forbidden  
404 Not Found  
409 Conflict  
422 Unprocessable Entity  
500 Internal Server Error  

## Features
- REST API design
- Filtering
- Validation
- Error handling
- Logging
- In-memory storage



#  Coursework Questions & Answers

##  Q1: JAX-RS Resource Lifecycle
- JAX-RS creates a new instance per request (per-request lifecycle).  
- Instance variables are not shared between requests.  
- Shared data must be stored in static variables or collections.  
- ConcurrentHashMap is preferred for multi-threading.  

##  Q2: HATEOAS
- Provides links in API responses  
- Enables dynamic navigation  
- Reduces dependency on hardcoded URLs  

##  Q3: IDs vs Full Objects
- IDs -> smaller but needs extra calls  
- Full objects  ->  complete data in one response  

##  Q4: DELETE Idempotency
- Multiple DELETE calls result in same system state  
- Second call returns 404  

##  Q5: @Consumes Behaviour
- Accepts only JSON  
- Other formats return 415 error  

##  Q6: QueryParam vs PathParam
- QueryParam used for filtering  
- PathParam defines resource identity  

##  Q7: Sub-resource Locator
- Delegates nested paths  
- Improves modular design  

##  Q8: Why 422 instead of 404
- 422 -> valid request but wrong data  
- 404 -> resource not found  

##  Q9: Stack Trace Security Risk
- Reveals internal system details  
- Prevented using generic error responses  

##  Q10: Logging with Filters
- Centralized logging  
- Avoids repetition  
- Cleaner architecture  

---


## Author
Student Name: Chenul Bimsath Mallawathanthri - 20231842 , w2153474