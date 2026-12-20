# Creates the Stommarket24 server on AWS Lightsail and starts the site. Run once:
#   .\deploy\aws\launch.ps1                     # eu-central-1 (Frankfurt), 2 GB server for 12 $/month
#   .\deploy\aws\launch.ps1 -Region eu-north-1 -MonthlyPrice 7
#   .\deploy\aws\launch.ps1 -Name stommarket24-test -AppEnv test -MonthlyPrice 7 -Branch <branch>   # test server
# Needs AWS CLI v2 signed in (aws login / aws configure). Safe to run again: existing parts are kept.
# Creates: Lightsail instance "stommarket24" (Ubuntu 24.04), static IP "stommarket24-ip",
# ports 22/80/443, daily automatic snapshots. The server then installs Docker and starts the site by itself.
param(
    [string]$Region = "eu-central-1",
    [int]$MonthlyPrice = 12,
    [string]$Name = "stommarket24",
    [string]$RepoUrl = "https://github.com/varuzhan1/stommarket24.git",
    [string]$Branch = "claude/project-thread-ahspmo",
    [ValidateSet("prod", "test")]
    [string]$AppEnv = "prod"
)
$ErrorActionPreference = "Stop"
$aws = (Get-Command aws -ErrorAction SilentlyContinue).Source
if (-not $aws) { $aws = "C:\Program Files\Amazon\AWSCLIV2\aws.exe" }
function Aws { $out = & $aws --region $Region --output text @args; if ($LASTEXITCODE -ne 0) { throw "aws $($args[0]) $($args[1]) failed" }; $out }
function AwsTry { $prev = $ErrorActionPreference; $ErrorActionPreference = "Continue"; $out = & $aws --region $Region --output text @args 2>$null; $code = $LASTEXITCODE; $ErrorActionPreference = $prev; if ($code -ne 0) { return $null }; $out }

$account = Aws sts get-caller-identity --query Account
"AWS account: $account, region: $Region"

# 1. Server
$state = AwsTry lightsail get-instance-state --instance-name $Name --query state.name
if (-not $state) {
    $bundle = Aws lightsail get-bundles --query "bundles[?price==``$MonthlyPrice.0`` && contains(supportedPlatforms, 'LINUX_UNIX') && isActive && !contains(bundleId, 'ipv6')].bundleId | [0]"
    if (-not $bundle -or $bundle -eq "None") { throw "No Linux bundle for $MonthlyPrice $/month in $Region" }
    $userData = Join-Path $env:TEMP "$Name-setup.sh"
    $script = (Get-Content -Raw (Join-Path $PSScriptRoot "setup.sh")) -replace "`r`n", "`n" -replace "__REPO_URL__", $RepoUrl -replace "__BRANCH__", $Branch -replace "__APP_ENV__", $AppEnv
    # Lightsail runs user data with /bin/sh: save the bash script to a file and run it with bash
    $wrapper = "#!/bin/sh`ncat > /root/stommarket24-setup.sh <<'SETUP_EOF'`n$script`nSETUP_EOF`nbash /root/stommarket24-setup.sh > /var/log/stommarket24-setup.log 2>&1`n"
    [IO.File]::WriteAllText($userData, $wrapper)
    Aws lightsail create-instances --instance-names $Name --availability-zone "${Region}a" `
        --blueprint-id ubuntu_24_04 --bundle-id $bundle --user-data "file://$userData" `
        --tags "key=Project,value=$Name" | Out-Null
    "Server $Name created ($bundle, $MonthlyPrice $/month), starting..."
}
for ($i = 0; $i -lt 60; $i++) {
    $state = Aws lightsail get-instance-state --instance-name $Name --query state.name
    if ($state -eq "running") { break }
    Start-Sleep -Seconds 5
}
if ($state -ne "running") { throw "Server did not start (state: $state)" }

# 2. Static IP (free while attached)
$ipName = "$Name-ip"
if (-not (AwsTry lightsail get-static-ip --static-ip-name $ipName --query staticIp.name)) {
    Aws lightsail allocate-static-ip --static-ip-name $ipName | Out-Null
}
if ((Aws lightsail get-static-ip --static-ip-name $ipName --query staticIp.isAttached) -ne "True") {
    Aws lightsail attach-static-ip --static-ip-name $ipName --instance-name $Name | Out-Null
}
$ip = Aws lightsail get-static-ip --static-ip-name $ipName --query staticIp.ipAddress

# 3. Firewall: SSH (also used by the browser console), HTTP, HTTPS
Aws lightsail put-instance-public-ports --instance-name $Name --port-infos `
    "fromPort=22,toPort=22,protocol=tcp" "fromPort=80,toPort=80,protocol=tcp" "fromPort=443,toPort=443,protocol=tcp" | Out-Null

# 4. Daily automatic snapshots (kept 7 days)
AwsTry lightsail enable-add-on --resource-name $Name --add-on-request "addOnType=AutoSnapshot,autoSnapshotAddOnRequest={snapshotTimeOfDay=23:00}" | Out-Null

$url = "https://$($ip -replace '\.','-').sslip.io"
""
"Server: $Name, static IP $ip"
"Site:   $url  (the server sets itself up in about 10-15 minutes)"
"Waiting for the site..."
for ($i = 0; $i -lt 120; $i++) {
    try { $r = Invoke-WebRequest -UseBasicParsing -TimeoutSec 10 "$url/api/v1/meta"; if ($r.StatusCode -eq 200) { break } } catch { }
    Start-Sleep -Seconds 15
}
if ($r -and $r.StatusCode -eq 200) { "Site is up: $url" } else { "Site is not answering yet; check later: $url" }

# 5. Admin login, read from the server over a temporary SSH key from Lightsail
try {
    $tmp = Join-Path $env:TEMP "$Name-ssh"; New-Item -ItemType Directory -Force $tmp | Out-Null
    $key = Join-Path $tmp "key"
    $details = & $aws --region $Region --output json lightsail get-instance-access-details --instance-name $Name --protocol ssh | ConvertFrom-Json
    [IO.File]::WriteAllText($key, $details.accessDetails.privateKey)
    [IO.File]::WriteAllText("$key-cert.pub", $details.accessDetails.certKey)
    icacls $key /inheritance:r /grant:r "$($env:USERNAME):R" | Out-Null
    $admin = ssh -i $key -o StrictHostKeyChecking=no -o UserKnownHostsFile=NUL "ubuntu@$ip" "sudo grep -E '^ADMIN_(EMAIL|PASSWORD)=' /opt/stommarket24/.env"
    "Admin panel: $url/admin/"
    $admin
} catch { "Admin password: on the server in /opt/stommarket24/.env (Lightsail console -> Connect using SSH -> sudo cat /opt/stommarket24/.env)" }
finally { if ($tmp) { Remove-Item -Recurse -Force $tmp -ErrorAction SilentlyContinue } }
