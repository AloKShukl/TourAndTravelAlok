
# Tours & Travels — Online Booking & Admin Portal
 
A Java web app for booking tours, built with JSP + Servlets on Tomcat, with a MySQL backend.
 
## Tech Stack
 
| Layer | Technology |
|---|---|
| Backend | Java Servlets (no framework — plain JSP-Servlet) |
| Frontend | JSP, HTML, CSS, JavaScript |
| Database | MySQL (JDBC) |
| Build tool | Maven |
| Server | Apache Tomcat 9 |
| Email/OTP | JavaMail API (Gmail SMTP) |
| File upload | `cos.jar` |
 
## What It Does
 
**For Users:**
- Register / Login with OTP email verification
- Book a tour (destination, guests, dates, contact info)
- View & update profile, upload profile picture
- Forgot password flow (OTP-based reset)
**For Admin:**
- Login as Admin (a normal user account with name `Admin`)
- View all registered users
- Search / update / delete user records
- View all tour bookings
## Project Structure
 
```
src/main/java/com/files/
├── controller/       → Servlets (Login, Register, Booking, Mail, Profile, Admin actions)
└── entites/           → Data models + DAO classes (DB queries)
 
src/main/webapp/
├── *.jsp               → All pages (home, login, register, booking, profile, admin)
├── WEB-INF/web.xml     → Servlet mappings
├── Images/, Style/, Script/  → Static assets
```
 
## Database Tables
 
| Table | Purpose |
|---|---|
| `Tourdata` | Stores users (Name, Email, Password, Phone, Address, imageFileName) — Admin is just a row with Name = 'Admin' |
| `Book` | Stores tour bookings (Destination, Guests, Phone, Arrival, Leaving, WhereFrom, Booking_Time) |
 
## How to Run
 
1. Create the MySQL database using `tour_database_setup.sql`
2. Update DB credentials in `Datadao.java`, `BookDataDao.java`, `BookServlet.java`
3. (Optional) Update Gmail SMTP credentials for OTP emails in `MailServlet.java`, `PasswordForgetServlet.java`, `RegistrationFilter.java`, `SendMailServlet.java`
4. Import into Eclipse as a Maven project, add Apache Tomcat 9 as the server runtime
5. Run on Server → open `http://localhost:8080/ToursAndTravels/`
**Default admin login:** `admin@example.com` / `admin123`
 
## Credits
 
Created by **Alok Shukla**.