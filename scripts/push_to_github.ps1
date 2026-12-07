$ErrorActionPreference = "Stop"

Set-Location "e:\workspace\projects\mini project"
$env:PATH = "$env:LOCALAPPDATA\Programs\MinGit\cmd;C:\Program Files\GitHub CLI;$env:PATH"

Write-Host "1/3 Signing into GitHub (sachinteggelli01)..." -ForegroundColor Cyan
gh auth login --hostname github.com --git-protocol https --web

Write-Host "2/3 Configuring Git HTTPS credentials..." -ForegroundColor Cyan
gh auth setup-git

Write-Host "3/3 Creating repo and pushing main branch..." -ForegroundColor Cyan
$repo = "sachinteggelli01/jharkhand-vernacular-pedagogy-app"
$exists = $false
try {
    gh repo view $repo | Out-Null
    $exists = $true
} catch {
    $exists = $false
}

if (-not $exists) {
    gh repo create $repo --public --source=. --remote=origin --push
} else {
    $remotes = git remote
    if ($remotes -notcontains "origin") {
        git remote add origin "https://github.com/$repo.git"
    }
    git push -u origin main
}

Write-Host "Done! Live at: https://github.com/$repo" -ForegroundColor Green
