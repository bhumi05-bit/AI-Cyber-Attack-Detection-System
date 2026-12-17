Optional External Libraries Folder (lib/)
-----------------------------------------
CyberGuard runs out of the box with zero external JAR dependencies using JDK built-in APIs and File Persistence.

To enable MySQL JDBC persistence:
1. Download mysql-connector-j-8.x.x.jar (Platform Independent) from MySQL.
2. Copy the JAR file into this lib/ directory.
3. Run sql/schema.sql on your MySQL 8.0 server.
4. Set db.enabled=true and update credentials in config/db.properties.
