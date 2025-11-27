# Simple Smart Camera Simulation - iFogSim

This project simulates a smart security camera system using the iFogSim framework. The simulation demonstrates fog/edge computing concepts by processing camera feeds either on an edge device (Home Router) or in the cloud, comparing performance metrics like latency and processing time.

## Overview

The simulation models:

- **Camera Sensor**: Generates camera feed data packets
- **Motion Detector Module**: Processes camera feeds to detect motion
- **Alarm Actuator**: Receives detection signals and triggers alarms
- **Fog Devices**: Edge router and cloud infrastructure

## Prerequisites

1. **Java Development Kit (JDK)**

   - JDK 1.7 or later required
   - Download from [Oracle](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://openjdk.org/)

2. **iFogSim Framework**

   - Clone the iFogSim repository:
     ```bash
     git clone https://github.com/Cloudslab/iFogSim.git
     ```
   - The iFogSim library and dependencies are required to run this simulation

3. **Integrated Development Environment (IDE)**
   - **Eclipse** or **IntelliJ IDEA** recommended
   - Any Java IDE that supports external JAR dependencies

## Project Setup

### Option 1: Using Eclipse

1. **Clone/Download iFogSim**:

   ```bash
   git clone https://github.com/Cloudslab/iFogSim.git
   ```

2. **Create a New Java Project**:

   - Open Eclipse
   - File → New → Java Project
   - Name it `fog-edge-computing-project`

3. **Add iFogSim Source Code**:

   - Copy the `src` folder contents from the cloned iFogSim repository into your project's `src` folder
   - Ensure the package structure matches (e.g., `org.fog.*`, `org.cloudbus.cloudsim.*`)

4. **Add Required JAR Files**:

   - Right-click your project → Properties → Java Build Path → Libraries
   - Click "Add External JARs"
   - Navigate to the `jars` folder in the cloned iFogSim repository
   - Add all JAR files from that folder

5. **Add Your Simulation File**:
   - Place `SimpleSmartCamera.java` in the `src/org/fog/test/perfeval/` directory

### Option 2: Using IntelliJ IDEA

1. **Clone iFogSim**:

   ```bash
   git clone https://github.com/Cloudslab/iFogSim.git
   ```

2. **Open Project**:

   - Open IntelliJ IDEA
   - File → Open → Select the cloned iFogSim directory

3. **Add External Libraries**:

   - File → Project Structure → Libraries
   - Click "+" → Java
   - Select the `jars` folder from the iFogSim directory
   - Apply changes

4. **Add Your Simulation File**:
   - Place `SimpleSmartCamera.java` in `src/org/fog/test/perfeval/`

## Running the Simulation

### Method 1: Run from IDE

1. **Open the Main Class**:

   - Navigate to `SimpleSmartCamera.java` in your IDE

2. **Run the Simulation**:

   - Right-click on the file → Run As → Java Application
   - Or use the Run button (▶️) in your IDE

3. **View Output**:
   - The console will display simulation progress and results
   - Look for metrics like "LOOP DELAY" and "CPU DELAY"

### Method 2: Run from Command Line

1. **Compile the Project**:

   ```bash
   javac -cp "path/to/iFogSim/jars/*" org/fog/test/perfeval/SimpleSmartCamera.java
   ```

2. **Run the Simulation**:
   ```bash
   java -cp ".:path/to/iFogSim/jars/*" org.fog.test.perfeval.SimpleSmartCamera
   ```
   (On Windows, use `;` instead of `:` for classpath separator)

## Configuration Options

You can modify the simulation behavior by changing these constants in `SimpleSmartCamera.java`:

### Processing Location

```java
static String WHERE_TO_RUN = "cloud";  // Options: "Home_Router" (Edge) OR "cloud" (Cloud)
```

- **"Home_Router"**: Processes on edge device (lower latency, slower CPU)
- **"cloud"**: Processes in cloud (higher latency, faster CPU)

### Task Difficulty

```java
static long TASK_DIFFICULTY = 2000;  // Options: 2000 (Easy/Light) OR 500000 (Hard/Heavy)
```

- **2000**: Light processing task (faster execution)
- **500000**: Heavy processing task (slower execution, better for comparing edge vs cloud)

### Network Delays

```java
static double CLOUD_DELAY = 100.0;  // Milliseconds to cloud
static double EDGE_DELAY  = 2.0;    // Milliseconds to edge
```

### CPU Power

```java
static int CLOUD_MIPS = 44800;  // Cloud processing power
static int EDGE_MIPS  = 2800;   // Edge processing power
```

## Understanding the Results

After running the simulation, you'll see output metrics:

- **LOOP DELAY (Total Time)**: Complete time from sensor data generation to actuator response
- **CPU DELAY (Processing Time)**: Time spent processing the motion detection task

### Experiment Ideas

1. **Compare Edge vs Cloud**:

   - Run with `WHERE_TO_RUN = "Home_Router"` and note the delays
   - Run with `WHERE_TO_RUN = "cloud"` and compare
   - Edge typically has lower network latency but slower processing
   - Cloud has higher network latency but faster processing

2. **Test Task Difficulty**:

   - Run with `TASK_DIFFICULTY = 2000` (light task)
   - Run with `TASK_DIFFICULTY = 500000` (heavy task)
   - Observe how processing time changes

3. **Optimize for Your Use Case**:
   - For real-time applications: Use edge computing (lower latency)
   - For compute-intensive tasks: Use cloud computing (more power)

## Project Structure

```
fog-edge-computing-project/
├── SimpleSmartCamera.java    # Main simulation file
└── README.md                  # This file
```