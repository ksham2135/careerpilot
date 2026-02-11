# CareerPilot - AI Career Guidance System

![Java](https://img.shields.io/badge/Java-17-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.2-brightgreen) ![License](https://img.shields.io/badge/License-MIT-blue)

A production-grade full-stack application designed to help freshers analyze their skills, identify gaps, and generate personalized career roadmaps for placement preparation.

## 🌟 Features

### Core Functionality
- **🎯 Skill Analysis Engine**: Weighted algorithm that calculates job readiness score by matching user skills against job requirements
- **🗺️ Personalized Roadmaps**: Auto-generated learning paths with estimated time and curated resources
- **📊 Gap Identification**: Identifies missing skills and prioritizes them by importance
- **👤 User Management**: Secure authentication with BCrypt password hashing
- **👑 Admin Panel**: Manage job roles and their skill requirements
- **📈 Progress Tracking**: Monitor skill levels and readiness improvements

### Technical Highlights
- **Weighted Scoring Algorithm**: Sophisticated skill matching based on proficiency levels and importance weights
- **Clean Architecture**: Separation of concerns with clear layers (Entity, Repository, Service, Controller)
- **RESTful API**: Well-designed endpoints following REST principles
- **Modern UI**: Responsive design with gradients, animations, and glassmorphism
- **H2 In-Memory Database**: Zero setup for development, easy switch to MySQL for production

## 🚀 Quick Start

### Prerequisites
```bash
- Java 17 or higher
- Maven 3.6+
- (Optional) MySQL 8.0+ for production
```

### Installation & Running

1. **Clone the repository**
```bash
cd c:\Users\Krishna\OneDrive\Desktop\careerpilot
```

2. **Build the project**
```bash
mvn clean package
```

3. **Run the application**
```bash
mvn spring-boot:run
```

4. **Access the application**
- Main Application: http://localhost:8080
- H2 Console (dev): http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:careerpilot`
  - Username: `sa`
  - Password: (leave empty)

## 👥 Demo Credentials

### Regular User
- **Email**: john@example.com
- **Password**: password123

### Admin User
- **Email**: admin@careerpilot.com
- **Password**: password123

## 📁 Project Structure

```
careerpilot/
├── src/
│   ├── main/
│   │   ├── java/com/careerpilot/
│   │   │   ├── CareerPilotApplication.java
│   │   │   ├── config/                 # Security & CORS config
│   │   │   ├── controller/             # REST API endpoints
│   │   │   ├── service/                # Business logic layer
│   │   │   ├── repository/             # Data access layer
│   │   │   ├── model/
│   │   │   │   ├── entity/             # JPA entities
│   │   │   │   └── dto/                # Data transfer objects
│   │   │   ├── exception/              # Custom exceptions
│   │   │   └── util/                   # Utility classes
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── data.sql                # Seed data
│   │       └── static/                 # Frontend files
│   │           ├── index.html
│   │           ├── login.html
│   │           ├── register.html
│   │           ├── dashboard.html
│   │           ├── admin.html
│   │           ├── css/styles.css
│   │           └── js/
│   │               ├── auth.js
│   │               ├── dashboard.js
│   │               └── admin.js
│   └── test/                           # Test files
└── pom.xml
```

## 🔧 Technology Stack

### Backend
- **Java 17**: Modern Java with latest features
- **Spring Boot 3.2.2**: Framework for rapid development
- **Spring Data JPA**: Simplified data access
- **Spring Security**: Authentication & authorization
- **Hibernate**: ORM for database operations
- **H2 Database**: In-memory database for development
- **MySQL**: Production database (optional)
- **Maven**: Build & dependency management

### Frontend
- **HTML5**: Semantic markup
- **CSS3**: Modern styling with custom properties
- **JavaScript ES6+**: Dynamic interactions
- **Bootstrap 5**: Responsive grid system
- **Font Awesome**: Icon library

## 📡 API Endpoints

### Authentication
```
POST /api/auth/register  - Register new user
POST /api/auth/login     - User login
GET  /api/auth/user/{id} - Get user info
```

### Skills Management
```
GET    /api/skills                    - Get all skills
GET    /api/skills/user/{userId}      - Get user's skills
POST   /api/skills/user               - Add user skill
PUT    /api/skills/user               - Update skill proficiency
DELETE /api/skills/user/{userId}/{skillId} - Remove skill
POST   /api/skills/analyze            - Analyze skills for job role
```

### Roadmap
```
POST /api/roadmap/generate            - Generate new roadmap
GET  /api/roadmap/user/{userId}       - Get latest roadmap
GET  /api/roadmap/{roadmapId}         - Get specific roadmap
```

### Job Roles (Public)
```
GET /api/jobs           - List all job roles
GET /api/jobs/{roleId}  - Get job role details
```

### Admin (Protected - Admin Only)
```
GET    /api/admin/roles               - List all job roles
POST   /api/admin/roles               - Create job role
DELETE /api/admin/roles/{roleId}      - Delete job role
GET    /api/admin/roles/{roleId}/skills - Get role skills
POST   /api/admin/roles/{roleId}/skills - Add skill to role
GET    /api/admin/stats               - Get statistics
```

## 🧮 Skill Analysis Algorithm

The weighted scoring algorithm works as follows:

1. **Fetch Requirements**: Get all skills required for the target job role with their weights and required levels
2. **Calculate Total Weight**: Sum all skill weights for normalization
3. **For Each Required Skill**:
   - If user has the skill:
     - `contributionScore = (userLevel / 5) × (weight / totalWeight) × 100`
   - If user doesn't have it: Mark as missing with priority based on weight
4. **Readiness Score**: Sum of all contribution scores (0-100%)
5. **Recommendations**: Generated based on score threshold

**Example**:
- Job requires Java (weight: 10, level: 4)
- User has Java at level 3
- Total weight: 50
- Contribution: (3/5) × (10/50) × 100 = 12%

## 🎨 Design Philosophy

The UI follows modern web design principles:
- **Gradients**: Purple-pink gradient theme for visual appeal
- **Glassmorphism**: Frosted glass effect for depth
- **Micro-animations**: Smooth transitions and hover effects
- **Responsive**: Mobile-first design approach
- **Accessibility**: Semantic HTML and ARIA labels

## 🔒 Security Features

- BCrypt password hashing (strength 12)
- CSRF protection
- Role-based access control (USER, ADMIN)
- Input validation at both client and server sides
- SQL injection prevention via JPA

## 🌱 Database Schema

### Key Tables
- **users**: User accounts with roles
- **skills**: Master skill catalog
- **job_roles**: Available career paths
- **job_role_skills**: Skills required for each role (with weights)
- **user_skills**: User's skill inventory (with proficiency)
- **career_roadmaps**: Generated learning plans
- **roadmap_steps**: Individual learning steps

## 🔄 Switching to MySQL (Production)

1. Update `application.properties`:
```properties
spring.profiles.active=prod
```

2. Configure MySQL in `application-prod.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/careerpilot
spring.datasource.username=root
spring.datasource.password=yourpassword
```

3. Create database:
```sql
CREATE DATABASE careerpilot;
```

## 🎯 Use Cases & User Flows

### Student Flow
1. Register → Login
2. Add current skills with proficiency levels
3. Select target job role → Run analysis
4. View readiness score and skill gaps
5. Generate personalized roadmap
6. Follow learning path with resources

### Admin Flow
1. Login as admin
2. Create new job roles
3. Add required skills with weights
4. Monitor system statistics

## 📚 Interview Talking Points

This project demonstrates:
1. **Clean Architecture**: Clear separation between layers
2. **Design Patterns**: Repository, Service, DTO patterns
3. **Algorithm Design**: Custom weighted scoring algorithm
4. **Database Design**: Normalized schema with proper relationships
5. **Security Best Practices**: Password hashing, role-based access
6. **RESTful API Design**: Resource-based endpoints
7. **Frontend Integration**: AJAX/Fetch API usage
8. **Responsive Design**: Mobile-friendly layouts
9. **Error Handling**: Global exception handling
10. **Production Readiness**: Environment profiles, logging

## 🚧 Future Enhancements

- [ ] Integration with external AI APIs (OpenAI, Gemini)
- [ ] Mock interview question generator
- [ ] Resume analyzer and feedback
- [ ] Progress charts and analytics
- [ ] Email notifications
- [ ] Social login (Google, GitHub)
- [ ] Skill certificates
- [ ] Peer comparison
- [ ] Job recommendations

## 📝 License

This project is created for educational and portfolio purposes. Feel free to use and modify.

## 👨‍💻 Author

Built with ❤️ for freshers preparing for placements

---

**Note**: This is a production-grade full-stack application showcasing modern Java backend development, clean architecture, and responsive frontend design. Perfect for demonstrating technical skills in interviews!
