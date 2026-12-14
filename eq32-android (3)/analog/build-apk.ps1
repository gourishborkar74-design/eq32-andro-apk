$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
if(-not $env:ANDROID_HOME){$env:ANDROID_HOME="$env:LOCALAPPDATA\Android\Sdk"}
if(-not $env:JAVA_HOME){$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"}
npm install
if(-not (Test-Path android)){npx cap add android}
$m='android\app\src\main\AndroidManifest.xml'
$x=Get-Content $m -Raw
if($x -notmatch 'RECORD_AUDIO'){$x=$x -replace '</manifest>',"    <uses-permission android:name=`"android.permission.RECORD_AUDIO`" />`n    <uses-permission android:name=`"android.permission.MODIFY_AUDIO_SETTINGS`" />`n</manifest>"}
if($x -notmatch 'screenOrientation'){$x=$x -replace '<activity(\s)','<activity android:screenOrientation="sensorLandscape"$1'}
Set-Content $m $x
npx cap sync android
Push-Location android
.\gradlew.bat assembleDebug
Pop-Location
Copy-Item android\app\build\outputs\apk\debug\app-debug.apk "$PSScriptRoot\..\eq32-$((Split-Path $PSScriptRoot -Leaf)).apk" -Force
Write-Host "Done. APK is next to this folder."
