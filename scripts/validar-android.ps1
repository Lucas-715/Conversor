param([string]$Gradle = "$PSScriptRoot\..\gradlew.bat")
$ErrorActionPreference = 'Stop'
Set-Location (Resolve-Path "$PSScriptRoot\..")
if (!$env:ANDROID_HOME) { $env:ANDROID_HOME = "$PWD\.tools\android" }
if (!(Test-Path "$env:ANDROID_HOME\platforms\android-36\android.jar")) { throw 'Instale Android SDK 36.' }
$tool = "$PWD\build\install\portify\bin\portify.bat"
if (!(Test-Path $tool)) { throw 'Execute gradlew.bat test installDist primeiro.' }
$work = "$PWD\saida\validacao-$([DateTime]::Now.ToString('yyyyMMdd-HHmmss'))"
New-Item -ItemType Directory -Path $work | Out-Null
Write-Output "Saida: $work"
$utf8 = [Text.UTF8Encoding]::new($false)
function Invoke-AndroidValidation([string]$project, [string]$testPath, [string]$testCode) {
    $folder = "$project\app\src\$testPath\kotlin"
    New-Item -ItemType Directory -Force $folder | Out-Null
    [IO.File]::WriteAllText("$folder\RegraTest.kt", $testCode, $utf8)
    & $Gradle -p $project :app:assembleDebug :app:testDebugUnitTest --console=plain --max-workers=2 '-Dorg.gradle.jvmargs=-Xmx1536m -Dfile.encoding=UTF-8' '-Pkotlin.compiler.execution.strategy=in-process'
    if ($LASTEXITCODE) { throw "Erro no Gradle: $project" }
    $report = Get-ChildItem "$project\app\build\test-results\testDebugUnitTest\TEST-*.xml"
    if (!$report -or ([xml](Get-Content -Raw $report[0].FullName)).testsuite.tests -lt 1) { throw 'Teste ausente.' }
    $apk = "$project\app\build\outputs\apk\debug\app-debug.apk"
    & "$env:ANDROID_HOME\build-tools\35.0.0\apksigner.bat" verify $apk
    if ($LASTEXITCODE) { throw "APK invalido: $apk" }
    Write-Output "OK $apk"
}

foreach ($case in 'placar1','placar2','calculadora') {
    $calculator = $case -eq 'calculadora'
    $src = if ($calculator) { 'amostras/calculadora' } else { 'exemplos/placar' }
    $inputDir = "$work\$case-original"
    $outputDir = "$work\$case-convertido"
    New-Item -ItemType Directory "$inputDir\app" | Out-Null
    Copy-Item "$src\settings.gradle.kts","$src\gradle.properties" $inputDir
    Copy-Item "$src\app\build.gradle.kts" "$inputDir\app"
    Copy-Item "$src\app\src" "$inputDir\app" -Recurse
    $test = [IO.File]::ReadAllText("$PWD\exemplos\testes\RegraTest.kt")
    if ($case -eq 'placar2') {
        $rule = "$inputDir\app\src\main\java\dev\placar\Regra.kt"
        [IO.File]::WriteAllText($rule, [IO.File]::ReadAllText($rule).Replace('pontos + 1','pontos + 2'), $utf8)
        $test = $test.Replace('assertEquals(2,','assertEquals(4,').Replace('assertEquals(1,','assertEquals(2,')
    }
    if ($calculator) {
        $test = [IO.File]::ReadAllText("$PWD\src\test\kotlin\CalculadoraTest.kt").Replace('kotlin.test.Test','org.junit.Test').Replace('kotlin.test.assertEquals','org.junit.Assert.assertEquals')
    }
    & $tool converter $inputDir $outputDir
    if ($LASTEXITCODE) { throw "Erro na conversao: $case" }
    Invoke-AndroidValidation $inputDir test $test
    Invoke-AndroidValidation $outputDir androidUnitTest $test
}
