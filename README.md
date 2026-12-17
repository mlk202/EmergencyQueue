# Emergency Room Patient Queue

**Data Structures course project**

## Group Members

| Name | Student ID | Department |
| --- | --- | --- |
| Melike Çelen | 240504018 | Software Engineering |
| Ahmet Alperen Doğan | 240504009 | Software Engineering |

A Java application that manages an emergency room waiting list. Patients are treated by **urgency** (1 = critical, 5 = non-urgent); patients with the same urgency are treated in **arrival order**.

The same problem is solved with two data structures, which are then compared:

| Structure | Add | Poll (call next) | Peek | Update / Remove |
| --- | --- | --- | --- | --- |
| Min-Heap (`HeapEmergencyQueue`) | O(log n) | O(log n) | O(1) | O(n) search + O(log n) |
| Sorted Linked List (`SortedListEmergencyQueue`) | O(n) | O(1) | O(1) | O(n) |

Both structures are implemented from scratch (no built-in collections).

## Files

| File | Purpose |
| --- | --- |
| `Patient.java` | One patient; `compareTo` decides who is treated first |
| `EmergencyQueue.java` | Interface shared by both queue implementations |
| `HeapEmergencyQueue.java` | Array-based binary min-heap |
| `SortedListEmergencyQueue.java` | Singly linked list kept in sorted order |
| `PatientDataset.java` | Reads the realistic test data from `data/patients.csv` |
| `DatasetGenerator.java` | Creates `data/patients.csv` (run once; same file every time) |
| `Benchmark.java` | Measures add, poll and update times for both structures and checks that both return the same order |
| `Main.java` | Console menu |
| `EmergencyRoomGUI.java` | Graphical interface (Swing) |

## Test data

`data/patients.csv` holds 500 simulated emergency room patients (name, complaint, urgency). Real patient records are protected health data: public research databases such as MIMIC-IV-ED require credentialed access, so the records are simulated but follow published real-world statistics:

- **Urgency mix** = the average of two US emergency departments (about 166,000 triage records) reported by Ivanov et al., *Improving Emergency Department ESI Acuity Assignment Using Machine Learning and Clinical Natural Language Processing* ([arXiv:2004.05184](https://arxiv.org/abs/2004.05184)): about 0.4% level 1, 12% level 2, 50% level 3, 32% level 4, 5% level 5.
- **Complaints** were matched to levels by us, following the five-level Emergency Severity Index (ESI) definitions, e.g. *Cardiac arrest* = 1, *Broken arm* = 3, *Prescription refill* = 5.
- `DatasetGenerator.java` builds the file: it turns the percentages into patient counts (3, 59, 250, 162, 26), gives each patient a random name and a complaint that fits the level, shuffles them and writes the CSV. A fixed random seed makes every run produce the same file.
- Names are randomly combined common Turkish first and last names; they are not real people.

- GUI: **Load 20 Patients** adds the next 20 patients from the file.
- Console menu: option 7 loads any number of them.
- Benchmark: builds its 1,000 / 10,000 / 50,000 patients by sampling this file.

## How to run

**Quickest (no VS Code needed):** download `EmergencyRoom.jar` from this repository and double-click it, or run `java -jar EmergencyRoom.jar` in a terminal. The patient dataset is built into the file, so it works from any folder. Java 17 or newer is required. On Windows, `Start Emergency Room.bat` in the project folder opens it too.

**From VS Code:** open the folder in VS Code (Extension Pack for Java), then press **Run** above `main` in:

- `EmergencyRoomGUI.java` for the graphical interface
- `Main.java` for the console menu (option 6 runs the benchmark)

From a terminal:

```
javac -d bin src/*.java
java -cp bin EmergencyRoomGUI
java -cp bin Main
java -cp bin DatasetGenerator
```

## Benchmark results (sample run, realistic test data)

| N | Heap Add | List Add | Heap Poll | List Poll | Heap Update | List Update |
| --- | --- | --- | --- | --- | --- | --- |
| 1,000 | 0.4 ms | 6.9 ms | 1.0 ms | 0.1 ms | 2.4 ms | 5.3 ms |
| 10,000 | 0.8 ms | 143 ms | 7.0 ms | 0.6 ms | 26 ms | 85 ms |
| 50,000 | 2.3 ms | 4,129 ms | 10.9 ms | 0.8 ms | 244 ms | 3,592 ms |

Times vary from run to run and between computers; the pattern stays the same. The heap is far faster at adding patients; the sorted list is slightly faster at removing the next patient. Because new patients arrive constantly in an emergency room, the heap is the better overall choice.
