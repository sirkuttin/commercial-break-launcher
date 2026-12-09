# Checks the launcher's signed release APK. Dot-sourced by release.ps1.
$ReleaseCert = 'd07d7b1d52688bbb540a3a8d1a572f6f7f084340947529f28660641bd8571dd9'
$Package = 'com.commercialbreakbreak.launcher'
function Sdk {
    $props = Join-Path $repo 'local.properties'
    if (Test-Path $props) {
        $line = Get-Content $props | Where-Object { $_ -match '^\s*sdk\.dir\s*=' } | Select-Object -First 1
        if ($line) { return ($line -replace '^\s*sdk\.dir\s*=\s*', '' -replace '\\:', ':' -replace '\\\\', '\').Trim() }
    }
    foreach ($candidate in @($env:ANDROID_HOME, $env:ANDROID_SDK_ROOT, (Join-Path $env:LOCALAPPDATA 'Android\Sdk'))) { if ($candidate -and (Test-Path $candidate)) { return $candidate } }
    throw 'no Android SDK found (sdk.dir in local.properties, or ANDROID_HOME)'
}
function BuildTool([string] $name) {
    $dir = Get-ChildItem (Join-Path (Sdk) 'build-tools') -Directory | Sort-Object { [version]($_.Name -replace '[^0-9.].*$', '') } | Select-Object -Last 1
    if (-not $dir) { throw 'no Android build-tools in the SDK' }
    foreach ($candidate in @("$name.bat", "$name.exe", $name)) { $path = Join-Path $dir.FullName $candidate; if (Test-Path $path) { return $path } }
    throw "no $name in $($dir.FullName)"
}
function Assert-ReleaseApk([string] $apk, [int] $code, [string] $name) {
    $badging = & (BuildTool 'aapt2') dump badging $apk | Select-Object -First 1
    if (-not "$badging".StartsWith("package: name='$Package' versionCode='$code' versionName='$name'")) { throw "unexpected APK package/version: $badging" }
    $certs = & (BuildTool 'apksigner') verify --print-certs $apk
    if ($LASTEXITCODE -ne 0) { throw "apksigner rejected APK: $($certs -join "`n")" }
    $digests = @($certs | Select-String 'certificate SHA-256 digest: ([0-9a-f]+)' | ForEach-Object { $_.Matches[0].Groups[1].Value })
    if ($digests.Count -ne 1 -or $digests[0] -ne $ReleaseCert) { throw "APK signer mismatch: $($digests -join ', ')" }
    Write-Host "APK verified: $Package $name ($code), certificate $($ReleaseCert.Substring(0,8))..."
}
