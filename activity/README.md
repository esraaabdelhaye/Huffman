# Part 1: Weighted Activity Selection

O(n log n) dynamic programming solution: sort by finish time, binary search for the
last compatible activity, then `dp[i] = max(dp[i-1], dp[p] + weight)`.
Two activities are compatible when `finish <= start` (touching is allowed).

All commands below are for PowerShell and are run from inside the `activity` folder.
Replace `<id>` with your academic id everywhere.

## Folder layout

```
activity/
├── src/
│   ├── ActivityMain.java                # reads the input file, writes <name>_<id>.out
│   └── WeightedActivitySelection.java   # the algorithm: maxWeight(long[][] rows)
├── testcases/                           # X.in inputs and X.expected answers
├── manifest.txt                         # Main-Class: ActivityMain
└── activity_<id>.jar                    # created by the build commands, in THIS folder
```

The jar is created in the `activity` folder, next to `manifest.txt`. Submit that file.

## 1. Build the jar

```powershell
Remove-Item -Recurse -Force out -ErrorAction SilentlyContinue
mkdir out
javac -d out src\ActivityMain.java src\WeightedActivitySelection.java
jar cfe activity_23010276.jar ActivityMain -C out . -C src .
```

The last `-C src .` puts the `.java` files inside the jar, as the assignment requires.
Rebuild with the same four commands every time you change the code.

Check that the jar contains the classes and the sources:

```powershell
jar tf activity_2010276.jar
```

You should see `ActivityMain.class`, `WeightedActivitySelection.class`,
`ActivityMain.java`, `WeightedActivitySelection.java` and `META-INF/MANIFEST.MF`.

## 2. Run the jar on one input

The input path must be absolute. `$PWD` is the current folder, so this works as is:

```powershell
java -jar activity_23010276.jar "$PWD\testcases\1.in"
```

The output is written next to the input as `test01_sample_<id>.out`. Print it and the expected answer:

```powershell
Get-Content testcases\test01_sample_<id>.out
Get-Content testcases\test01_sample.expected
```

To compare them automatically (no output means they match):

```powershell
Compare-Object (Get-Content testcases\1_23010276.out) (Get-Content testcases\test01_sample.expected)
```

## 3. Run all test cases

Run the jar on every input:

```powershell
Get-ChildItem testcases -Filter *.in | ForEach-Object { java -jar activity_23010276.jar $_.FullName }
```

Print every output next to its file name:

```powershell
Get-ChildItem testcases -Filter *_23010276.out | ForEach-Object { "$($_.Name): $(Get-Content $_.FullName)" }
```

Expected outputs:

| Input   | n      | Answer          | 
|---------|--------|-----------------|
| `1.in`  | 10     | 548             | 
| `2.in`  | 10     | 459             | 
| `3.in`  | 10     | 419             | 
| `4.in`  | 10     | 436             | 
| `5.in`  | 10     | 224             |
| `6.in`  | 200000 | 99870242639652  |
| `7.in`  | 200000 | 99358405937127  | 
| `8.in`  | 200000 | 93829515632169  | 
| `9.in`  | 200000 | 6993709809596   | 
| `10.in` | 200000 | 437213813356    | 
| `11.in` | 200000 | 100104358977051 | 
| `12.in` | 200000 | 100159500326039 | 
| `13.in` | 1      | 5               | 
| `14.in` | 4      | 8               |



## 4. Clean up generated files

```powershell
Remove-Item -Recurse -Force out
Remove-Item testcases\*.out
```
