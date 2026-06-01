<h1 align="center">✨ Fullstack Chat & Video Calling App ✨</h1>

Highlights:

- 🌐 Real-time Messaging with Typing Indicators & Reactions
- 📹 1-on-1 and Group Video Calls with Screen Sharing & Recording
- 🔐 JWT Authentication & Protected Routes
- 🌍 Language Exchange Platform with 32 Unique UI Themes
- ⚡ Tech Stack: **React + Spring Boot + MySQL + TailwindCSS + TanStack Query**
- 🧠 Global State Management with Zustand
- 🚨 Error Handling (Frontend & Backend)
- 🎯 Built with Scalable Technologies like Stream

---

## 🧪 .env Setup

### Backend (`/backend`)
Create a `.env` file in the `backend` directory:
```
DB_USERNAME=root
DB_PASSWORD=rootpassword
JWT_SECRET=your_long_secret_key
STREAM_API_KEY=your_stream_api_key
STREAM_API_SECRET=your_stream_api_secret
```

### Frontend (`/frontend`)
Create a `.env` file in the `frontend` directory:
```
VITE_STREAM_API_KEY=your_stream_api_key
```

---

## 🔧 Run the Backend (Spring Boot + MySQL)

First, start the MySQL database using Docker:
```bash
docker-compose up -d
```

Then, run the Spring Boot application:
```bash
cd backend
./mvnw spring-boot:run
```

## 💻 Run the Frontend (React + Vite)

```bash
cd frontend
npm install
npm run dev
```
