# Command Reference Card - Parallel Execution Framework

## Quick Commands

### Basic Execution
```powershell
# Run all tests in parallel (3 threads)
mvn clean test

# Run tests without cleaning
mvn test

# Skip tests during build
mvn -DskipTests test-compile
```

### Custom Configuration
```powershell
# Run with 5 threads instead of 3
mvn clean test -DthreadCount=5

# Run with 8GB heap memory
mvn clean test -DargLine="-Xmx8192m"

# Run with both custom thread count and memory
mvn clean test -DthreadCount=5 -DargLine="-Xmx4096m"
```

### Single Test Execution (Debugging)
```powershell
# Run one test class (sequential)
mvn clean test -Dtest=SD_UI_001_EndToEndPurchaseTest

# Run one test method only
mvn clean test -Dtest=SD_UI_001_EndToEndPurchaseTest#endToEndPurchaseTest

# Run tests matching pattern
mvn clean test -Dtest=*Validation*
```

### Verbose Output
```powershell
# Show all logs
mvn clean test -X

# Show compilation details
mvn clean test-compile -X

# Show only errors
mvn clean test 2>&1 | Select-String "ERROR"
```

---

## File Verification Commands

### Verify Project Structure
```powershell
# Check all required files exist
Test-Path "src/test/java/Base/DriverFactory.java"
Test-Path "testng.xml"
Test-Path "src/test/java/Base/BaseTest.java"
Test-Path "src/test/java/Utlites/ScreenshotUtil.java"

# List all test files
Get-ChildItem "src/test/java/Test/java/*Test.java"
```

### Check Compilation
```powershell
# Compile tests only
mvn -DskipTests test-compile

# Clean and compile
mvn clean -DskipTests test-compile

# Show compilation details
mvn test-compile -X | Select-String "Compiling|ERROR"
```

### Verify Package Names
```powershell
# Check all test packages are Test.java
Select-String "^package" src/test/java/Test/java/*.java

# Check utility packages
Select-String "^package" src/test/java/Utlites/*.java

# Verify consistency
Get-Content src/test/java/Test/java/*.java | Select-String "^package"
```

---

## Build & Compilation Commands

### Clean Build
```powershell
# Full clean and rebuild
mvn clean

# Clean and compile only
mvn clean compile

# Clean and test compile
mvn clean test-compile

# Clean, compile, and run tests
mvn clean test
```

### Maven Lifecycle
```powershell
# Show all lifecycle phases
mvn help:active-profiles

# Validate POM and project configuration
mvn validate

# Compile main sources
mvn compile

# Run tests
mvn test

# Package the project
mvn package

# Install to local repository
mvn install
```

---

## Test Execution & Reporting

### Generate Reports
```powershell
# Run tests and generate reports
mvn clean test

# Generate Surefire report
mvn surefire-report:report

# Open test report (Windows)
Invoke-Item "target/surefire-reports/index.html"

# Open test report (PowerShell)
Start-Process "target/surefire-reports/index.html"
```

### View Reports
```powershell
# List all test reports
Get-ChildItem "target/surefire-reports/" -Filter "TEST-*.txt" | Select-Object Name

# View summary report
Get-Content "target/surefire-reports/index.html"

# Check XML test results
Get-ChildItem "target/surefire-reports/*.xml"
```

### Screenshots Verification
```powershell
# List all screenshots
Get-ChildItem "src/test/resources/screenshots/" -Filter "*.png"

# Count screenshots per thread
Get-ChildItem "src/test/resources/screenshots/" -Filter "*Thread*.png" | 
  Group-Object { $_.Name -match 'Thread-(\d+)'; $Matches[1] }

# Find screenshots from specific thread
Get-ChildItem "src/test/resources/screenshots/" -Filter "*Thread-23*"

# List screenshots by timestamp
Get-ChildItem "src/test/resources/screenshots/" | 
  Sort-Object LastWriteTime | Format-Table Name, LastWriteTime
```

---

## Performance Monitoring

