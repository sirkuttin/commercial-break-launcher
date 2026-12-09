<# .SYNOPSIS Builds and checks a signed launcher release; publishing is optional. #>
param([string]$Version,[switch]$Prerelease,[switch]$Publish,[switch]$NoBump,[string]$Notes)
$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest
$repo = Split-Path -Parent $PSScriptRoot
. (Join-Path $PSScriptRoot 'apk-check.ps1')
$gradleFile = Join-Path $repo 'app\build.gradle.kts'
$gradlew = Join-Path $repo 'gradlew.bat'
function Fail([string]$message) { throw "release: $message" }
function Run([string]$exe,[string[]]$args) { & $exe @args; if ($LASTEXITCODE -ne 0) { Fail "$exe failed (exit $LASTEXITCODE)" } }
function ReadProp([string]$name) {
    $p = Join-Path $repo 'local.properties'
    if (Test-Path $p) { $line = Get-Content $p | Where-Object { $_ -match "^\s*launcher\.$name\s*[=:]" } | Select-Object -First 1; if ($line) { return ($line -replace "^\s*launcher\.$name\s*[=:]\s*",'' -replace '\\:',':' -replace '\\\\','\').Trim() } }
    return $null
}
function VerNums([string]$v) { $p = $v.TrimStart('v').Split('.'); if ($p.Count -lt 2 -or $p.Count -gt 3 -or ($p | Where-Object { $_ -notmatch '^\d+$' })) { return $null }; $n = @($p | ForEach-Object { [int]$_ }); while ($n.Count -lt 3) { $n += 0 }; return ,$n }
function Later([int[]]$a,[int[]]$b) { for ($i=0;$i -lt 3;$i++) { if ($a[$i] -ne $b[$i]) { return $a[$i] -gt $b[$i] } }; return $false }
Push-Location $repo
$original = Get-Content -Raw $gradleFile
$changed = $false
try {
    if (git status --porcelain) { Fail 'working tree must be clean' }
    $settings = @{}; foreach ($n in 'storeFile','storePassword','keyAlias','keyPassword') { $settings[$n] = ReadProp $n; if (-not $settings[$n]) { Fail "launcher.$n missing in local.properties" } }
    $store = $settings.storeFile; if (-not [IO.Path]::IsPathRooted($store)) { $store = Join-Path $repo "app\$store" }; if (-not (Test-Path $store)) { Fail "keystore not found: $store" }
    $keytool = if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin\keytool.exe'))) { Join-Path $env:JAVA_HOME 'bin\keytool.exe' } else { 'keytool' }
    $env:LAUNCHER_RELEASE_CHECK_PASS = $settings.storePassword
    try { $listing = & $keytool -list -v -keystore $store -alias $settings.keyAlias -storepass:env LAUNCHER_RELEASE_CHECK_PASS; if ($LASTEXITCODE -ne 0) { Fail 'keytool could not open launcher release key' } } finally { Remove-Item Env:LAUNCHER_RELEASE_CHECK_PASS -ErrorAction SilentlyContinue }
    $digest = ($listing | Select-String 'SHA256:\s*([0-9A-F:]+)' | Select-Object -First 1).Matches[0].Groups[1].Value.Replace(':','').ToLower()
    if ($digest -ne $ReleaseCert) { Fail "launcher key certificate mismatch ($digest)" }
    $code = [int]([regex]::Match($original,'(?m)^\s*versionCode\s*=\s*(\d+)').Groups[1].Value); $name = [regex]::Match($original,'(?m)^\s*versionName\s*=\s*"([^"]+)"').Groups[1].Value
    if (-not $code -or -not $name) { Fail 'could not read versionCode/versionName' }
    if ($NoBump) { if ($Version -and $Version -ne $name) { Fail "-NoBump uses current version $name" }; $Version=$name } else { if (-not $Version) { Fail 'supply -Version (or -NoBump)' }; $want=VerNums $Version; $have=VerNums $name; if (-not $want -or -not (Later $want $have)) { Fail "version $Version is invalid or not later than $name" }; $code++ }
    $triplet=VerNums $Version; if (-not $triplet) { Fail 'version must have two or three numeric parts' }; $Version=$triplet -join '.'; $tag="v$Version"
    if (-not $NoBump -and ((git tag --list $tag) -or (git ls-remote --tags origin "refs/tags/$tag" 2>$null))) { Fail "tag $tag already exists" }
    if (-not $NoBump) { $text=$original -replace '(?m)^(\s*versionCode\s*=\s*)\d+',"`${1}$code"; $text=$text -replace '(?m)^(\s*versionName\s*=\s*)"[^"]+"',"`${1}`"$Version`""; [IO.File]::WriteAllText($gradleFile,$text); $changed=$true }
    Run $gradlew @('-q','assembleRelease')
    $apk=Join-Path $repo 'app\build\outputs\apk\release\app-release.apk'; $mapping=Join-Path $repo 'app\build\outputs\mapping\release\mapping.txt'
    if (-not (Test-Path $mapping)) { Fail "R8 mapping missing: $mapping" }; Assert-ReleaseApk $apk $code $Version
    $out=Join-Path $repo "build\release\v$Version"; New-Item -ItemType Directory -Force $out | Out-Null
    $apkOut=Join-Path $out "commercial-break-launcher-v$Version.apk"; $mapOut=Join-Path $out "mapping-v$Version.txt"; Copy-Item $apk $apkOut -Force; Copy-Item $mapping $mapOut -Force
    Write-Host "Release files:`n$apkOut`n$mapOut"
    $branch=(git branch --show-current).Trim(); $args=@('release','create',$tag,$apkOut,$mapOut,'--title',$tag); if ($Prerelease) { $args += '--prerelease' }; if ($Notes) { $args += @('--notes-file',(Resolve-Path $Notes).Path) }
    if ($Publish) { if (-not (Get-Command gh -ErrorAction SilentlyContinue)) { Fail 'gh CLI is required for -Publish' }; if (-not $NoBump) { Run 'git' @('add','app/build.gradle.kts'); Run 'git' @('commit','-m',"Release $tag") }; Run 'git' @('push','origin',$branch); Run 'gh' $args }
    else { if (-not $NoBump) { Write-Host "git add app/build.gradle.kts && git commit -m `"Release $tag`"" }; Write-Host "git push origin $branch"; Write-Host "gh $($args -join ' ') --target $branch"; Write-Host 'Nothing was committed, pushed or published.'; $changed=$false }
} catch { if ($changed) { [IO.File]::WriteAllText($gradleFile,$original); Write-Host 'Version change undone.' -ForegroundColor Yellow }; throw } finally { Pop-Location }
