# Momentum 🚀
### Adaptive Personal Productivity & Task Management Android Application

**Momentum** is a personal productivity and task management application designed to help users plan their work, prioritize important tasks, maintain productive habits, and track their progress.

Built with **Kotlin and Jetpack Compose**, Momentum follows a structured architecture with a focus on modularity, maintainability, and offline-first functionality.

> **Version:** 1.0  
> **Platform:** Android  
> **Language:** Kotlin  
> **Package:** `com.example.momentum`

---

## ✨ Features

### 1. Task Management
- Create and manage daily tasks.
- Set task priorities: Low, Medium, and High.
- Set due dates and track deadlines.
- Mark tasks as completed or pending.
- Delete tasks.
- Filter tasks by All, Pending, Completed, and Overdue.

### 2. Recurring Task Management
- Create recurring tasks.
- Configure daily recurring schedules.
- Set daily due times.
- View all recurring task rules.
- Pause and resume recurring tasks.
- Edit recurring task details.
- Delete recurring task rules while preserving previously generated task occurrences.

### 3. Smart Task Prioritization
- Automatically calculate task priority scores.
- Organize tasks based on their importance and scheduling information.
- Help users identify which tasks need attention first.

### 4. Productivity Dashboard
- View daily productivity statistics.
- Track completed and remaining tasks.
- Monitor task completion percentages.
- View recommended next actions.

### 5. Smart Recommendations
- Generate productivity recommendations.
- Display recommendations with explanations.
- Help users decide what to focus on next.

### 6. Productivity Tracking & Analytics
- Track task completion.
- Monitor productivity records.
- Analyze productivity trends.
- Support productivity insights and performance tracking.

### 7. Notifications & Reminders
- Task reminder notifications.
- Completion notifications.
- Scheduled reminders.
- Notification permission handling.

### 8. Profile & Settings
- Dedicated profile section.
- Application settings.
- Notification-related configuration.

---

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Jetpack Compose | Modern declarative UI |
| Material 3 | UI components and design |
| Room Database | Local data persistence |
| Kotlin Coroutines | Asynchronous operations |
| Kotlin Flow | Reactive data streams |
| MVVM | Application architecture |
| Android SDK | Android application development |
| Git & GitHub | Version control and collaboration |

---

## 🏗️ Project Architecture

Momentum follows a modular, layered architecture that separates UI, business logic, data management, and application services.

```text
com.example.momentum
│
├── core
│   ├── common
│   │   ├── Result.kt
│   │   └── UiState.kt
│   │
│   ├── navigation
│   │   ├── MomentumNavigation.kt
│   │   └── screen.kt
│   │
│   ├── ui
│   │   ├── components
│   │   │   ├── EmptyState.kt
│   │   │   ├── LoadingView.kt
│   │   │   ├── MomentumButtonBar.kt
│   │   │   ├── MomentumButton.kt
│   │   │   ├── Momentum card.kt
│   │   │   ├── MomentumFab.kt
│   │   │   └── MomentumTopBar.kt
│   │   │
│   │   └── theme
│   │       ├── Color.kt
│   │       ├── Theme.kt
│   │       └── Type.kt
│   │
│   └── util
│       ├── Constants.kt
│       └── DateTimeUnits.kt
│
├── data
│   ├── local
│   │   ├── dao
│   │   │   ├── CompletionDao.kt
│   │   │   ├── FocusSessionDao.kt
│   │   │   ├── HabitDao.kt
│   │   │   ├── ProductivityRecordDao.kt
│   │   │   ├── RecurringTaskDao.kt
│   │   │   └── TaskDao.kt
│   │   │
│   │   ├── database
│   │   │   └── MomentumDatabase.kt
│   │   │
│   │   ├── entity
│   │   │   ├── CompletionEntity.kt
│   │   │   ├── DailyTaskEntity.kt
│   │   │   ├── FocusSessionEntity.kt
│   │   │   ├── HabitEntity.kt
│   │   │   ├── ProductivityRecordEntity.kt
│   │   │   ├── RecurringTaskEntity.kt
│   │   │   └── TaskEntity.kt
│   │   │
│   │   ├── mapper
│   │   │   ├── CompletionMapper.kt
│   │   │   ├── FocusSessionMapper.kt
│   │   │   ├── HabitMapper.kt
│   │   │   ├── ProductivityRecordMapper.kt
│   │   │   └── TaskMapper.kt
│   │   │
│   │   └── RecurringTaskGenerator
│   │
│   ├── remote
│   │   ├── datasource
│   │   │   └── RemoteDataSource.kt
│   │   ├── dto
│   │   │   ├── FocusSessionDto.kt
│   │   │   ├── HabitDto.kt
│   │   │   ├── ProductivityRecordDto.kt
│   │   │   └── TaskDao.kt
│   │   └── mapper
│   │       └── RemoteMapper.kt
│   │
│   └── repository
│       ├── FocusRepository.kt
│       ├── HabitRepository.kt
│       ├── ProductivityRepository.kt
│       └── TaskRepository.kt
│
├── domain
│   ├── model
│   │   ├── Completion.kt
│   │   ├── FocusSession.kt
│   │   ├── Habit.kt
│   │   ├── ProductivityInsight.kt
│   │   ├── ProductivityRecord.kt
│   │   ├── Recommendation.kt
│   │   └── Task.kt
│   │
│   ├── productivity
│   │   ├── analytics
│   │   │   └── ProductivityAnalysisEngine.kt
│   │   ├── momentum
│   │   │   └── MomentumScoreEngine.kt
│   │   ├── planning
│   │   │   └── AdaptivePlanningEngine.kt
│   │   ├── prioritization
│   │   │   └── TaskPriorityEngine.kt
│   │   ├── recommendation
│   │   │   └── RecommendationEngine.kt
│   │   └── recovery
│   │       └── MissedTaskRecoveryEngine.kt
│   │
│   ├── repository
│   │   ├── FocusRepository.kt
│   │   ├── HabitRepository.kt
│   │   ├── ProductivityRepository.kt
│   │   └── TaskRepository.kt
│   │
│   └── usecase
│       ├── GetHabitUseCase.kt
│       ├── UpdateHabitUseCase.kt
│       ├── AddHabitUseCase.kt
│       ├── AddTaskUseCase.kt
│       ├── CompleteFocusSessionUseCase.kt
│       ├── CompleteHabitUseCase.kt
│       ├── CompleteTaskUseCase.kt
│       ├── DeleteHabitUseCase.kt
│       ├── DeleteTaskUseCase.kt
│       ├── GetFocusSessionsUseCase.kt
│       ├── GetProductivityDataUseCase.kt
│       ├── GetTasksUseCase.kt
│       ├── StartFocusSessionUseCase.kt
│       └── UpdateTaskUseCase.kt
│
├── feature
│   ├── analytics
│   │   ├── AnalyticsScreen.kt
│   │   └── AnalyticsViewModel.kt
│   │
│   ├── focus
│   │   ├── FocusScreen.kt
│   │   └── FocusViewmodel.kt
│   │
│   ├── habits
│   │   ├── AddHabitScreen.kt
│   │   ├── HabitItem.kt
│   │   ├── HabitsScreen.kt
│   │   └── HabitViewModel.kt
│   │
│   ├── home
│   │   ├── HomeScreen.kt
│   │   └── HomeViewModel.kt
│   │
│   ├── onboarding
│   │   ├── OnboardingScreen.kt
│   │   └── OnboardingViewModel.kt
│   │
│   ├── profile
│   │   ├── ProfileScreen.kt
│   │   └── ProfileViewModel.kt
│   │
│   ├── recommendation
│   │   ├── RecommendationScreen.kt
│   │   └── RecommendationViewModel.kt
│   │
│   ├── settings
│   │   ├── SettingScreen.kt
│   │   └── SettingsViewModel.kt
│   │
│   └── tasks
│       ├── AddTaskScreen.kt
│       ├── TaskItem.kt
│       ├── TasksScreen.kt
│       └── TaskViewModel.kt
│
├── notification
│   ├── manager
│   │   └── MomentumNotificationManager.kt
│   ├── receiver
│   │   └── ReminderReceiver.kt
│   └── scheduler
│       └── ReminderScheduler.kt
│
├── viewmodel
│   └── TaskViewModel.kt
│
└── MainActivity.kt
```

