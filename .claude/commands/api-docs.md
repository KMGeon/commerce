---
description: Generate/update API HTTP documentation
argument-hint: <DomainName> or all
---

Analyze Controller and ApiSpec to generate API documentation in IntelliJ HTTP Client format.

## Target Domain: $ARGUMENTS

## Task

1. **Files to Analyze**
   - `apps/commerce-api/src/main/kotlin/im/geon/interfaces/api/{domain}/{Domain}V*Controller.kt`
   - `apps/commerce-api/src/main/kotlin/im/geon/interfaces/api/{domain}/{Domain}V*ApiSpec.kt`
   - `apps/commerce-api/src/main/kotlin/im/geon/interfaces/api/{domain}/{Domain}V*Dto.kt`

2. **File to Generate**
   - `http/commerce-api/{domain}-v{N}.http`

3. **HTTP File Format**
   ```http
   ### {Operation Summary} - {Description}
   {METHOD} {{commerce-api}}/api/v{N}/{path}
   Content-Type: application/json

   {
     "field": "value"
   }
   ```

## Rules

- Separate each API endpoint with `###` section
- Use Swagger `@Operation` summary and description as comments
- GET requests: Include Query Parameter examples
- POST/PUT/PATCH requests: Include Request Body JSON examples (based on DTO)
- Replace Path Variables with example values (e.g., `{exampleId}` → `1`)
- Use `{{commerce-api}}` for environment variables (refer to http-client.env.json)
- If file exists, only add new endpoints (preserve existing content)

## Example Output

```http
### Get Example - Retrieve example by ID
GET {{commerce-api}}/api/v1/examples/1

### Create Example - Create a new example
POST {{commerce-api}}/api/v1/examples
Content-Type: application/json

{
  "name": "test",
  "description": "description"
}

### Update Example - Update example information
PUT {{commerce-api}}/api/v1/examples/1
Content-Type: application/json

{
  "name": "updated name",
  "description": "updated description"
}

### Delete Example - Delete an example
DELETE {{commerce-api}}/api/v1/examples/1
```

## Special Instructions

- If `all` is input, generate HTTP files for all domains
- Skip existing endpoints and only add new ones
- Add new environment variables to http-client.env.json if needed

---

Always respond in Korean.