# Zyndex Developer Guide: JWT Tokens, Swagger UI & Cloud Eureka Access

This guide explains how to:
1. **View and inspect JWT tokens** during authentication (login/registration) and CRUD operations in the browser.
2. **Access and view the Eureka Service Discovery Dashboard** in the Oracle Cloud deployment.
3. **Use Swagger / OpenAPI UI** to test endpoints and pass the JWT bearer token.

---

## 1. How to View JWT Tokens During Login and CRUD Operations

When an authorized user logs into Zyndex, the backend authentication service (`auth-service`) generates an HMAC-SHA256 signed JSON Web Token (JWT). The frontend stores this token and sends it with every API request.

### Method A: Browser Developer Tools (Instant & Easiest)
You do not need to change any code to view your token in real-time:

1. Open your browser and go to your Zyndex application (e.g. `http://130.61.247.196` or `https://zyndex-ms.vercel.app`).
2. Press **`F12`** (or right-click anywhere and select **Inspect**) to open Browser Developer Tools.
3. **During Login / Registration**:
   - Go to the **Application** (or **Storage** in Firefox) tab.
   - In the left sidebar, expand **Local Storage** -> `http://...` (or your domain).
   - Look for the key named **`auth_token`**.
   - The value is your full live JWT token (e.g., `eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...`).
4. **During CRUD Operations (Create, Read, Update, Delete)**:
   - Switch to the **Network** tab in Developer Tools.
   - Filter by **`Fetch/XHR`**.
   - Perform any action on the website (uploading a textbook, creating a review, updating a profile, approving a payment).
   - Click on the corresponding network request (e.g. `POST /api/resources`, `PUT /api/users/profile`, `GET /api/payments`).
   - In the **Headers** sub-tab under **Request Headers**, locate:
     ```http
     Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
     ```
   - This shows the token being transmitted to authenticate that CRUD operation.

### Method B: Decoding the JWT Payload
To see what user ID, email, role, and expiration timestamp are encoded inside the token:
1. Copy the token string from `auth_token`.
2. Open [jwt.io](https://jwt.io) or run the following in your browser console:
   ```javascript
   const token = localStorage.getItem('auth_token');
   if (token) {
     const payload = JSON.parse(atob(token.split('.')[1]));
     console.log("Current User Claims & Token:", payload);
   } else {
     console.log("No user currently logged in.");
   }
   ```
3. You will see the decoded JSON structure:
   ```json
   {
     "sub": "1",
     "email": "user@example.com",
     "role": "STUDENT",
     "name": "John Doe",
     "iat": 1732800000,
     "exp": 1732886400
   }
   ```

---

## 2. How to See the Eureka Server Dashboard in Cloud Deployment

In the production deployment, Eureka Server runs in container `zyndex-eureka` on port `8761`. Because we hardened security, port `8761` is securely bound to the server's loopback (`127.0.0.1:8761`) so it is not exposed publicly to hackers on the internet.

You can view the full live Eureka Dashboard on your local laptop using an **SSH Tunnel**:

### Step 1: Run the SSH Port Forwarding Command
On your local laptop (PowerShell or Terminal), run:

```bash
ssh -i "d:\ssh-key-2026-11-18.key" -L 8761:127.0.0.1:8761 ubuntu@130.61.247.196
```

*(Keep this terminal window open while you want to view Eureka).*

### Step 2: Open in Your Local Web Browser
Open your browser on your laptop and navigate to:
```
http://localhost:8761
```

You will see the official **Spring Cloud Eureka Dashboard**:
- **System Status**: Environment, uptime, and memory usage.
- **DS Replicas**: Service discovery replica instances.
- **Instances Currently Registered with Eureka**:
  - `AUTH-SERVICE`
  - `CONTENT-SERVICE`
  - `ACCESS-SERVICE`
  - `USAGE-SERVICE`
  - `SUBSCRIPTION-SERVICE`
  - `API-GATEWAY`

---

## 3. How to Use Swagger UI to Inspect APIs and Test with JWT

To view Swagger UI with interactive API documentation and token authentication:

### Where Swagger UI Sits in Spring Boot Microservices
In Spring Boot 3.x, OpenAPI & Swagger UI is provided by the standard `springdoc-openapi-starter-webmvc-ui` dependency.

When added to any microservice (or centralized in the API Gateway):
- Swagger UI is accessed at: `http://<host>:<port>/swagger-ui/index.html`
- OpenAPI JSON specification is at: `http://<host>:<port>/v3/api-docs`

### How to Authenticate with JWT in Swagger UI
1. Click the green **Authorize** (lock icon) button at the top right of the Swagger UI page.
2. Under `BearerAuth`, paste your JWT token obtained from `localStorage.getItem('auth_token')`.
3. Click **Authorize** and then **Close**.
4. Every subsequent request ("Try it out" -> "Execute") on any CRUD endpoint will automatically attach:
   ```http
   Authorization: Bearer <your_jwt_token>
   ```
5. You can now execute GET, POST, PUT, DELETE endpoints and view request/response headers and JSON payloads directly.