## 📥 Installation

You can install Momentum on your Android device using either of the following methods.

### Method 1: Install using the APK

If an APK is available in the project's GitHub Releases:

1. Open the Momentum GitHub repository.
2. Navigate to the **Releases** section.
3. Open the latest release, **v1.0**.
4. Download the APK file.
5. Transfer it to your Android device if downloaded on a computer.
6. Open the downloaded APK on your device.
7. If prompted, allow your browser or file manager to install unknown apps.
8. Tap **Install**.
9. Open Momentum and start organizing your productivity.

> Only install APK files from the official project repository or another trusted source.

### Method 2: Build and install using Android Studio

1. Clone the repository:

```bash
git clone https://github.com/YOUR_USERNAME/Momentum.git
```

2. Open Android Studio.
3. Select **Open** and choose the cloned project folder.
4. Allow Gradle to sync and download the required dependencies.
5. Connect your Android device using USB debugging, or start an Android emulator.
6. Select the target device.
7. Click the **Run ▶** button.

Android Studio will build and install Momentum on the selected device.

### Generate an APK manually

To generate a debug APK, run:

```bash
./gradlew assembleDebug
```

On Windows:

```bash
gradlew.bat assembleDebug
```

The generated APK is normally located at:

```text
app/build/outputs/apk/debug/app-debug.apk
```
For a release APK, use Android Studio's **Build → Generate Signed Bundle / APK** option and follow the signing process.

> A release APK should be signed before distribution. Keep your signing credentials private and never commit them to GitHub.

## 📱 Application Details

| Property | Value |
| Application Name | Momentum |
| Package Name | `com.example.momentum` |
| Version | 1.0 |
| Platform | Android |
| Development Language | Kotlin |
| UI Framework | Jetpack Compose |
| Database | Room |

## 🔮 Future Improvements

Potential enhancements for upcoming versions include:

- Interactive first-time user tutorials.
- Enhanced productivity analytics.
- More adaptive task scheduling.
- Advanced habit tracking.
- Improved focus session experience.
- Enhanced productivity scoring.
- Additional personalization options.

## 🤝 Contributing

Contributions, suggestions, and feedback are welcome.

If you would like to contribute:

1. Fork this repository.
2. Create a new feature branch.
3. Make your changes.
4. Test your implementation.
5. Submit a Pull Request.

## 👨‍💻 Developer

**Momentum** is developed as an Android application project focused on personal productivity, intelligent task management, and adaptive planning.

## 📄 License

Add a license to this repository before permitting reuse or redistribution. Until then, all rights are reserved by the copyright holder.

**Plan. Prioritize. Execute. Track. Analyze. Adapt.**

### Make every day count with Momentum. 🚀