### Measure Execution Time
```powershell
# Time the full test run
Measure-Command { mvn clean test }

# Show elapsed time
mvn clean test | Select-String "Total time"

# Run and capture full output with timing
$start = Get-Date; mvn clean test; $end = Get-Date; 
Write-Host "Total: $($end - $start)"
```

### Monitor During Execution
```powershell
# Real-time output (don't truncate)
mvn clean test -B

# Show thread information
mvn clean test | Select-String "Running.*Thread"

# Watch Surefire reports being generated
Get-ChildItem "target/surefire-reports/" -Filter "*.txt" | 
  ForEach-Object { Write-Host $_.Name }
```

### Compare Performance
```powershell
# Sequential (1 thread): Change testng.xml thread-count="1"
Measure-Command { mvn clean test }

# Parallel (3 threads): Change testng.xml thread-count="3"
Measure-Command { mvn clean test }

# Calculate speedup
# Sequential time / Parallel time
```

---

## Debugging Commands

### Thread Isolation Verification
```powershell
# Check if ThreadLocal is being used (search for Thread IDs)
Get-Content "target/surefire-reports/TEST-*.txt" | Select-String "Thread"

# Verify screenshots have thread IDs
Get-ChildItem "src/test/resources/screenshots/" | 
  ForEach-Object { 
    if ($_.Name -match "Thread-(\d+)") { 
      Write-Host "✓ Thread-$($Matches[1]): $($_.Name)" 
    } else { 
      Write-Host "✗ No thread ID: $($_.Name)" 
    } 
  }
```

### Check Parallel Execution
```powershell
# Look for multiple test classes running simultaneously in logs
mvn clean test | Select-String "Running Test\."

# Count how many tests ran
mvn clean test | Select-String "^Running" | Measure-Object

# Expected: 3 test classes should be listed
```

### Memory Usage Monitoring
```powershell
# Run with memory info
mvn clean test -DargLine="-Xmx3072m -verbose:gc"

# Check for OutOfMemoryError
mvn clean test 2>&1 | Select-String -Pattern "OutOfMemory|Exception"

# Increase memory if error occurs
mvn clean test -DargLine="-Xmx4096m"
```

### Driver Initialization Verification
```powershell
# Check for WebDriver initialization logs
mvn clean test | Select-String -Pattern "WebDriver|EdgeDriver|Session"

# Verify DriverFactory is being called
mvn clean test | Select-String "DriverFactory"

# Check for driver session errors
mvn clean test 2>&1 | Select-String -Pattern "SessionNotCreated|WebDriver.*failed"
```

---

## Dependency & Version Commands

### Check Dependencies
```powershell
# Show dependency tree
mvn dependency:tree

# Show outdated dependencies
mvn versions:display-dependency-updates

# Show plugin updates
mvn versions:display-plugin-updates

# List resolved dependencies
mvn dependency:list
```

### Java Version
```powershell
# Check Java version
java -version

# Check Maven Java version
mvn -v

# Verify project is using Java 17
mvn help:system | Select-String "java.version"
```

### Verify Dependencies
```powershell
# Verify Selenium is available
mvn dependency:tree | Select-String "selenium"

# Verify TestNG is available
mvn dependency:tree | Select-String "testng"

# Verify WebDriverManager is available
mvn dependency:tree | Select-String "webdrivermanager"
```

---

## Cleanup Commands

### Remove Build Artifacts
```powershell
# Clean target directory
mvn clean

# Remove compiled classes
Remove-Item "target/test-classes" -Recurse -Force

# Remove reports
Remove-Item "target/surefire-reports" -Recurse -Force
```

### Clear Screenshots
```powershell
# Remove old screenshots
Remove-Item "src/test/resources/screenshots/*" -Force

# Backup before cleaning
Copy-Item "src/test/resources/screenshots" "src/test/resources/screenshots_backup" -Recurse

# Clean and recreate directory
Remove-Item "src/test/resources/screenshots" -Recurse -Force
New-Item -ItemType Directory -Path "src/test/resources/screenshots"
```

### Remove Cache
```powershell
# Clear Maven cache (slow, rebuilds everything)
Remove-Item "$env:USERPROFILE\.m2\repository" -Recurse -Force

# Safer: Just clear local artifacts
mvn install:install-file -Dfile=./target/*.jar -DgroupId=local -DartifactId=test -Dversion=1.0 -Dpackaging=jar
```

