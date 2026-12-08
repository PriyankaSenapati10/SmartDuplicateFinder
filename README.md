# Smart-Duplicate File Finder

A Java-based desktop application for detecting and managing exact duplicate files using **SHA-256 hashing** and custom **Data Structures & Algorithms**.

## 📌 Overview

Smart-Duplicate File Finder recursively scans a selected folder, compares files using their SHA-256 hash values, and groups files with identical content as duplicates.

The application also provides filename search, date filtering, safe duplicate management, and Undo functionality.

## ✨ Features

- 📂 Recursive folder scanning
- 🔐 Exact duplicate detection using SHA-256
- 🔎 Filename prefix search
- 📅 Date-based filtering
- 📁 Move duplicates to a review folder
- ↩️ Undo recent file movements
- 📊 Rank duplicate groups by wasted storage
- 🖥️ Java Swing/AWT GUI

## 🧠 Data Structures Used

| Data Structure | Purpose |
|---|---|
| MyHashMap | Duplicate file grouping |
| MyTrie | Filename prefix search |
| MyBST | Date-based filtering |
| MyStack | Undo functionality |
| MyMinHeap | Ranking duplicate groups |

## ⚙️ Technologies

- Java
- Java Swing / AWT
- SHA-256 / MessageDigest
- Java File I/O
- Data Structures & Algorithms
- Git / GitHub

## 📁 Project Structure

```text
Smart-Duplicate-File-Finder/
│
├── src/
│   └── main/
│       ├── core/
│       │   ├── DuplicateFinder.java
│       │   ├── FileOrganizer.java
│       │   ├── FileScanner.java
│       │   ├── HashUtil.java
│       │   └── ReviewFolderManager.java
│       │
│       ├── datastructure/
│       │   ├── MyBST.java
│       │   ├── MyHashMap.java
│       │   ├── MyMinHeap.java
│       │   ├── MyStack.java
│       │   └── MyTrie.java
│       │
│       ├── model/
│       │   └── FileRecord.java
│       │
│       ├── SwingUI/
│       │   ├── ActionPanel.java
│       │   ├── DateRangePanel.java
│       │   ├── DuplicatePanel.java
│       │   ├── MainWindow.java
│       │   └── SearchPanel.java
│       │
│       └── Main.java
│
├── .gitignore
└── README.md
```

## 🔄 How It actually Works

```text
Select Folder
     ↓
Scan Files
     ↓
Generate SHA-256 Hash
     ↓
Group Matching Files
     ↓
Display Duplicates
     ↓
Search / Filter
     ↓
Move to Review Folder
     ↓
Undo if Required
```

## 🚀 Future Scope

- Near-duplicate detection
- Multiple-folder scanning
- File previews
- Storage-usage visualization
- Additional sorting and filtering

## 👩‍💻 Developer

**Tanya Tejaswi**

Bachelor of Technology – Computer Science and Engineering
