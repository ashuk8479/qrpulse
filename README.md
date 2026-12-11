# QRPulse: Dynamic QR Code Platform

Spring Boot 3 + Thymeleaf + PostgreSQL. Static QR ke bajay yahan QR ke andar sirf short link hota hai
(`/q/abc1234`), isliye destination baad mein edit ho sakta hai aur scans track hote hain.

## Run karne ke steps
1. Java 17+ aur Maven install hona chahiye (ya IntelliJ/Eclipse se project open karo).
2. Postgres start karo: `docker compose up -d`
3. App run karo: `mvn spring-boot:run`
4. Browser: http://localhost:8080 -> Sign up -> New QR code

Docker nahi hai to Postgres local install karo aur `qrpulse` naam ka database banao
(user/password `postgres`/`postgres`), ya `application.properties` mein apna user/password daalo.

## Step 1 mein kya hai
- Register / Login (Spring Security + BCrypt)
- QR create, edit link, pause/resume, delete (sirf owner kar sakta hai)
- QR image generate (ZXing) + PNG download
- `/q/{code}` redirect (302) + har scan DB mein save
- Dashboard par scan count

## Step 2 mein kya juda
- Device/browser/OS parsing (UserAgentParser), @Async scan save

## Step 3 mein kya juda
- Dashboard par device donut + OS/Browser list (`/api/qr/{id}/stats`)
- Per-QR analytics page (`/qr/{id}/analytics`): device donut, 14 din ka bar chart

## Step 4 mein kya juda
- Expiry date: date ke baad QR 410 (Gone) deta hai
- Scan limit: itne scans ke baad QR band
- Password-protected QR: pehle password page, phir redirect

## Step 6 mein kya juda (customer landing page)
- QR form mein "Landing page" section: phone, WhatsApp, Maps link, description
- Tick karne par scan se seedha redirect nahi hota, apna page khulta hai (`/q/{code}`)
- Page par: Call, WhatsApp, Directions, Save contact (vCard), aur original link
- Seedha share link: `/p/{code}` (scan count nahi badhta)
- vCard download: `/p/{code}/vcard`. 10 digit number par 91 khud lagta hai

## Step 7 mein kya juda (feedback / rating)
- Landing page par rating form: 1-5 star aur optional comment
- Rating aur average landing page par dikhta hai; `feedback` table mein save hota hai
- Dashboard par har QR ka `★ average (count)` badge
- Analytics page par us QR ke saare feedback (rating, comment, date)
- Ek visitor ek QR par ek hi feedback de sakta hai (session se)
- QR delete karne par uske feedback bhi delete hote hain
- Tests: `mvn test` (rating check + comment trim)

## Step 5 mein kya juda
- Admin panel `/admin`: total users, QR codes aur scans; saare users aur QR ki list
- Tests: `mvn test` (user agent parsing + URL check)

Admin banne ke liye apne user ka role badlo (psql se):

```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'tumhara@email.com';
```

Phir app restart karo. Nav mein `Admin` link dikhega.

## Deploy (Render, free plan)

Files ready hain: `Dockerfile`, `render.yaml`, `.dockerignore`.

1. Code GitHub par push karo (naya repo banao).
2. [render.com](https://render.com) par account banao.
3. Dashboard → `New` → `Blueprint` → apna repo chuno. Render `render.yaml` padh ke app aur Postgres dono bana dega.
4. Deploy ke baad live URL milega, jaise `https://qrpulse-xxxx.onrender.com`.
5. `APP_BASE_URL` khud set hota hai (`RENDER_EXTERNAL_URL` se). Alag domain ho to env var `APP_BASE_URL` daal do.

Local par same config test karne ke liye:

```bash
DB_HOST=localhost DB_PORT=5432 DB_NAME=qrpulse DB_USER=postgres DB_PASSWORD=qrpulse123 PORT=8080 java -jar target/qrpulse-0.0.1.jar
```

Dhyan rakho:
- Render free web service 15 min idle ke baad so jaata hai. Pehla request 30-60 s le sakta hai.
- Free Postgres 30 din baad expire hota hai.
- `ddl-auto=update` production mein theek hai shuruaat ke liye. Aage Flyway lagana behtar hai.

## Aage ke kaam
1. Extra QR types: WiFi, UPI, vCard
2. Flyway migrations (schema control)
3. Forgot password (email se reset link)

## Note
Deploy karne ke baad `APP_BASE_URL` environment variable apni live URL pe set karna,
warna QR ke andar localhost ka link chala jayega.
