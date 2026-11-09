# User stories SUT (QAcademy API)

_Bron: Google Sheet [Rubrics and Details PE Automated Software Testing](https://docs.google.com/spreadsheets/d/1wabGt8lVW0Q-ohVcPIkAHB0eQVL9ihDfg33ARVYdnkM/edit?usp=sharing), tab "User stories SUT", overgenomen op 12 okt 2026. 34 user stories; de kolommen van de sheet (US, Epic, Method, Path, Access, Offers, Behavior, Errors) staan hier per story onder elkaar. Lege cellen zijn weggelaten._

Let op: de sheet verwijst twee keer naar "(see Out of scope)", maar er staat geen tab of sectie "Out of scope" in de sheet.

## Overzicht

| US | Method | Path | Access |
|---|---|---|---|
| US-01 | GET | `/api/public/courses` | Public |
| US-02 | GET | `/api/public/courses/{id}` | Public |
| US-03 | GET | `/api/public/courses/{id}/modules` | Public |
| US-04 | POST | `/api/subscriptions` | STUDENT |
| US-05 | GET | `/api/subscriptions/me` | STUDENT |
| US-06 | DELETE | `/api/subscriptions/{id}` | STUDENT, owner |
| US-07 | POST | `/api/payments/{subscriptionId}/checkout` | STUDENT, owner |
| US-08 | GET | `/api/exam-results/me` | STUDENT |
| US-09 | POST | `/api/admin/courses` | ADMIN |
| US-10 | GET | `/api/admin/courses` | ADMIN |
| US-11 | GET | `/api/admin/courses/{id}` | ADMIN |
| US-12 | PUT | `/api/admin/courses/{id}` | ADMIN |
| US-13 | POST | `/api/admin/courses/{id}/publish` | ADMIN |
| US-14 | POST | `/api/admin/courses/{id}/unpublish` | ADMIN |
| US-15 | POST | `/api/admin/courses/{id}/cancel` | ADMIN |
| US-16 | DELETE | `/api/admin/courses/{id}` | ADMIN |
| US-17 | POST | `/api/admin/courses/{courseId}/modules` | ADMIN |
| US-18 | PUT | `/api/admin/modules/{id}` | ADMIN |
| US-19 | DELETE | `/api/admin/modules/{id}` | ADMIN |
| US-20 | GET | `/api/admin/courses/{id}/subscribers` | ADMIN |
| US-21 | GET | `/api/admin/locations` | ADMIN |
| US-22 | GET | `/api/admin/locations/{id}` | ADMIN |
| US-23 | POST | `/api/admin/locations` | ADMIN |
| US-24 | PUT | `/api/admin/locations/{id}` | ADMIN |
| US-25 | DELETE | `/api/admin/locations/{id}` | ADMIN |
| US-26 | GET | `/api/admin/courses/{id}/attendance` | ADMIN or assigned INSTRUCTOR |
| US-27 | POST | `/api/admin/courses/{id}/attendance` | ADMIN or assigned INSTRUCTOR |
| US-28 | POST | `/api/admin/exam-results` | ADMIN or assigned INSTRUCTOR |
| US-29 | POST | `/api/admin/users` | ADMIN |
| US-30 | GET | `/api/admin/users` | ADMIN |
| US-31 | GET | `/api/admin/users/{id}` | ADMIN |
| US-32 | PUT | `/api/admin/users/{id}` | ADMIN |
| US-33 | POST | `/api/admin/users/{id}/enable` | ADMIN |
| US-34 | POST | `/api/admin/users/{id}/disable` | ADMIN |

## Public catalog (no auth)

### US-01: GET `/api/public/courses`

- **Epic:** Public catalog (no auth)
- **Access:** Public, no token
- **Offers:** Search/filter/sort/paginate the catalog of PUBLISHED courses.
- **Behavior:**
  - Filters, all optional, all combine with AND: q (substring on title/description), minPrice/maxPrice, free, age (0-120, matches null or <= age), upcoming.
  - page (default 0), size (default 20, max 100), sort = field,dir where field in {title, price, minAge, startDateTime, createdAt}, dir in {asc, desc} (default title,asc).
  - Response envelope: { content, page, size, totalElements, totalPages }.
  - DRAFT/CANCELLED/COMPLETED courses never appear here, regardless of filters.
- **Errors:**
  - 400 - minPrice/maxPrice negative, minPrice > maxPrice, age outside 0-120, size > 100 or < 1, page < 0, unknown sort field or direction, or a value that doesn't parse to its type (e.g. minPrice=abc).
  - An unknown query parameter (not an unknown value) is silently ignored, not a 400.

### US-02: GET `/api/public/courses/{id}`

- **Epic:** Public catalog (no auth)
- **Access:** Public, no token
- **Offers:** Full detail of one course.
- **Behavior:**
  - Returns the course regardless of status if you know its id - unlike the list endpoint, this one is not filtered to PUBLISHED only. Worth confirming directly: does a DRAFT course's id 404 here or not?
- **Errors:**
  - 404 - unknown id.

### US-03: GET `/api/public/courses/{id}/modules`

- **Epic:** Public catalog (no auth)
- **Access:** Public, no token
- **Offers:** A course's curriculum content, in order.
- **Behavior:**
  - Returns modules ordered by sequenceIndex (title, description only - no price, no independent booking).
- **Errors:**
  - 404 - unknown course id.

## Student - subscriptions & payment

### US-04: POST `/api/subscriptions`

- **Epic:** Student - subscriptions & payment
- **Access:** STUDENT
- **Offers:** Enrol the caller in a course.
- **Behavior:**
  - Body: { courseId }.
  - Course must be PUBLISHED, else rejected.
  - Capacity is counted by CONFIRMED subscriptions only - a pile of unpaid PENDING_PAYMENT ones doesn't count against maxSubscribers. Worth designing a boundary test around this distinction specifically, not just 'count at capacity.'
  - Free course (price null/0) -> status CONFIRMED immediately. Paid course -> status PENDING_PAYMENT.
  - If CONFIRMED count has reached maxSubscribers: HARD_CAP courses reject; WAITLIST courses set status WAITLISTED instead.
  - Already having an active subscription (PENDING_PAYMENT/CONFIRMED/WAITLISTED) to the same course is rejected - one active subscription per user per course.
- **Errors:**
  - 404 - unknown course id.
  - 409 - course not PUBLISHED, course at HARD_CAP capacity, or already actively subscribed.

### US-05: GET `/api/subscriptions/me`

- **Epic:** Student - subscriptions & payment
- **Access:** STUDENT
- **Offers:** The caller's own subscriptions, every status.
- **Behavior:**
  - Returns only the caller's own rows, never another student's.

### US-06: DELETE `/api/subscriptions/{id}`

- **Epic:** Student - subscriptions & payment
- **Access:** STUDENT, owner only
- **Offers:** Cancel one of the caller's own subscriptions.
- **Behavior:**
  - Any status except CANCELLED can be cancelled; cancelling an already-CANCELLED one is rejected.
  - Cancelling a CONFIRMED seat on a course with a waitlist promotes the single oldest WAITLISTED subscriber (by subscribedAt) - that subscriber moves to PENDING_PAYMENT if the course is paid, CONFIRMED if free. Nothing happens if nobody is waiting.
  - No refund is ever triggered - not by this endpoint, not by anything else. There is currently no refund code path anywhere in the system (no endpoint, no automatic trigger): a cancelled payment simply stays PAID, the wallet is never touched. This is not a bug to report per-team; it's the system's actual current behaviour.
- **Errors:**
  - 404 - unknown id, or a subscription that exists but belongs to someone else (deliberately not 403, so ownership isn't leaked via status code).
  - 409 - already CANCELLED.

### US-07: POST `/api/payments/{subscriptionId}/checkout`

- **Epic:** Student - subscriptions & payment
- **Access:** STUDENT, owner only
- **Offers:** Pay for a subscription you own, moving it to CONFIRMED.
- **Behavior:**
  - Body: { method }, method in {WALLET, EXTERNAL}. Only EXTERNAL can currently succeed - wallets have no funding mechanism (see Out of scope).
  - EXTERNAL: a mock gateway that always succeeds (no real card data involved) - sets providerReference to a mock value and Payment.status = PAID unconditionally. There is currently no code path where the mock gateway reports failure.
  - On success: subscription moves to CONFIRMED regardless of what it was before (PENDING_PAYMENT or already something else) - worth checking whether paying for an already-CONFIRMED/CANCELLED subscription is actually blocked.
  - Amount charged is exactly the course's current price - no promotion/discount logic runs (see Out of scope).
- **Errors:**
  - 404 - unknown subscription id, or one belonging to someone else (same non-owner-404 pattern as cancel).
  - 409 - subscription status isn't PENDING_PAYMENT ('nothing to pay for this subscription').
  - WALLET method: 409 'insufficient wallet balance' - always, since every wallet starts and stays at 0 EUR.

## Student - exam results

### US-08: GET `/api/exam-results/me`

- **Epic:** Student - exam results
- **Access:** STUDENT
- **Offers:** The caller's own exam results, across all courses.
- **Behavior:**
  - Returns both passed and failed results, only the caller's own.

## Admin - course & curriculum management

### US-09: POST `/api/admin/courses`

- **Epic:** Admin - course & curriculum management
- **Access:** ADMIN
- **Offers:** Create a new course as DRAFT.
- **Behavior:**
  - Body: { title, slug, description, price, capacityPolicy, minAge }.
  - Created DRAFT with location/startDateTime/endDateTime/maxSubscribers/instructors all unset - those are added later via PUT.
- **Errors:**
  - 400 - blank title, slug not lowercase-kebab-case, minAge outside 0-120, negative price.
  - 409 - slug already in use.

### US-10: GET `/api/admin/courses`

- **Epic:** Admin - course & curriculum management
- **Access:** ADMIN
- **Offers:** List every course regardless of status (unlike the public endpoint, includes DRAFT/CANCELLED/COMPLETED).

### US-11: GET `/api/admin/courses/{id}`

- **Epic:** Admin - course & curriculum management
- **Access:** ADMIN
- **Offers:** Read one course regardless of status.
- **Errors:**
  - 404 - unknown id.

### US-12: PUT `/api/admin/courses/{id}`

- **Epic:** Admin - course & curriculum management
- **Access:** ADMIN
- **Offers:** Update a course's fields, including assigning/replacing its instructors.
- **Behavior:**
  - Body: { title, description, price, capacityPolicy, minAge, locationId, startDateTime, endDateTime, maxSubscribers, instructorIds }. slug is not in this body at all - immutable after creation, not even silently ignored, it's simply not an updatable field.
  - instructorIds fully replaces the course's instructor set - not additive. Sending a smaller set removes instructors who aren't in it.
  - Works on a course in any status, including PUBLISHED (does not itself change status).
- **Errors:**
  - 404 - unknown id.
  - 400 - startDateTime/endDateTime form an invalid window, minAge outside 0-120, unknown locationId/instructorIds.

### US-13: POST `/api/admin/courses/{id}/publish`

- **Epic:** Admin - course & curriculum management
- **Access:** ADMIN
- **Offers:** Flip a DRAFT course to PUBLISHED, making it visible in the public catalog.
- **Behavior:**
  - Requires location, startDateTime, endDateTime and maxSubscribers all set.
- **Errors:**
  - 409 - course isn't DRAFT.
  - 400 - any of the four required fields is still null.

### US-14: POST `/api/admin/courses/{id}/unpublish`

- **Epic:** Admin - course & curriculum management
- **Access:** ADMIN
- **Offers:** Pull a PUBLISHED course back to DRAFT, removing it from the public catalog. Existing subscriptions are untouched.
- **Errors:**
  - 409 - course isn't PUBLISHED.

### US-15: POST `/api/admin/courses/{id}/cancel`

- **Epic:** Admin - course & curriculum management
- **Access:** ADMIN
- **Offers:** Mark a course CANCELLED without deleting it.
- **Behavior:**
  - Works from DRAFT or PUBLISHED. Existing subscriptions are unaffected by this action alone (no refund, no auto-cancel of subscriptions).

### US-16: DELETE `/api/admin/courses/{id}`

- **Epic:** Admin - course & curriculum management
- **Access:** ADMIN
- **Offers:** Permanently remove a course and its modules.
- **Behavior:**
  - Blocked if the course has any subscription, in any status, ever - cancel is the tool for a course that's had subscribers. Succeeds (and cascades to its modules) only for a course with zero subscriptions.
- **Errors:**
  - 409 - at least one subscription exists.

### US-17: POST `/api/admin/courses/{courseId}/modules`

- **Epic:** Admin - course & curriculum management
- **Access:** ADMIN
- **Offers:** Add a curriculum item to a course.
- **Behavior:**
  - Body: { title, description, sequenceIndex }.
  - Nothing prevents two modules on the same course sharing a sequenceIndex - worth probing what ordering actually renders as if you create that.
- **Errors:**
  - 404 - unknown course id.

### US-18: PUT `/api/admin/modules/{id}`

- **Epic:** Admin - course & curriculum management
- **Access:** ADMIN
- **Offers:** Edit a single module directly (addressed by its own id, not nested under its course).
- **Errors:**
  - 404 - unknown module id.

### US-19: DELETE `/api/admin/modules/{id}`

- **Epic:** Admin - course & curriculum management
- **Access:** ADMIN
- **Offers:** Remove a single module directly.
- **Behavior:**
  - Delete has no guard - unlike a course, nothing else ever references a module (no subscriptions/attendance/exam results point at one), so it's always removable.
- **Errors:**
  - 404 - unknown module id.

### US-20: GET `/api/admin/courses/{id}/subscribers`

- **Epic:** Admin - course & curriculum management
- **Access:** ADMIN
- **Offers:** The full roster of a course - every subscriber, every status, with contact details (admin-only endpoint, so no leanness concern here unlike attendance's response).
- **Errors:**
  - 404 - unknown course id.

## Admin - locations

### US-21: GET `/api/admin/locations`

- **Epic:** Admin - locations
- **Access:** ADMIN
- **Offers:** List locations.

### US-22: GET `/api/admin/locations/{id}`

- **Epic:** Admin - locations
- **Access:** ADMIN
- **Offers:** Read one location.
- **Errors:**
  - 404 - unknown id.

### US-23: POST `/api/admin/locations`

- **Epic:** Admin - locations
- **Access:** ADMIN
- **Offers:** Create a location.
- **Behavior:**
  - Body: { name, address, city, country, roomCapacity }.
- **Errors:**
  - 400 - missing required fields.

### US-24: PUT `/api/admin/locations/{id}`

- **Epic:** Admin - locations
- **Access:** ADMIN
- **Offers:** Edit a location.
- **Behavior:**
  - Body: { name, address, city, country, roomCapacity }.
- **Errors:**
  - 404 - unknown id.
  - 400 - missing required fields.

### US-25: DELETE `/api/admin/locations/{id}`

- **Epic:** Admin - locations
- **Access:** ADMIN
- **Offers:** Remove a location.
- **Behavior:**
  - Blocked if any course currently points at it (same guard pattern as course delete).
- **Errors:**
  - 409 - referenced by at least one course.

## Attendance & exam results (Admin, or Instructor scoped to their own courses)

### US-26: GET `/api/admin/courses/{id}/attendance`

- **Epic:** Attendance & exam results (Admin, or Instructor scoped to their own courses)
- **Access:** ADMIN (any course) or INSTRUCTOR (only if assigned to that course)
- **Offers:** Read attendance for a course's confirmed subscribers.
- **Behavior:**
  - Co-teaching means more than one instructor can qualify for the same course, but not every instructor.
- **Errors:**
  - 403 - INSTRUCTOR not assigned to this course.

### US-27: POST `/api/admin/courses/{id}/attendance`

- **Epic:** Attendance & exam results (Admin, or Instructor scoped to their own courses)
- **Access:** ADMIN (any course) or INSTRUCTOR (only if assigned to that course)
- **Offers:** Bulk upsert attendance for a course's confirmed subscribers.
- **Behavior:**
  - Body: { entries: [{ userId, status }] }, status in {PRESENT, ABSENT, EXCUSED}. Upsert - marking the same user twice updates their existing record rather than duplicating it. markedBy is set to whoever called it.
  - Only users with a CONFIRMED subscription to this course are eligible to be marked.
- **Errors:**
  - 403 - INSTRUCTOR not assigned to this course.
  - 400 (validation) - an entry's userId doesn't exist, or exists but isn't a CONFIRMED subscriber of this course.

### US-28: POST `/api/admin/exam-results`

- **Epic:** Attendance & exam results (Admin, or Instructor scoped to their own courses)
- **Access:** ADMIN (any course) or INSTRUCTOR (only if assigned to that course)
- **Offers:** Record (or correct) a student's score/pass-fail for a course.
- **Behavior:**
  - Body: { userId, courseId, score, passed }. Upsert by (user, course) - submitting again for the same pair updates the existing result rather than creating a second one. Student must have a CONFIRMED subscription to the course.
- **Errors:**
  - 403 - INSTRUCTOR not assigned to this course.
  - 400 (validation) - unknown userId, or not a CONFIRMED subscriber.

## Admin - account management

### US-29: POST `/api/admin/users`

- **Epic:** Admin - account management
- **Access:** ADMIN
- **Offers:** Provision a new STUDENT or INSTRUCTOR account (creates it in Keycloak and the app's own User table in one call).
- **Behavior:**
  - Body: { username, email, firstName, lastName, password, role }, role in {STUDENT, INSTRUCTOR}. Password is set directly, non-temporary (no mail server in this environment). Never creates or promotes to ADMIN.
- **Errors:**
  - 400 - role = ADMIN, blank/invalid fields, password under 8 characters.

### US-30: GET `/api/admin/users`

- **Epic:** Admin - account management
- **Access:** ADMIN
- **Offers:** List provisioned accounts - reads the app's own table, not a live Keycloak call.

### US-31: GET `/api/admin/users/{id}`

- **Epic:** Admin - account management
- **Access:** ADMIN
- **Offers:** Read one provisioned account.
- **Errors:**
  - 404 - unknown id.

### US-32: PUT `/api/admin/users/{id}`

- **Epic:** Admin - account management
- **Access:** ADMIN
- **Offers:** Rename a user.
- **Behavior:**
  - Body: { firstName, lastName, role } - username/email are immutable here. Only pushes a Keycloak role-mapping change when role actually differs from the current one.
- **Errors:**
  - 404 - unknown id.
  - 400 - role = ADMIN.

### US-33: POST `/api/admin/users/{id}/enable`

- **Epic:** Admin - account management
- **Access:** ADMIN
- **Offers:** Re-enable an account so it can authenticate again.
- **Behavior:**
  - Flips the account's enabled flag in Keycloak directly.
- **Errors:**
  - 404 - unknown id.

### US-34: POST `/api/admin/users/{id}/disable`

- **Epic:** Admin - account management
- **Access:** ADMIN
- **Offers:** Disable an account so it can no longer authenticate.
- **Behavior:**
  - Flips the account's enabled flag in Keycloak directly - a disabled account's credentials stop working immediately (next token request returns invalid_grant: Account disabled).
- **Errors:**
  - 404 - unknown id.
