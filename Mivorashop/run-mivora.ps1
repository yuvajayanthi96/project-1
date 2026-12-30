param(
    [ValidateSet("mysql", "h2")]
    [string]$Mode = "mysql",
    [string]$MainClass = "com.mivorashop.main.MivorashopApplication",
    [switch]$CompileOnly
)

$ErrorActionPreference = "Stop"
$ProjectDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$SrcDir = Join-Path $ProjectDir "src\main\java"
$ResDir = Join-Path $ProjectDir "src\main\resources"
$OutDir = Join-Path $ProjectDir "target\classes"
$M2Repo = Join-Path $HOME ".m2\repository"

$JarList = @(
    "org\hibernate\orm\hibernate-core\6.6.15.Final\hibernate-core-6.6.15.Final.jar",
    "jakarta\persistence\jakarta.persistence-api\3.1.0\jakarta.persistence-api-3.1.0.jar",
    "jakarta\transaction\jakarta.transaction-api\2.0.1\jakarta.transaction-api-2.0.1.jar",
    "org\jboss\logging\jboss-logging\3.5.0.Final\jboss-logging-3.5.0.Final.jar",
    "org\hibernate\common\hibernate-commons-annotations\7.0.3.Final\hibernate-commons-annotations-7.0.3.Final.jar",
    "io\smallrye\jandex\3.2.0\jandex-3.2.0.jar",
    "com\fasterxml\classmate\1.5.1\classmate-1.5.1.jar",
    "net\bytebuddy\byte-buddy\1.15.11\byte-buddy-1.15.11.jar",
    "jakarta\xml\bind\jakarta.xml.bind-api\4.0.0\jakarta.xml.bind-api-4.0.0.jar",
    "org\glassfish\jaxb\jaxb-runtime\4.0.2\jaxb-runtime-4.0.2.jar",
    "org\glassfish\jaxb\jaxb-core\4.0.2\jaxb-core-4.0.2.jar",
    "org\glassfish\jaxb\txw2\4.0.2\txw2-4.0.2.jar",
    "com\sun\istack\istack-commons-runtime\4.1.1\istack-commons-runtime-4.1.1.jar",
    "jakarta\activation\jakarta.activation-api\2.1.0\jakarta.activation-api-2.1.0.jar",
    "org\eclipse\angus\angus-activation\2.0.0\angus-activation-2.0.0.jar",
    "jakarta\inject\jakarta.inject-api\2.0.1\jakarta.inject-api-2.0.1.jar",
    "org\antlr\antlr4-runtime\4.13.0\antlr4-runtime-4.13.0.jar",
    "com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar",
    "com\google\protobuf\protobuf-java\3.25.1\protobuf-java-3.25.1.jar",
    "com\h2database\h2\2.3.232\h2-2.3.232.jar",
    "org\slf4j\slf4j-simple\2.0.12\slf4j-simple-2.0.12.jar"
)

$FullJars = foreach ($rel in $JarList) {
    $p = Join-Path $M2Repo $rel
    if (-not (Test-Path $p)) {
        throw "Missing required JAR in local Maven repository: $p"
    }
    $p
}
$Classpath = $FullJars -join ";"

if (Test-Path $OutDir) {
    Remove-Item -Recurse -Force $OutDir
}
New-Item -ItemType Directory -Force -Path $OutDir | Out-Null

$JavaFiles = Get-ChildItem -Path $SrcDir -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
Write-Host "Compiling $($JavaFiles.Count) Java source files..." -ForegroundColor Cyan
& javac --release 17 -Xlint:all -encoding UTF-8 -cp $Classpath -d $OutDir $JavaFiles
if ($LASTEXITCODE -ne 0) {
    throw "Compilation failed with exit code $LASTEXITCODE"
}

Copy-Item -Path (Join-Path $ResDir "*") -Destination $OutDir -Recurse -Force
Write-Host "Build succeeded -> $OutDir" -ForegroundColor Green

if ($CompileOnly) {
    return
}

$RunCp = "$OutDir;$Classpath"
Write-Host "Running $MainClass (mode=$Mode)..." -ForegroundColor Cyan
& java "-Dmivora.db.mode=$Mode" -cp $RunCp $MainClass