---

## IDE Integration Commands

### Eclipse/IntelliJ
```powershell
# Generate IDE files
mvn eclipse:eclipse       # For Eclipse
mvn idea:idea            # For IntelliJ

# Clean IDE configuration
mvn eclipse:clean
```

### Refresh Dependencies
```powershell
# Update dependencies in IDE
mvn eclipse:eclipse -D ecl.useProjectReferences=false

# Reimport project
mvn dependency:resolve -DinclueClassifiers=sources,javadoc
```

---

## Continuous Integration Commands

### GitHub Actions
```yaml
# .github/workflows/test.yml
name: Parallel Tests
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - uses: actions/setup-java@v2
        with:
          java-version: '17'
      - run: mvn clean test
      - uses: actions/upload-artifact@v2
        with:
          name: test-reports
          path: target/surefire-reports/
```

### Jenkins Pipeline
```groovy
pipeline {
    agent any
    stages {
        stage('Build') {
            steps {
                sh 'mvn clean test-compile'
            }
        }
        stage('Test') {
            steps {
                sh 'mvn test'
            }
        }
        stage('Report') {
            steps {
                junit 'target/surefire-reports/TEST-*.xml'
            }
        }
    }
}
```

---

## Troubleshooting Command Examples

### If tests don't run in parallel:
```powershell
# Verify testng.xml is recognized
mvn test -X | Select-String "testng.xml"

# Check Surefire configuration
mvn help:describe -Dplugin=org.apache.maven.plugins:maven-surefire-plugin

# Validate XML
# Use online XML validator or IDE to validate testng.xml
```

### If OutOfMemoryError occurs:
```powershell
# Increase heap memory
mvn test -DargLine="-Xmx4096m -Xms1024m"

# Check current memory
java -version

# Monitor during test
mvn test -DargLine="-Xmx4096m -verbose:gc"
```

### If WebDriver fails:
```powershell
# Check driver path
Test-Path "src/test/resources/edgedriver/msedgedriver.exe"

# Check Java can access it
java -Dwebdriver.edge.driver=src/test/resources/edgedriver/msedgedriver.exe

# Allow network for auto-download
# Or place compatible EdgeDriver in src/test/resources/edgedriver/
```

### If package conflicts occur:
```powershell
# Verify package declarations
Select-String "^package" src/test/java/*/*.java

# Verify testng.xml package references match
Select-String "class name=" testng.xml

# Should match exactly (case-sensitive)
```

---

## Quick Reference Table

| Task | Command |
|------|---------|
| **Run Tests** | `mvn clean test` |
| **Debug Single Test** | `mvn test -Dtest=SD_UI_001_*` |
| **Custom Threads** | `mvn test -DthreadCount=5` |
| **More Memory** | `mvn test -DargLine="-Xmx4096m"` |
| **Compile Only** | `mvn test-compile` |
| **View Reports** | `Start-Process target/surefire-reports/index.html` |
| **List Screenshots** | `Get-ChildItem src/test/resources/screenshots/*.png` |
| **Check Threads** | `Get-ChildItem src/test/resources/screenshots/*Thread*.png` |
| **Clean All** | `mvn clean` |
| **Check Dependencies** | `mvn dependency:tree` |
| **Measure Time** | `Measure-Command { mvn clean test }` |

---

## Cheat Sheet Summary

```powershell
# Standard workflow
mvn clean test                              # Run all tests in parallel
mvn clean test -Dtest=TestClass             # Run single test
mvn clean test -DthreadCount=5              # Run with 5 threads

# Check results
Get-ChildItem "target/surefire-reports/"    # Test reports
Get-ChildItem "src/test/resources/screenshots/" # Screenshots
Get-ChildItem src/test/resources/screenshots/*Thread*.png  # By thread

# Troubleshoot
mvn test-compile                            # Verify compilation
mvn dependency:tree                         # Check dependencies
Measure-Command { mvn clean test }          # Performance timing
```

---

**Everything you need to run and manage parallel execution tests! 🚀**

