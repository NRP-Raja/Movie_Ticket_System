# Movie Ticket Booking System (MTBS) - Final Project Report

## 1. Project Overview
The **Movie Ticket Booking System** is a comprehensive JavaFX desktop application designed to manage cinema operations. It facilitates movie scheduling, ticket booking, snack concessions, and administrative reporting. The application features a modern, "Cinema Red" dark theme inspired by streaming platforms, ensuring a premium user experience.

## 2. Technical Architecture
The project follows the **MVC (Model-View-Controller)** architectural pattern to ensure separation of concerns and maintainability.

### 2.1. Design Patterns & OOP Concepts
*   **MVC Pattern**:
    *   **Model**: POJOs representing data (`Movie`, `Showtime`, `Booking`, `Snack`, `User`).
    *   **View**: JavaFX classes defining the UI (`MainApp`, `LoginDialog`, `TicketCarouselDialog`).
    *   **Controller**: Business logic orchestration (`MainController`).
*   **DAO (Data Access Object) Pattern**:
    *   Abstracts data persistence logic.
    *   **Generics**: `GenericDAO<T>` provides a reusable base for common CRUD operations, reducing code duplication.
    *   **Inheritance**: `FileGenericDAO` extends the generic base to implement file-based persistence.
*   **Singleton Pattern**:
    *   Used in `AuthenticationService` to ensure a single point of control for user sessions.
*   **Encapsulation**:
    *   All models use private fields with public accessors.
    *   UI components are encapsulated within specific methods or classes.

## 3. Key Features

### 🎬 Movie Management
*   Add, Edit, Delete movies.
*   Search functionality.
*   Details include Title, Genre, Duration, Rating, and Price.

### 🎪 Showtime Management
*   Schedule movies for specific dates and times.
*   Track available seats automatically.

### 🍿 Snacks & Concessions
*   Manage snack inventory (Food/Drinks).
*   Add snacks to ticket bookings.
*   Real-time stock updates.

### 🎫 Booking System
*   Integrated booking flow: Select Movie -> Select Showtime -> Add Snacks -> Payment.
*   **Ticket Generation**: Generates visual tickets with QR codes.
*   **Payment Simulation**: Supports Cash and Credit Card.

### 📊 Reporting
*   Real-time dashboard showing:
    *   Total Revenue.
    *   Total Bookings.
    *   Total Tickets Sold.

### 🎨 UI/UX
*   **Theme**: "Cinema Red" (Dark Mode).
*   **Styling**: Custom CSS (`styles.css`) applied globally to all windows, dialogs, and alerts.
*   **Responsiveness**: Dynamic layouts using JavaFX `BorderPane`, `GridPane`, and `TabPane`.

## 4. Project Structure

```
src/main/java/com/mtbs/
├── controller/       # Business logic (MainController)
├── dao/              # Data Access Layer (GenericDAO, specific DAOs)
├── model/            # Data Entities (Movie, User, Snack, etc.)
├── service/          # Services (Authentication)
├── util/             # Utilities (Validation, QRCode)
└── view/             # UI Components (MainApp, Dialogs)

src/main/resources/
└── styles.css        # Application Theme
```

## 5. Setup & Execution

### Prerequisites
*   Java JDK 21 or higher.
*   Maven.

### Running the Application
A batch script is provided for easy execution:

```powershell
.\run-mtbs.bat
```

This script handles:
1.  Maven compilation.
2.  Resource copying (CSS).
3.  Application launch.

### Default Credentials
*   **Admin**: `Raja` / `Raja1020`
*   **Cashier**: `Roise` / `Roise1020`

## 6. Conclusion
The project successfully implements all required features with a focus on clean code, OOP principles, and a polished user interface. The modular design allows for easy future extensions, such as adding database support or network capabilities.
