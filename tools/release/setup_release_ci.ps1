# Update 821: one-time set-up so GitHub can build and sign Voltcap's releases. Run it ONCE, on the PC that has the release key:
#   powershell -ExecutionPolicy Bypass -File tools\release\setup_release_ci.ps1
# (from the project folder that has keystore.properties, voltcap_api.properties and app\libs\discord)
#
# What it does, in this order - it stops at the first thing that isn't right, before any key leaves this PC:
# 1. Looks for the files a release needs. Nothing on this PC is changed or deleted.
# 2. Makes the protected place on GitHub ("voltcap-release"): only the main branch may use it, and every use waits for YOUR approval.
# 3. Checks that protection really is there.
# 4. Puts Discord's SDK in a PRIVATE repository of yours (voltcap-build-files): its licence doesn't allow sharing it.
# 5. Asks for a read-only token for that one private repository (you make it in the browser).
# 6. Stores the key, its passwords, the service's address and the token there, encrypted. Nobody can read them back, you included.
# Nothing is built or published by this script. To undo: GitHub > Settings > Environments > voltcap-release > Delete.
$ErrorActionPreference = "Continue"
$root = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
Set-Location $root
$repo = "dzepdzep/Voltcap"; $files = "dzepdzep/voltcap-build-files"; $envName = "voltcap-release"
function Stop-Here($m) { Write-Host ""; Write-Host "STOPPED: $m" -ForegroundColor Red; exit 1 }
function Ok($m) { Write-Host "  OK  $m" -ForegroundColor Green }

Write-Host "1. The files on this PC"
$ksProps = Join-Path $root "keystore.properties"
if (-not (Test-Path $ksProps)) { Stop-Here "keystore.properties is not in $root" }
$p = @{}
foreach ($l in Get-Content $ksProps) { if ($l -match '^\s*([A-Za-z]+)\s*=\s*(.*?)\s*$') { $p[$Matches[1]] = $Matches[2] } }
foreach ($k in "storeFile", "storePassword", "keyAlias", "keyPassword") { if (-not $p[$k]) { Stop-Here "keystore.properties has no $k" } }
$jks = $p["storeFile"].Trim('"')
if (-not [IO.Path]::IsPathRooted($jks)) { $jks = Join-Path $root $jks }
if (-not (Test-Path -LiteralPath $jks)) { Stop-Here "the release key isn't where keystore.properties says" }
Ok "release key and its passwords"
$api = Join-Path $root "voltcap_api.properties"
if (-not (Test-Path $api) -or -not (Select-String -Path $api -Pattern '^\s*base\s*=\s*https://' -Quiet)) {
    Stop-Here "voltcap_api.properties (base=https://...) is not in $root - copy it from the folder v0.7.0 was built in"
}
Ok "address of Voltcap's service"
$sdk = Join-Path $root "app\libs\discord"
if (-not (Test-Path "$sdk\lib\release\discord_partner_sdk.aar") -or -not (Test-Path "$sdk\include")) { Stop-Here "Discord's SDK is not in app\libs\discord" }
Ok "Discord's SDK"

if (-not (Get-Command gh -ErrorAction SilentlyContinue)) { Stop-Here "GitHub's command-line tool (gh) is missing - run tools\release\setup_github.ps1 first" }
$me = gh api user --jq .login
if ($LASTEXITCODE -ne 0) { Stop-Here "not signed in to GitHub - run: gh auth login" }
if ($me -ne "dzepdzep") { Stop-Here "signed in as $me, not dzepdzep" }
$myId = gh api user --jq .id

Write-Host "2. The protected place on GitHub"
$body = '{"wait_timer":0,"prevent_self_review":false,"reviewers":[{"type":"User","id":' + $myId + '}],"deployment_branch_policy":{"protected_branches":false,"custom_branch_policies":true}}'
$body | gh api -X PUT "repos/$repo/environments/$envName" --input - | Out-Null
if ($LASTEXITCODE -ne 0) { Stop-Here "GitHub didn't make the environment" }
$branches = @(gh api "repos/$repo/environments/$envName/deployment-branch-policies" --jq '.branch_policies[].name')
if ($branches -notcontains "main") { gh api -X POST "repos/$repo/environments/$envName/deployment-branch-policies" -f name=main | Out-Null }

