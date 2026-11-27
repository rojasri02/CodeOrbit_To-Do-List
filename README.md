# 🐼 PandaTasks – To Do List App

<p align="center">
  <b>Organize your day. One task at a time.</b>
</p>

<p align="center">
  A cute and intuitive Android task management application designed to help users stay organized, manage daily activities, and improve productivity.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-green?style=for-the-badge&logo=android" />
  <img src="https://img.shields.io/badge/Language-Kotlin-purple?style=for-the-badge&logo=kotlin" />
  <img src="https://img.shields.io/badge/UI-XML-orange?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Database-SQLite-blue?style=for-the-badge" />
</p>

---

## 📌 About the Project

**PandaTasks** is an Android-based To Do List application developed using Kotlin and XML. It helps users manage their daily activities by allowing them to create, organize, schedule, and track tasks efficiently.

The application combines useful task management features with a cute panda-themed interface, calendar-based scheduling, reminder notifications, and Light/Dark mode support to provide a simple and enjoyable user experience.

---

## ✨ Features

### 📝 Task Management
- Create new tasks with title and description.
- Edit existing tasks.
- Delete tasks.
- Mark tasks as completed.
- Track pending and completed activities.

### 📅 Calendar Management
- View tasks according to dates.
- Navigate between months.
- Select specific dates.
- Organize daily activities through the calendar.

### 🔔 Task Reminders
- Schedule reminders for important tasks.
- Set reminder times.
- Receive notifications for scheduled activities.

### 🗂️ Categories
- Organize tasks into different categories.
- View category-wise tasks.
- Track category-wise task counts.

### ✅ Completed Tasks
- View completed tasks separately.
- Track the number of completed tasks.
- Maintain a record of finished activities.

### 🔍 Search & Filtering
- Search for specific tasks.
- Filter tasks for easier organization and access.

### 🌙 Theme Customization
- Light Mode.
- Dark Mode.
- Switch themes through the Settings screen.

### ⚙️ Settings
- Theme preferences.
- Notification settings.
- Language option.
- About section.
- Help section.
- Privacy section.

---

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Application logic and functionality |
| XML | User interface design |
| SQLite | Local task data storage |
| Android Studio | Development environment |
| Gradle | Build and dependency management |
| Android SDK | Android application development |

---

## 🔄 Application Workflow

```mermaid
flowchart TD
    A[Launch PandaTasks] --> B[Welcome Screen]
    B --> C[Home Screen]
    C --> D[Create or Manage Tasks]
    D --> E[Add / Edit / Delete Tasks]
    D --> F[Set Date and Reminder]
    D --> G[Organize by Categories]
    D --> H[Mark Tasks Completed]
    E --> I[(SQLite Database)]
    F --> J[Reminder Notifications]
    G --> I
    H --> K[Completed Tasks Screen]
    C --> L[Calendar View]
    C --> M[Settings]
    M --> N[Light / Dark Mode]
```

---

## 📱 Application Screens

| Screen | Description |
|---|---|
| Welcome Screen | Introduction to PandaTasks |
| Home Screen | Task overview and task management |
| Add Task | Create new tasks with details |
| Edit Task | Modify or delete existing tasks |
| Calendar | View tasks according to dates |
| Categories | Manage and view category-wise tasks |
| Completed Tasks | View finished tasks |
| Settings | Manage preferences, themes, and notifications |

---

## 📸 Screenshots

<p align="center">
  <i>Application screenshots will be displayed below.</i>
</p>

### 🐼 Welcome Screen

<p align="center">
  <img src="Screenshots/Welcome.png" width="250" alt="PandaTasks Welcome Screen"/>
</p>

### 🏠 Home Screen

<p align="center">
  <img src="Screenshots/home (2).png" width="250" alt="PandaTasks Home Screen"/>
</p>

### ➕ Add Task Screen

<p align="center">
  <img src="Screenshots/add_task.png" width="250" alt="Add Task Screen"/>
</p>

### 📅 Calendar Screen

<p align="center">
  <img src="Screenshots/calendar.png" width="250" alt="Calendar Screen"/>
</p>

### ✅ Completed Tasks Screen

<p align="center">
  <img src="Screenshots/completed_tasks.png" width="250" alt="Completed Tasks Screen"/>
</p>

### ⚙️ Settings Screen

<p align="center">
  <img src="Screenshots/settings.png" width="250" alt="Settings Screen"/>
</p>

> Replace the screenshot images with actual PandaTasks application screenshots.

---

## 📂 Project Structure

```text
PandaTasks/
│
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/example/todolist/
│   │       │       ├── activities/
│   │       │       ├── adapters/
│   │       │       ├── database/
│   │       │       ├── models/
│   │       │       └── utils/
│   │       │
│   │       ├── res/
│   │       │   ├── layout/
│   │       │   ├── drawable/
│   │       │   └── values/
│   │       │
│   │       └── AndroidManifest.xml
│   │
│   └── build.gradle.kts
│
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## ⚙️ Installation & Setup

### 1. Clone the Repository

```bash
git clone https://github.com/rojasri02/CodeOrbit_To-Do-List.git
```

### 2. Navigate to the Project

```bash
cd To Do List
```

### 3. Open in Android Studio

- Open Android Studio.
- Select **Open**.
- Choose the cloned PandaTasks project folder.

### 4. Gradle Sync

Allow Android Studio to download the required dependencies and complete Gradle Sync.

---

## ▶️ How to Run

1. Open the PandaTasks project in Android Studio.
2. Wait for Gradle Sync to complete.
3. Connect an Android device or launch an emulator.
4. Click the **Run ▶** button.
5. The PandaTasks application will be installed and launched.

---

## 🧪 Testing

The application can be tested using the following test cases:

- Verify task creation.
- Verify task editing and deletion.
- Verify task completion functionality.
- Verify completed tasks are displayed separately.
- Verify category selection and category counts.
- Verify calendar navigation and date selection.
- Verify reminder scheduling and notifications.
- Verify task search and filtering.
- Verify Light Mode and Dark Mode.
- Verify task data persistence after restarting the application.
- Verify navigation between application screens.

---

## 🚀 Future Enhancements

- ☁️ Cloud synchronization.
- 🔁 Recurring tasks.
- ⭐ Task priority levels.
- 📊 Productivity statistics and analytics.
- 💾 Backup and restore functionality.
- 📱 Home screen widgets.
- 🎨 Additional customization options.

---

## 🎯 Project Objectives

- Develop a user-friendly Android task management application.
- Implement application functionality using Kotlin.
- Design interfaces using XML.
- Store task data using SQLite.
- Implement CRUD operations for tasks.
- Provide date-based task management.
- Implement reminder notifications.
- Organize tasks using categories.
- Provide Light and Dark theme support.
- Gain practical experience in Android application development.

---

## 👩‍💻 Author

**K. Rojasri**

Android Application Development Project

---

## ⭐ Support

If you find PandaTasks useful, consider giving this repository a ⭐.

<p align="center">
  <b>Made with 💜 and 🐼</b>
</p>
