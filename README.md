# Plagiarism Checker - OS2 Project #6

Multithreaded plagiarism detector for Java submissions with a Swing GUI.

## Run
```
./run.sh                 (Linux/Mac)         run.bat            (Windows)
./run.sh /path/to/dir    (custom directory)
```
Needs JDK 17+ (text blocks / `Files.readString`). In the GUI: choose the directory (or Browse),
set the threshold (default 70 %) and thread count (default = number of CPU cores), press **Start Analysis**.

`TestSubmissions/` has 12 teams: 8 originals and 4 disguised copies
(Team8 = Team1, Team9 = Team3, Team10 = Team5, Team11 = Team2) with renamed variables/classes,
reordered methods and added comments. Expected result: those 4 pairs are flagged (97-100 %).

## Pipeline
| Step | Class | What it does |
|------|-------|--------------|
| Load | `SubmissionsLoader` | each sub-directory = one team; all `.java` files are concatenated |
| Clean | `CodePreprocessor` | removes `//`, `/* */` and Javadoc comments (state machine, respects strings/chars/text blocks) |
| Tokenize | `Tokenizer` | words, numbers, symbols; every non-keyword identifier becomes `ID`; whitespace dropped |
| 3-grams | `NGramGenerator` | set of every 3 consecutive tokens |
| Similarity | `SimilarityCalculator` | Jaccard: `|A ∩ B| / |A ∪ B| × 100` |

## Threading model
* **Main/GUI thread** - identifies the submissions and shows them; never blocks (work runs on a *Controller* thread).
* **Phase 1 - `PreparationManager`**: `numThreads` workers take submission indexes from an `AtomicInteger`
  (each submission is prepared exactly once). `join()` on all workers is the **barrier** - comparison cannot start before
  every submission is prepared.
* **Phase 2 - `ComparisonManager`**: all N(N-1)/2 `ComparisonPair`s are put in a **shared queue**;
  each thread repeatedly polls the next pair (`synchronized(sharedQueue)`).
  The **similarity matrix and the suspicious list** are shared, so they are updated inside `synchronized(this)`.
  The progress counter is an `AtomicInteger`. A `CountDownLatch` tells the controller when all threads are done.
* **GUI updates**: worker threads call `initProgressBar`, `updateThreadStatus`, `onPairCompared`; these only
  post work with `SwingUtilities.invokeLater`, so Swing is touched from the Event Dispatch Thread only (real-time updates, no races).
  A copy (snapshot) of the suspicious list is sent to the GUI so the GUI never reads the shared list while threads modify it.
  A 40 ms sleep per pair makes the live updates visible.

## GUI output
colored N×N matrix (green = different, red = similar, dark outline = above threshold, hover for details),
table of suspicious pairs sorted by similarity, progress bar (#compared / #total), current work of every thread,
total execution time (live clock, final value when done).

Measured on the test set (66 pairs): 4 threads ≈ 0.77 s, 1 thread ≈ 2.74 s.
