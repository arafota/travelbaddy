$baseDir = "TravelBuddy/app/src/main/res"

# Assurez-vous que le répertoire drawable existe
if (-not (Test-Path "$baseDir/drawable")) {
    New-Item -Path "$baseDir/drawable" -ItemType Directory -Force
}

# Créer l'icône foreground
$foregroundXml = @"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108"
    android:tint="#3F51B5">
  <group android:scaleX="2.61"
      android:scaleY="2.61"
      android:translateX="22.68"
      android:translateY="22.68">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M13.5,5.5c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2zM9.8,8.9L7,23h2.1l1.8,-8 2.1,2v6h2v-7.5l-2.1,-2 0.6,-3C14.8,12 16.8,13 19,13v-2c-1.9,0 -3.5,-1 -4.3,-2.4l-1,-1.6c-0.4,-0.6 -1,-1 -1.7,-1 -0.3,0 -0.5,0.1 -0.8,0.1L6,8.3V13h2V9.6l1.8,-0.7"/>
  </group>
</vector>
"@

Set-Content -Path "$baseDir/drawable/ic_launcher_foreground.xml" -Value $foregroundXml

# Assurez-vous que le répertoire mipmap-anydpi-v26 existe
if (-not (Test-Path "$baseDir/mipmap-anydpi-v26")) {
    New-Item -Path "$baseDir/mipmap-anydpi-v26" -ItemType Directory -Force
}

# Créer l'icône ic_launcher.xml adaptative
$launcherXml = @"
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/ic_launcher_background"/>
    <foreground android:drawable="@drawable/ic_launcher_foreground"/>
</adaptive-icon>
"@

Set-Content -Path "$baseDir/mipmap-anydpi-v26/ic_launcher.xml" -Value $launcherXml
Set-Content -Path "$baseDir/mipmap-anydpi-v26/ic_launcher_round.xml" -Value $launcherXml

# Créer un fichier dans chaque répertoire mipmap
$directories = @(
    "mipmap-mdpi",
    "mipmap-hdpi",
    "mipmap-xhdpi",
    "mipmap-xxhdpi",
    "mipmap-xxxhdpi"
)

foreach ($dir in $directories) {
    if (-not (Test-Path "$baseDir/$dir")) {
        New-Item -Path "$baseDir/$dir" -ItemType Directory -Force
    }
    
    # Créer des fichiers vides pour ic_launcher.png et ic_launcher_round.png
    $emptyPng = [byte[]]::new(100)
    [System.IO.File]::WriteAllBytes("$baseDir/$dir/ic_launcher.png", $emptyPng)
    [System.IO.File]::WriteAllBytes("$baseDir/$dir/ic_launcher_round.png", $emptyPng)
}

Write-Host "Icônes créées avec succès!" 