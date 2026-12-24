# Welcome to the simple product service. Please kindly read this notes before you explore this project.

# 1. Application Name & Summary
This is a backend service application for simple-product application. 
This application is aim to be a simple full CRUD with proper authentication & handling in this project.

# 2. What do you need to know
This service running in spring boot framework. Here are the detail.

| Item | Detail |
|---|---|
| Spring Version | 4.0.10 |
| Java Version | 21 |
| Database | PostgreSQL |
| Authentication | Bearer JWT Token |

Additional information : this service has a tracker for any request, you can track the request with trxid that always send at response header.
Use that trxid in log file or running log to search for tracking flow of that request.

# 3. What You Need to Do First
Since this application running with Postgre SQL as the database, you must to have the driver to create the database.
Take attention in folder database at the root, then open initate sql.
If you don't want to create new database, then you can replace with your existing database to reduce junk data. So you don't need to execute query for create database in that sql file.
After you've executed all create table element in that sql file, we can move to build compile this project.
Make sure you have a jdk21, then running 'mvn clean install' for build this package.
After success for build and compile, you can run this project with configure database pointing that you've adjust with your local database.

Run the test suite and enforce the minimum 80% line coverage with `mvn verify` (or `.\mvnw.cmd verify` on Windows). The JaCoCo HTML report is generated at `target/site/jacoco/index.html`.

# 4. Run Application
This application will be run and ready for service in default port 8080 without any context.

# 5. API Documentation
Here are documentation of all endpoint in this project.

## General information

- Base URL: `http://localhost:8080`
- Request and response format: JSON
- Default request header: `Content-Type: application/json`
- Protected endpoints require `Authorization: Bearer <access_token>`
- Public endpoints do not require a token
- The public endpoints are `/auth/login` and `/auth/register`, as configured in `security.api.permit-all`
- All `/product/**` endpoints require authentication

## Common response structures

### Standard response

```json
{
  "code": "00",
  "message": "Success",
  "data": {}
}
```

### Pagination response

```json
{
  "code": "00",
  "message": "Success",
  "totalData": 0,
  "totalPage": 0,
  "currentPage": 1,
  "data": []
}
```

### Validation error response

```json
{
  "code": "400",
  "message": "Bad Request",
  "data": {
    "fieldName": "Validation message"
  }
}
```

### Error response

```json
{
  "code": "404",
  "message": "Product not found"
}
```

## Authentication APIs

### Register account

- URL: `POST /auth/register`
- Authentication: Not required

**Request header**

| Header | Required | Description |
|---|---:|---|
| `Content-Type` | Yes | Must be `application/json` |

**Request body**

| Field | Type | Required | Validation |
|---|---|---:|---|
| `username` | string | Yes | Not blank; 8-50 characters; only letters, numbers, and underscore |
| `password` | string | Yes | Not blank; 8-50 characters; letters, numbers, and at least one special character from `!@#$` |

```json
{
  "username": "example_user",
  "password": "Password1!"
}
```

**Response header**

| Header | Value |
|---|---|
| `Content-Type` | `application/json` |
| HTTP status | `200 OK` for success |
| trxid | unique_trxid |

**Response body**

```json
{
  "code": "00",
  "message": "Success register user",
  "data": null
}
```

**Possible errors**

- `400 Bad Request`: username already registered
- `400 Bad Request`: username or password does not satisfy validation rules

### Login

- URL: `POST /auth/login`
- Authentication: Not required

**Request header**

| Header | Required | Description |
|---|---:|---|
| `Content-Type` | Yes | Must be `application/json` |

**Request body**

| Field | Type | Required | Validation |
|---|---|---:|---|
| `username` | string | Yes | Not blank |
| `password` | string | Yes | Not blank |

```json
{
  "username": "example_user",
  "password": "Password1!"
}
```

**Response header**

| Header | Value |
|---|---|
| `Content-Type` | `application/json` |
| HTTP status | `200 OK` for success |
| trxid | unique_trxid |

**Response body**

```json
{
  "code": "00",
  "message": "Success login",
  "data": {
    "accessToken": "<JWT_TOKEN>"
  }
}
```

**Possible errors**

- `400 Bad Request`: invalid username or password
- `400 Bad Request`: required body fields are missing or blank
- `401 Unauthorized`: JWT is invalid or expired when an Authorization header is sent

## Product APIs

All endpoints below require a valid JWT.

### Create or update product

- URL: `POST /product/upsert`
- Authentication: Required

**Request header**

| Header | Required | Description |
|---|---:|---|
| `Content-Type` | Yes | Must be `application/json` |
| `Authorization` | Yes | `Bearer <access_token>` |

**Request body**