Write-Host "3. Is it really protected?"
$branches = @(gh api "repos/$repo/environments/$envName/deployment-branch-policies" --jq '.branch_policies[].name')
if ($branches.Count -ne 1 -or $branches[0] -ne "main") { Stop-Here "branches other than main may use it: $($branches -join ', ')" }
$reviewers = @(gh api "repos/$repo/environments/$envName" --jq '.protection_rules[].reviewers[]?.reviewer.login')
if ($reviewers.Count -ne 1 -or $reviewers[0] -ne "dzepdzep") { Stop-Here "it doesn't wait for your approval (reviewers: '$($reviewers -join ', ')')" }
Ok "only main, and only after your approval"

Write-Host "4. Discord's SDK in your private repository (can take some minutes)"
$private = gh api "repos/$files" --jq .private 2>$null
if ($LASTEXITCODE -ne 0) {
    gh repo create $files --private --add-readme --description "Files Voltcap's release build needs (private)" | Out-Null
    $private = gh api "repos/$files" --jq .private
}
if ($private -ne "true") { Stop-Here "$files is not private - nothing was uploaded" }
$tgz = Join-Path $env:TEMP "discord-sdk.tgz"
& "$env:SystemRoot\System32\tar.exe" -czf $tgz -C $sdk include lib/release/discord_partner_sdk.aar
if ($LASTEXITCODE -ne 0) { Stop-Here "couldn't pack Discord's SDK" }
$sha = (Get-FileHash $tgz -Algorithm SHA256).Hash.ToLower()
cmd /c "gh release view discord-sdk -R $files >nul 2>nul"
if ($LASTEXITCODE -ne 0) { gh release create discord-sdk -R $files --title "Discord SDK" --notes "For Voltcap's release build." | Out-Null }
gh release upload discord-sdk $tgz -R $files --clobber
if ($LASTEXITCODE -ne 0) { Stop-Here "the upload failed" }
Remove-Item $tgz
gh variable set DISCORD_SDK_SHA256 -R $repo --env $envName --body $sha
if ($LASTEXITCODE -ne 0) { Stop-Here "GitHub didn't take the SDK's checksum" }
Ok "uploaded"

Write-Host "5. A read-only token for that private repository"
Write-Host "   The browser opens. Name: voltcap release build. Repository access: Only select repositories > voltcap-build-files."
Write-Host "   Permissions > Repository permissions > Contents: Read-only. Nothing else. Then Generate, copy it and paste it here."
Start-Process "https://github.com/settings/personal-access-tokens/new"
$sec = Read-Host "Token" -AsSecureString
$tok = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($sec)).Trim()
if ($tok -notmatch '^github_pat_') { Stop-Here "that isn't a fine-grained token (they start with github_pat_)" }

Write-Host "6. Storing them, encrypted"
function Store($name, $value) {
    $value | gh secret set $name -R $repo --env $envName | Out-Null
    if ($LASTEXITCODE -ne 0) { Stop-Here "GitHub didn't take $name" }
    Ok $name
}
Store "VOLTCAP_BUILD_FILES_TOKEN" $tok
Store "VOLTCAP_RELEASE_KEYSTORE_B64" ([Convert]::ToBase64String([IO.File]::ReadAllBytes($jks)))
Store "VOLTCAP_KEYSTORE_PROPERTIES_B64" ([Convert]::ToBase64String([IO.File]::ReadAllBytes($ksProps)))
Store "VOLTCAP_API_PROPERTIES_B64" ([Convert]::ToBase64String([IO.File]::ReadAllBytes($api)))
$tok = $null; $p = $null

Write-Host ""
Write-Host "Done. From now on: GitHub > Actions > 'Release build' > Run workflow > the version. You approve it, and publish the draft it makes."
Write-Host "Keep your own copy of the key: GitHub can't give it back."
