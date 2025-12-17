# Spring Security JWT - API Testing Guide

## Postman Collection

The `Postman_Collection_SpringSecurity_JWT.json` file contains all the endpoints to test the authentication system.

## How to Import in Postman

1. Open Postman
2. Click on **Import** button (top left)
3. Select the `Postman_Collection_SpringSecurity_JWT.json` file
4. Click **Import**

## Available Endpoints

### Authentication Endpoints

#### 1. Sign Up (Register)
- **URL**: `POST http://localhost:8000/api/auth/signup`
- **Body** (JSON):
```json
{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "password123",
    "roles": ["user"]
}
```

**Available Roles**:
- `"user"` - Regular user role
- `"mod"` - Moderator role
- `"admin"` - Administrator role
- You can assign multiple roles: `["user", "mod", "admin"]`

**Response** (Success):
```json
{
    "message": "User registered successfully!"
}
```

#### 2. Sign In (Login)
- **URL**: `POST http://localhost:8000/api/auth/signin`
- **Body** (JSON):
```json
{
    "username": "john_doe",
    "password": "password123"
}
```

**Response** (Success):
```json
{
    "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
    "tokenType": "Bearer",
    "id": 1,
    "username": "john_doe",
    "email": "john@example.com",
    "roles": ["ROLE_USER"]
}
```

### Test Endpoints (Protected)

#### 1. Public Access
- **URL**: `GET http://localhost:8000/api/test/all`
- **Authentication**: Not required
- **Response**: `"Public Content."`

#### 2. User Access
- **URL**: `GET http://localhost:8000/api/test/user`
- **Authentication**: Required (USER, MODERATOR, or ADMIN role)
- **Header**: `Authorization: Bearer {jwt_token}`
- **Response**: `"User Content."`

#### 3. Moderator Access
- **URL**: `GET http://localhost:8000/api/test/mod`
- **Authentication**: Required (MODERATOR role)
- **Header**: `Authorization: Bearer {jwt_token}`
- **Response**: `"Moderator Board."`

#### 4. Admin Access
- **URL**: `GET http://localhost:8000/api/test/admin`
- **Authentication**: Required (ADMIN role)
- **Header**: `Authorization: Bearer {jwt_token}`
- **Response**: `"Admin Board."`

## Testing Workflow

### Step 1: Start the Application
```bash
.\mvnw.cmd spring-boot:run
```

### Step 2: Initialize Database Roles
Before registering users, make sure the roles exist in the database. You need to manually insert them:

```sql
INSERT INTO roles(name) VALUES('ROLE_USER');
INSERT INTO roles(name) VALUES('ROLE_MODERATOR');
INSERT INTO roles(name) VALUES('ROLE_ADMIN');
```

### Step 3: Register a User
1. Open Postman
2. Select **"Sign Up - User"** request
3. Click **Send**
4. Expected response: `{"message": "User registered successfully!"}`

### Step 4: Login
1. Select **"Sign In"** request
2. Click **Send**
3. The JWT token will be automatically saved to the environment variable `jwt_token`
4. Copy the `accessToken` from the response if you want to use it manually

### Step 5: Test Protected Endpoints
1. Select any of the test endpoints (User Access, Moderator Access, Admin Access)
2. The authorization header will be automatically populated with the saved token
3. Click **Send**
4. You should see the appropriate response if you have the required role

## Notes

- **Port**: The application runs on port `8000` (configured in application.properties)
- **JWT Token Expiration**: Tokens expire after 1 hour (3600000 ms)
- **Automatic Token Saving**: The "Sign In" request has a test script that automatically saves the JWT token to an environment variable
- **Bearer Token**: All protected endpoints use Bearer token authentication

## Common Issues

### 1. "Error: Role is not found"
- Make sure you've inserted the roles in the database first

### 2. "401 Unauthorized"
- Check if the JWT token is valid and not expired
- Make sure you've signed in and the token is set in the Authorization header

### 3. "403 Forbidden"
- You don't have the required role to access the endpoint
- Sign in with a user that has the appropriate role

### 4. Connection Refused
- Make sure the Spring Boot application is running
- Check if port 8000 is available

## Example Test Scenarios

### Scenario 1: Register and Login as Regular User
1. Use "Sign Up - User" to create a user with role "user"
2. Use "Sign In" to login
3. Test "Public Access" ✓
4. Test "User Access" ✓
5. Test "Moderator Access" ✗ (403 Forbidden)
6. Test "Admin Access" ✗ (403 Forbidden)

### Scenario 2: Register and Login as Admin
1. Use "Sign Up - Admin" to create an admin user
2. Use "Sign In" to login
3. Test "Public Access" ✓
4. Test "User Access" ✓
5. Test "Moderator Access" ✗ (403 Forbidden - only for moderators)
6. Test "Admin Access" ✓

### Scenario 3: Multiple Roles
1. Use "Sign Up - Multiple Roles" to create a user with all roles
2. Use "Sign In" to login
3. All endpoints should be accessible ✓

