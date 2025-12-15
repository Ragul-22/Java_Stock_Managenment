# Java Inventory Management System

A comprehensive Java-based inventory management system with web interface and authentication.

## Features

- **Stock Management**: Track inventory levels and manage stock efficiently
- **Supplier Management**: Manage supplier information and contracts
- **Transaction Tracking**: Record all inventory transactions
- **Web Interface**: User-friendly web-based dashboard
- **User Authentication**: Secure login and session management
- **Reporting**: Generate detailed inventory reports

## Project Structure

```
├── src/
│   ├── Main.java                 # Application entry point
│   ├── app/
│   │   └── InventoryApp.java     # Main application logic
│   ├── model/                    # Data models and business logic
│   ├── server/                   # Web server implementation
│   └── servlet/                  # Web servlets
├── WEB-INF/                      # Web configuration
├── build.bat                     # Build script
└── setup.bat                     # Setup script
```

## Prerequisites

- Java SE 25 LTS
- SQLite 3.x (will be downloaded during setup)

## Setup Instructions

### Windows

1. Run the setup script:
   ```bash
   setup.bat
   ```

2. Download SQLite (if not already downloaded):
   ```bash
   download-sqlite.bat
   ```

3. Build the project:
   ```bash
   build.bat
   ```

4. Run the application:
   ```bash
   run-standalone.bat
   ```

## Authentication

See [AUTHENTICATION.md](AUTHENTICATION.md) for details on user authentication and security.

## Building from Source

```bash
# Compile Java files
javac -d bin src/**/*.java

# Run the application
java -cp bin Main
```

## Web Interface

Once the server is running, access the web interface at:
```
http://localhost:8080/
```

## License

This project is provided as-is for educational purposes.
