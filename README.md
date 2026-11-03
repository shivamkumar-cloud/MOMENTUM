# 🚀 Momentum
### Your Day. Your Priorities. Your Momentum.

<p align="center">
  <strong>An Adaptive Personal Productivity & Task Management Android Application</strong>
</p>

<p align="center">
  <a href="https://github.com/shivamkumar-cloud/MOMENTUM/releases/tag/v1.0">
    <img src="https://img.shields.io/badge/Download-v1.0-2EA44F?style=for-the-badge&logo=android&logoColor=white" alt="Download Momentum v1.0">
  </a>
  <a href="https://github.com/shivamkumar-cloud/MOMENTUM">
    <img src="https://img.shields.io/badge/GitHub-Repository-181717?style=for-the-badge&logo=github" alt="GitHub Repository">
  </a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Design-Material%203-6750A4?style=flat-square" alt="Material 3">
  <img src="https://img.shields.io/badge/Version-1.0-blue?style=flat-square" alt="Version 1.0">
</p>

---

## ✨ About Momentum

**Momentum** is a personal productivity and task management application built to help people take control of their daily work, focus on important tasks, develop consistent habits, and understand their productivity.

Instead of simply maintaining a to-do list, Momentum aims to make productivity more structured through task prioritization, recurring schedules, recommendations, and progress tracking.

Whether you're managing everyday responsibilities or working toward long-term goals, Momentum helps you bring more structure to your day.

> **Plan. Prioritize. Execute. Track. Analyze. Adapt.**

---

## 📥 Download Momentum

<p align="center">
  <a href="https://github.com/shivamkumar-cloud/MOMENTUM/releases/tag/v1.0">
    <img src="https://img.shields.io/badge/⬇%20DOWNLOAD%20MOMENTUM%20v1.0-Get%20for%20Android-2EA44F?style=for-the-badge" alt="Download Momentum">
  </a>
</p>

