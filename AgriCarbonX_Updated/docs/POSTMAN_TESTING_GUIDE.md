# AgriCarbonX — Postman Testing Guide

## Before testing

1. Start MySQL.
2. Import `database/agricarbonx.sql`.
3. Set `DB_PASSWORD` and a strong `JWT_SECRET` in the environment used by Eclipse.
4. Start `AgriCarbonXApplication`.
5. Open Postman and import `postman/AgriCarbonX.postman_collection.json`.
6. Keep `baseUrl` as `http://localhost:8080` unless the server uses another port.

## Test order

1. Run **Admin Login - Save JWT**. Expected: HTTP 200 and an `adminToken` is saved.
2. Run **Farmer Login - Save JWT**. Expected: HTTP 200 and a `farmerToken` is saved.
3. Run **Create Application For Admin Review**. Expected: HTTP 201; returned ID is saved as `applicationId`.
4. Run **List My Applications** and **Get My Application**. Expected: HTTP 200.
5. Run **Update My Pending Application**. Expected: HTTP 200 and recalculated credit points/amount.
6. Run **List All Applications** and **Get Application By ID** with Admin token. Expected: HTTP 200.
7. Run **Approve Application** with Admin token. Expected: HTTP 200 and status `APPROVED`.
8. Run **Verify Farmer Cannot Access Admin API** with Farmer token. Expected: HTTP 403.
9. Run **Create Application For Delete Test**, then **Delete My Pending Application**. Expected: HTTP 201 then HTTP 200.
10. Run **API Logout - Client Discards Token**. Expected: HTTP 200. The collection clears its saved Farmer token.

## Useful negative tests

- Call a protected API without an Authorization header: expect HTTP 401.
- Send a malformed/expired token: expect HTTP 401.
- Use a Farmer token on `/api/admin/**`: expect HTTP 403.
- Submit an application with `landAcres` below `0.1`, negative `treeCount`, blank crop or blank soil: expect HTTP 400 with validation messages.
- Try to update/delete an application after it has been approved: expect HTTP 400.

## Authorization header

```http
Authorization: Bearer YOUR_JWT_TOKEN
```

Never share live tokens or local database passwords in screenshots or group chats.
