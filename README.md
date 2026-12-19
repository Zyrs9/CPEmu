# CPEmu

CPEmu is an interactive 8-bit CPU and RAM visual emulator built with Java and JavaFX. It visualizes the Fetch–Decode–Execute cycle across general-purpose registers, the Control Unit, the ALU, status flags, data/address buses, and 16-byte RAM.

## Features
- **Visual CPU & RAM Architecture**: Displays registers `A`–`D`, Instruction Register (`REG_INSTRUCTION`), Address Register (`REG_ADDRESS`), ALU, `O`/`Z`/`N` flags, and 16 addressable RAM cells (`0`–`15`).
- **Animated Bus Activity**: Highlights active read/write, address, ALU, and register data paths during each cycle.
- **Step & Loop Execution**: Run one micro-step at a time or continuously in a loop with an adjustable clock-speed slider (`0.5x`–`5x`).
- **Multi-Base Inspection**: Toggle registers and RAM views between binary (`BIN`), decimal (`DEC`), and decoded instructions (`OPCbin`, `OPCdec`).
- **Built-in Demos & File Loader**: Includes 5 sample programs (add, subtract, infinite loop, divide, multiply) and supports loading plain-text 8-bit binary files (one 8-bit instruction/value per line).
- **Mini Assembly Editor**: Write, format, and syntax-check assembly programs using `b` (binary), `d` (decimal), or `h` (hexadecimal) suffixes.

## Project Structure
```text
├── run.bat                      # Windows auto-detect & launch script
├── run.sh                       # Linux/macOS auto-detect & launch script
└── src/
    ├── CPEmuApp.java            # JavaFX application entry point
├── FXMLDocument.fxml            # Main CPU/RAM visualizer layout
├── FXMLDocumentController.java  # Main UI & simulation controller
├── About.fxml / AboutController.java
├── settings.fxml / SettingsController.java
├── TextEditor.fxml / TextEditorController.java
├── CPU/                         # CPU, ALU, ControlUnit, RAM, Registers, Bus Animator
└── images/                      # UI icons and CPU diagram background
```

## Prerequisites
Use **either**:
- **JDK 8** with JavaFX bundled (e.g., OpenLogic JDK 8 or Oracle JDK 8), **or**
- **JDK 11+** (tested on JDK 22) together with the matching **JavaFX SDK** (`javafx.controls`, `javafx.fxml`).

## How to Build & Run

### Quick Start (Auto-Detect Launcher)
The included launcher scripts automatically detect the installed JDK (JDK 8 with bundled JavaFX or JDK 11+ with JavaFX SDK), compile `src/`, copy resources, and start `CPEmuApp`:

- **Windows:** Double-click `run.bat` or run:
  ```powershell
  .\run.bat
  ```
- **Linux / macOS:**
  ```bash
  chmod +x run.sh
  ./run.sh
  ```

### Option 1: Manual Build with JDK 8 (JavaFX bundled)

**Windows (PowerShell):**
```powershell
New-Item -ItemType Directory -Force -Path out\images | Out-Null
$files = Get-ChildItem -Recurse -Path src -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $files
Copy-Item src\*.fxml, src\*.css -Destination out
Copy-Item src\images\*.png -Destination out\images
java -cp out CPEmuApp
```

**Linux / macOS (Bash):**
```bash
mkdir -p out/images
javac -encoding UTF-8 -d out $(find src -name "*.java")
cp src/*.fxml src/*.css out/
cp src/images/*.png out/images/
java -cp out CPEmuApp
```

### Option 2: JDK 11+ with JavaFX SDK

Set `JAVAFX_LIB` to the `lib` directory of your JavaFX SDK (for example `C:\Program Files\Java\javafx-sdk-22.0.2\lib` on Windows or `/path/to/javafx-sdk/lib` on Linux/macOS).

**Windows (PowerShell):**
```powershell
$JAVAFX_LIB = "C:\Program Files\Java\javafx-sdk-22.0.2\lib"
New-Item -ItemType Directory -Force -Path out\images | Out-Null
$files = Get-ChildItem -Recurse -Path src -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 --module-path $JAVAFX_LIB --add-modules javafx.controls,javafx.fxml -d out $files
Copy-Item src\*.fxml, src\*.css -Destination out
Copy-Item src\images\*.png -Destination out\images
java --module-path $JAVAFX_LIB --add-modules javafx.controls,javafx.fxml -cp out CPEmuApp
```

**Linux / macOS (Bash):**
```bash
JAVAFX_LIB="/path/to/javafx-sdk/lib"
mkdir -p out/images
javac -encoding UTF-8 --module-path "$JAVAFX_LIB" --add-modules javafx.controls,javafx.fxml -d out $(find src -name "*.java")
cp src/*.fxml src/*.css out/
cp src/images/*.png out/images/
java --module-path "$JAVAFX_LIB" --add-modules javafx.controls,javafx.fxml -cp out CPEmuApp
```