**Latest Release:** [Momentum v1.0 — First Official Release](https://github.com/shivamkumar-cloud/MOMENTUM/releases/tag/v1.0)

### Installation

1. Open the [Momentum v1.0 Release](https://github.com/shivamkumar-cloud/MOMENTUM/releases/tag/v1.0).
2. Download `Momentum-v1.0.apk` from the Assets section.
3. Transfer the APK to your Android device if necessary.
4. Open the downloaded APK.
5. Allow installation from the selected source if Android prompts you.
6. Tap **Install** and launch Momentum.

> **Note:** Only download the APK from the official repository release page.

---

## 🧭 Explore the Project

<details open>
<summary><strong>✨ Features</strong></summary>

### 1. 📝 Task Management
- Create and manage daily tasks.
- Assign Low, Medium, and High priorities.
- Set due dates and track deadlines.
- Mark tasks as completed or pending.
- Edit and delete tasks.
- Filter tasks by All, Pending, Completed, and Overdue.

### 2. 🔁 Recurring Task Management
- Create recurring tasks.
- Configure daily recurring schedules.
- Set due times for recurring tasks.
- View recurring task rules.
- Pause and resume recurring schedules.
- Edit and delete recurring task rules.
- Preserve previously generated task occurrences when recurring rules are deleted.

### 3. 🧠 Smart Task Prioritization
- Calculate task priority scores.
- Organize tasks using importance and scheduling information.
- Help identify tasks that need attention first.

### 4. 📊 Productivity Dashboard
- View daily productivity statistics.
- Track completed and remaining tasks.
- Monitor task completion percentages.
- View recommended next actions.

### 5. 💡 Smart Recommendations
- Generate productivity recommendations.
- Display recommendations with explanations.
- Help determine what to focus on next.

### 6. 📈 Productivity Tracking & Analytics
- Track task completion.
- Monitor productivity records.
- Analyze productivity trends.
- Support productivity insights and performance tracking.

### 7. 🔔 Notifications & Reminders
- Task reminder notifications.
- Completion notifications.
- Scheduled reminders.
- Notification permission handling.

### 8. 👤 Profile & Settings
- Dedicated profile section.
- Application settings.
- Notification-related configuration.

</details>

<details>
<summary><strong>🛠️ Technology Stack</strong></summary>

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Jetpack Compose | Declarative Android UI |
| Material 3 | Modern UI components and design |
| Room Database | Local data persistence |
| Kotlin Coroutines | Asynchronous operations |
| Kotlin Flow | Reactive data streams |
| MVVM | Application architecture |
| Android SDK | Android application development |
| Git & GitHub | Version control and collaboration |

</details>

<details>
<summary><strong>🏗️ Project Architecture</strong></summary>

Momentum follows a layered architecture that separates UI, business logic, data management, and application services.

```text
com.example.momentum
│
├── core
│   ├── common
│   ├── navigation
│   ├── ui
│   │   ├── components
│   │   └── theme
│   └── util
│
├── data
│   ├── local
│   │   ├── dao
│   │   ├── database
│   │   ├── entity
│   │   ├── mapper
│   │   └── RecurringTaskGenerator
│   ├── remote
│   │   ├── datasource
│   │   ├── dto
│   │   └── mapper
│   └── repository
│
├── domain
│   ├── model
│   ├── productivity
│   │   ├── analytics
│   │   ├── momentum
│   │   ├── planning
│   │   ├── prioritization
│   │   ├── recommendation
│   │   └── recovery
│   ├── repository
│   └── usecase
│
├── feature
│   ├── analytics
│   ├── focus
│   ├── habits
│   ├── home
│   ├── onboarding
│   ├── profile
│   ├── recommendation
│   ├── settings
│   └── tasks
│
├── notification
│   ├── manager
│   ├── receiver
│   └── scheduler
│
├── viewmodel
│
└── MainActivity.kt
```

### Architecture responsibilities

| Layer | Responsibility |
|---|---|
| Core | Shared UI components, navigation, themes, and utilities |
| Data | Local persistence, data sources, entities, and repositories |
| Domain | Business models, use cases, and productivity logic |
| Feature | Individual application screens and ViewModels |
| Notification | Notification management, receivers, and scheduling |

</details>

<details>
<summary><strong>💻 Build from Source</strong></summary>

Want to explore the source code or run Momentum locally?

### Prerequisites

- Android Studio
- Android SDK
- Kotlin support
- Git
- An Android device or emulator

### 1. Clone the repository

```bash
git clone https://github.com/shivamkumar-cloud/MOMENTUM.git
```

### 2. Open the project

Open the cloned `MOMENTUM` folder in Android Studio.

### 3. Sync Gradle

Allow Android Studio to sync Gradle and download the required dependencies.

### 4. Run the application

Connect an Android device with USB debugging enabled or start an emulator.

Click the **Run ▶** button in Android Studio.

### Build a Debug APK

On Windows:

```bash
gradlew.bat assembleDebug
```

On macOS/Linux:

```bash
./gradlew assembleDebug
```

The generated debug APK is normally located at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Generate a Release APK

In Android Studio, select:

`Build → Generate Signed Bundle / APK → APK`

Follow the signing wizard to generate a signed release APK.

> Keep your signing keystore and passwords private. Never commit them to GitHub.

</details>

---

## 🗺️ Development Roadmap

Momentum v1.0 establishes the first official release and its core productivity features.

Potential improvements for future versions:

- [ ] Interactive first-time user tutorial.
- [ ] Enhanced productivity analytics.
- [ ] More adaptive task scheduling.
- [ ] Advanced habit tracking.
- [ ] Improved focus session experience.
- [ ] Enhanced productivity scoring.
- [ ] Additional personalization options.

---

## 🤝 Contributing

Ideas, suggestions, and contributions are welcome!

If you would like to contribute:

1. Fork this repository.
2. Create a feature branch.

   ```bash
   git checkout -b feature/your-feature-name
   ```

3. Make your changes.
4. Test your implementation.
5. Commit your changes.

   ```bash
   git commit -m "feat: describe your changes"
   ```

6. Push your branch and submit a Pull Request.

---

## 👨‍💻 Developer

**Momentum** is an Android application project focused on personal productivity, intelligent task management, and adaptive planning.

**Developed by:** [Shivam Kumar](https://github.com/shivamkumar-cloud)

**GitHub Repository:** [shivamkumar-cloud/MOMENTUM](https://github.com/shivamkumar-cloud/MOMENTUM)

---

## 📄 License

No open-source license has currently been specified for this repository. All rights are reserved by the copyright holder unless a license is added.

---

<p align="center">
  <strong>PLAN. PRIORITIZE. EXECUTE. TRACK. ANALYZE. ADAPT.</strong>
</p>

<h3 align="center">🚀 Make Every Day Count with Momentum.</h3>

<p align="center">
  <a href="https://github.com/shivamkumar-cloud/MOMENTUM">
    ⭐ Star this repository if you find Momentum interesting!
  </a>
</p>
