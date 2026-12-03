param(
    [int]$VersionCode = 3,
    [string]$VersionName = "3.0",
    [string]$KsPass = ""
)
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$bt = "C:\Users\Awais\AppData\Local\Android\Sdk\build-tools\36.0.0"
$androidJar = "C:\Users\Awais\AppData\Local\Android\Sdk\platforms\android-36\android.jar"
$build = Join-Path $root "build"
$ks = Join-Path $root ".keystore\awix.p12"
$passFile = Join-Path $root ".keystore\pass.txt"
if ([string]::IsNullOrEmpty($KsPass)) {
    if (Test-Path $passFile) {
        $KsPass = (Get-Content $passFile -Raw).Trim()
    } else {
        throw "Provide -KsPass or .keystore\pass.txt"
    }
}

if (Test-Path $build) { Remove-Item -Recurse -Force $build }
New-Item -ItemType Directory -Force -Path "$build\gen", "$build\classes_out", "$build\dex_out" | Out-Null

& "$bt\aapt2.exe" compile --dir "$root\res" -o "$build\res.zip"
if ($LASTEXITCODE -ne 0) { throw "aapt2 compile failed" }

& "$bt\aapt2.exe" link -o "$build\base.apk" `
    -I $androidJar `
    --manifest "$root\AndroidManifest.xml" `
    --java "$build\gen" `
    --min-sdk-version 23 `
    --target-sdk-version 34 `
    --version-code $VersionCode `
    --version-name $VersionName `
    "$build\res.zip"
if ($LASTEXITCODE -ne 0) { throw "aapt2 link failed" }

$appFiles = @(Get-ChildItem "$root\src" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }) +
            @(Get-ChildItem "$build\gen" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName })
javac --release 8 -encoding UTF-8 -classpath "$androidJar;$root\.deps\stubs_out" -d "$build\classes_out" @appFiles
if ($LASTEXITCODE -ne 0) { throw "javac failed" }

$appClasses = Get-ChildItem "$build\classes_out" -Recurse -Filter "*.class" | ForEach-Object { $_.FullName }
$zxingDexes = Get-ChildItem "$root\.deps\zxing_split" -Recurse -Filter "*.dex" | ForEach-Object { $_.FullName }
$argFile = "$build\d8_args.txt"
[System.IO.File]::WriteAllLines($argFile, (@($appClasses) + @($zxingDexes)))

& "$bt\d8.bat" --release --min-api 23 --lib $androidJar --output "$build\dex_out" "@$argFile"
if ($LASTEXITCODE -ne 0) { throw "d8 failed" }

python -c "import zipfile, shutil; shutil.copyfile(r'$build\base.apk', r'$build\unaligned.apk'); z=zipfile.ZipFile(r'$build\unaligned.apk', 'a', compression=zipfile.ZIP_DEFLATED); z.write(r'$build\dex_out\classes.dex', 'classes.dex'); z.close()"

& "$bt\zipalign.exe" -f -p 4 "$build\unaligned.apk" "$build\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw "zipalign failed" }

& "$bt\apksigner.bat" sign --ks $ks --ks-pass "pass:$KsPass" --key-pass "pass:$KsPass" `
    --out "$build\signed.apk" "$build\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw "apksigner sign failed" }

Copy-Item -Force "$build\signed.apk" (Join-Path $root "Awix.apk")
& "$bt\apksigner.bat" verify -v (Join-Path $root "Awix.apk") | Select-Object -First 6
Get-Item (Join-Path $root "Awix.apk") | Select-Object Name, Length, LastWriteTime
