$ErrorActionPreference = "Stop"
Push-Location "$PSScriptRoot/.."
try {
    $sdk = $env:ANDROID_HOME
    if (!$sdk) { $sdk = "$env:LOCALAPPDATA/Android/Sdk" }
    $cp = "app/build/intermediates/javac/debug/compileDebugJavaWithJavac/classes;$sdk/platforms/android-35/android.jar"
    & "$env:JAVA_HOME/bin/javac.exe" -encoding UTF-8 -cp $cp -d build/checks checks/CivicDriveTest.java checks/CivicSppTest.java checks/CivicTripTest.java checks/CivicVinTest.java checks/CivicFuelTest.java
    if ($LASTEXITCODE) { throw "Compila primero con :app:assembleDebug" }
    foreach ($test in 'CivicSppTest','CivicDriveTest','CivicTripTest','CivicVinTest','CivicFuelTest') {
        & "$env:JAVA_HOME/bin/java.exe" -ea -cp "$cp;build/checks" "com.stradaos.launcher.$test"
        if ($LASTEXITCODE) { throw $test }
    }
} finally { Pop-Location }