## Usage
1. Launch the app and click the **Load File** icon (top-left toolbar button).
2. Choose **Demos** to pick one of the 5 built-in programs, or **Browse file** to load a text file containing up to 16 lines of 8-bit binary (`0`/`1`) words, then click **Load file**.
3. Use **Step** (`next`) to advance stage-by-stage (`FETCH` → `DECODE` → `EXECUTE`), or **Run/Pause** to execute continuously.
4. Adjust the clock speed with the top slider and click `(BIN)` buttons next to registers or RAM rows to switch display formats.

> [!NOTE]
> **Execution Model:** CPEmu uses a sequential 3-stage **Fetch → Decode → Execute** cycle (non-pipelined), not a 5-stage `IF → ID → EX → MEM → WB` RISC pipeline. Memory accesses (`LOAD_*`, `STORE_*`) and register write-backs (`ADD`, `SUB`) happen within the **Execute** stage before moving to the next `FETCH`.

## Instruction Set

| Instruction | Binary | Description & Behavior |
| --- | --- | --- |
| `LOAD_D` | `0000` | **Load into Register D (`LOAD_D XXXX`)**<br>Loads into Register D the value stored in RAM at the given address `XXXX`. |
| `LOAD_B` | `0001` | **Load into Register B (`LOAD_B XXXX`)**<br>Loads into Register B the value stored in RAM at the given address `XXXX`. |
| `LOAD_A` | `0010` | **Load into Register A (`LOAD_A XXXX`)**<br>Loads into Register A the value stored in RAM at the given address `XXXX`. |
| `LOAD_C` | `0011` | **Load into Register C (`LOAD_C XXXX`)**<br>Loads into Register C the value stored in RAM at the given address `XXXX`. |
| `STORE_A` | `0100` | **Store Register A Content (`STORE_A XXXX`)**<br>Writes the current value of Register A to RAM at the given address `XXXX`. |
| `STORE_B` | `0101` | **Store Register B Content (`STORE_B XXXX`)**<br>Writes the current value of Register B to RAM at the given address `XXXX`. |
| `STORE_C` | `0110` | **Store Register C Content (`STORE_C XXXX`)**<br>Writes the current value of Register C to RAM at the given address `XXXX`. |
| `STORE_D` | `0111` | **Store Register D Content (`STORE_D XXXX`)**<br>Writes the current value of Register D to RAM at the given address `XXXX`. |
| `ADD` | `1000` | **Add Operation (`ADD XX, YY`)**<br>Adds the contents of Register `XX` and Register `YY` (where `XX` and `YY` can be `Reg_A`, `Reg_B`, `Reg_C`, or `Reg_D`) and stores the result in Register `XX`. |
| `SUB` | `1001` | **Subtract Operation (`SUB XX, YY`)**<br>Subtracts the contents of Register `YY` from Register `XX` (where `XX` and `YY` can be `Reg_A`, `Reg_B`, `Reg_C`, or `Reg_D`) and stores the result in Register `XX`. |
| `JUMP` | `1010` | **Unconditional Jump (`JUMP XXXX`)**<br>Overwrites the current value of the Address Register with `XXXX` to jump to the instruction at that address. |
| `JUMP_NEG` | `1011` | **Conditional Jump Negative (`JUMP_NEG XXXX`)**<br>Overwrites the Address Register with `XXXX` if and only if `N_flag` is set; otherwise increments the Address Register by 1. |
| `JUMP_ZRO` | `1100` | **Conditional Jump Zero (`JUMP_ZRO XXXX`)**<br>Overwrites the Address Register with `XXXX` if and only if `Z_flag` is set; otherwise increments the Address Register by 1. |
| `JUMP_ABV` | `1101` | **Conditional Jump Above (`JUMP_ABV XXXX`)**<br>Overwrites the Address Register with `XXXX` if and only if neither `Z_flag` nor `N_flag` is set; if either flag is set, increments the Address Register by 1. |
| `JUMP_OFW` | `1110` | **Conditional Jump Overflow (`JUMP_OFW XXXX`)**<br>Overwrites the Address Register with `XXXX` if and only if `O_flag` is set; otherwise increments the Address Register by 1. |
| `HALT` | `1111` | **Halt (`HALT`)**<br>Signals the CPU to stop execution. |

### Notes
- `XXXX` represents a 4-bit binary number, so `LOAD`, `STORE`, and `JUMP` instructions can only address values between `0` and `15` decimal.
- `XX` and `YY` represent 2-bit binary numbers taking values from `0` to `3`, addressing the 4 registers available in the emulator.
- Flags are only modified by `ADD` and `SUB` instructions. Once modified, their states persist until another `ADD` or `SUB` instruction is executed.
- In the emulator's mini code editor, values, registers, and addresses can be written in base 2, 10, or 16 by appending the base suffix (`b`, `d`, or `h`), e.g. `STORE_A 1010b` | `ADD 01b, 3d` | `LOAD_C Eh`.
