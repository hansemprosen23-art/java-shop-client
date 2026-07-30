# Deployment Guide (部署说明)

## Environment Requirements
- **JDK**: 1.8 or higher
- **MySQL**: 8.0 or higher
- **IDE**: IntelliJ IDEA (Recommended)
- **Build Tool**: Maven

## 1. Database Setup
1. Create a MySQL database named `javashop`.
2. Execute the script `javashop.sql` located in the project root to create tables and initialize the admin account.
   - Admin Account: `admin`
   - Password: `123456`

## 2. Configuration
### Server Configuration
Edit `server/src/main/resources/db.properties` to match your database settings:
```properties
jdbc.url=jdbc:mysql://localhost:3306/javashop?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=YOUR_PASSWORD
```

### Client Configuration
Edit `client/src/main/resources/client.properties` to point to the Server IP:
```properties
server.host=localhost  # Change to Server IP for multi-machine demo
server.port=8888
```

## 3. How to Run
### Using IntelliJ IDEA
1. Open the project folder `d:\javashop`.
2. Reload Maven project to download dependencies (MySQL Driver, Apache POI).
3. **Start Server**: Run `com.javashop.server.Server.main()`.
4. **Start Client**: Run `com.javashop.client.ClientApp.main()`.

### Multi-Machine Demo
1. **Server Machine**:
   - Ensure Firewall allows port 8888 or turn it off.
   - Run Server.
   - Check IP address (e.g., `192.168.1.100`).
2. **Client Machine**:
   - Edit `client/src/main/resources/client.properties`.
   - Set `server.host=192.168.1.100`.
   - Run Client.

## 4. Features Checklist
- [x] User Roles: Customer, ShopOwner, Admin.
- [x] Registration: ShopOwner (ShopName), Customer.
- [x] Login: Role-based.
- [x] Shop Owner:
    - Add/Update Products (with status rules).
    - View Sales.
- [x] Customer:
    - Browse Shops/Products.
    - Buy (Stock check, Transaction).
    - Return (Restore stock).
    - Order History (Filter by Shop/Product).
- [x] Admin:
    - View All Sales/Users.
    - Export Sales to Excel (saved to `exports/` folder on Server).

## 5. Notes
- Excel reports are generated in the `exports` folder within the project root directory on the Server side.