| Field | Type | Required | Validation |
|---|---|---:|---|
| `id` | integer | No | Product ID to update; omitted or null creates a new product |
| `productName` | string | Yes | Not blank |
| `description` | string | No | Product description |
| `price` | decimal | Yes | Must not be null; must be greater than `0` |

Create example:

```json
{
  "productName": "Mechanical Keyboard",
  "description": "Compact mechanical keyboard",
  "price": 1250000
}
```

Update example:

```json
{
  "id": 1,
  "productName": "Mechanical Keyboard",
  "description": "Updated description",
  "price": 1300000
}
```

**Response header**

| Header | Value |
|---|---|
| `Content-Type` | `application/json` |
| HTTP status | `200 OK` for success |
| trxid | unique_trxid |

**Response body**

```json
{
  "code": "00",
  "message": "Success update / insert product",
  "data": null
}
```

**Possible errors**

- `400 Bad Request`: duplicate product name
- `400 Bad Request`: price is null or equal to or lower than `0`
- `404 Not Found`: product ID does not exist during update
- `401 Unauthorized`: missing or invalid token

### Get product pagination

- URL: `POST /product/pagination`
- Authentication: Required

**Request header**

| Header | Required | Description |
|---|---:|---|
| `Content-Type` | Yes | Must be `application/json` |
| `Authorization` | Yes | `Bearer <access_token>` |

**Request body**

| Field | Type | Required | Validation |
|---|---|---:|---|
| `page` | integer | No | Defaults to `1`; use the first page as `1` |
| `size` | integer | Yes | Minimum `5`, maximum `100` |
| `search` | string | No | Searches product names |
| `priceFrom` | decimal | No | Must be supplied together with `priceTo` |
| `priceTo` | decimal | No | Must be supplied together with `priceFrom` |

```json
{
  "page": 1,
  "size": 10,
  "search": "keyboard",
  "priceFrom": 100000,
  "priceTo": 2000000
}
```

**Response header**

| Header | Value |
|---|---|
| `Content-Type` | `application/json` |
| HTTP status | `200 OK` for success |
| trxid | unique_trxid |

**Response body**

```json
{
  "code": "00",
  "message": "Success get pagination product",
  "totalData": 1,
  "totalPage": 1,
  "currentPage": 1,
  "data": [
    {
      "productId": 1,
      "productName": "Mechanical Keyboard",
      "price": 1250000,
      "createdAt": "2026-12-24T03:03:08.278"
    }
  ]
}
```

**Possible errors**

- `400 Bad Request`: `size` is outside `5-100`
- `400 Bad Request`: only one of `priceFrom` or `priceTo` is supplied
- `400 Bad Request`: the price range is invalid
- `401 Unauthorized`: missing or invalid token

### Get product detail

- URL: `POST /product/detail`
- Authentication: Required

**Request header**

| Header | Required | Description |
|---|---:|---|
| `Content-Type` | Yes | Must be `application/json` |
| `Authorization` | Yes | `Bearer <access_token>` |

**Request body**

| Field | Type | Required | Validation |
|---|---|---:|---|
| `id` | integer (long) | Yes | Must not be null |

```json
{
  "id": 1
}
```

**Response header**

| Header | Value |
|---|---|
| `Content-Type` | `application/json` |
| HTTP status | `200 OK` for success |
| trxid | unique_trxid |

**Response body**

```json
{
  "code": "00",
  "message": "Success get detail product",
  "data": {
    "productId": 1,
    "productName": "Mechanical Keyboard",
    "description": "Compact mechanical keyboard",
    "price": 1250000,
    "createdAt": "2026-12-24T03:03:08.278",
    "createdBy": "example_user",
    "updatedAt": "2026-12-24T04:00:00",
    "updatedBy": "example_user"
  }
}
```

**Possible errors**

- `400 Bad Request`: `id` is missing or null
- `404 Not Found`: product not found
- `401 Unauthorized`: missing or invalid token


### Delete product

- URL: `DELETE /product/delete`
- Authentication: Required

**Request header**

| Header | Required | Description |
|---|---:|---|
| `Content-Type` | Yes | Must be `application/json` |
| `Authorization` | Yes | `Bearer <access_token>` |

**Request body**

| Field | Type | Required | Validation |
|---|---|---:|---|
| `id` | integer (long) | Yes | Must not be null |

```json
{
  "id": 1
}
```

**Response header**

| Header | Value |
|---|---|
| `Content-Type` | `application/json` |
| HTTP status | `200 OK` for success |
| trxid | unique_trxid |

**Response body**

```json
{
  "code": "00",
  "message": "Success delete product",
  "data": null
}
```

**Possible errors**

- `400 Bad Request`: `id` is missing or null
- `404 Not Found`: product not found
- `401 Unauthorized`: missing or invalid token