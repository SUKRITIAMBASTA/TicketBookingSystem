# Compilation
$files = Get-ChildItem -Path src -Filter *.java -Recurse | Select-Object -ExpandProperty FullName
$classpath = "bin;C:/Users/Dell/.m2/repository/com/mysql/mysql-connector-j/9.4.0/mysql-connector-j-9.4.0.jar"
javac -encoding UTF-8 -d bin -cp $classpath $files

if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Compilation failed." -ForegroundColor Red
    exit
}

Write-Host "✅ Compilation successful." -ForegroundColor Green

# Running Console App
Write-Host "`n--- Running Console App ---" -ForegroundColor Cyan
java -cp $classpath app.Main

# Running UI App
Write-Host "`n--- Running UI App ---" -ForegroundColor Cyan
java -cp $classpath ui.MainMenuUI
