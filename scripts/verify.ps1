$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$mavenCommand = Get-Command mvn -ErrorAction SilentlyContinue
if ($mavenCommand) {
  $maven = 'mvn'
} elseif (Test-Path -LiteralPath 'D:\InsureTechX\.tools\apache-maven-3.9.9\bin\mvn.cmd') {
  $maven = 'D:\InsureTechX\.tools\apache-maven-3.9.9\bin\mvn.cmd'
} else {
  throw 'Maven was not found. Install Maven 3.9+ or add mvn to PATH.'
}

Push-Location (Join-Path $root 'backend')
try {
  & $maven -q test
  if ($LASTEXITCODE -ne 0) { throw 'Backend tests failed.' }
} finally {
  Pop-Location
}

Push-Location (Join-Path $root 'frontend')
try {
  cmd /c "npm run lint"
  if ($LASTEXITCODE -ne 0) { throw 'Frontend lint failed.' }
  cmd /c "npm run build"
  if ($LASTEXITCODE -ne 0) { throw 'Frontend build failed.' }
} finally {
  Pop-Location
}

'All CIVIC-SPHERE verification checks passed.'
