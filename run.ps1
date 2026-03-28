$sourceFiles = Get-ChildItem -Path "$PSScriptRoot\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName }
if (-not $sourceFiles) {
    throw "No Java source files found."
}

javac -d "$PSScriptRoot\out" $sourceFiles
if ($LASTEXITCODE -ne 0) {
    throw "Compilation failed."
}

java -cp "$PSScriptRoot\out" com.cropadvisory.CropAdvisoryApplication
