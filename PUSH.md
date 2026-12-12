# nijatva-expenses

Generated from the template, then filled in: amounts in paise, a month total, categories and a CSV share.

## The decision that shaped it
Money is stored as integer paise, never as a Double: 0.1 + 0.2 is 0.30000000000000004, and a
money app that is off by a paisa is a broken app.

## Policy
Checked against the suite policy before packaging: `--class utility`, **0 problems**.
Static checks: every `R.string` reference defined, braces balanced, manifest valid.

## Push
```powershell
$ErrorActionPreference = "Continue"
$zip = "$HOME\Downloads\nijatva-expenses.zip"
if (Test-Path "$HOME\Downloads\expenses") { Remove-Item "$HOME\Downloads\expenses" -Recurse -Force }
Expand-Archive $zip "$HOME\Downloads\expenses" -Force
if (-not (Test-Path "$HOME\nexp\.git")) { cd $HOME; git clone https://github.com/nijatva/nijatva-expenses.git nexp }
cd $HOME\nexp; git pull --rebase 2>&1 | Out-Null
Copy-Item "$HOME\Downloads\expenses\expenses\*" "$HOME\nexp\" -Recurse -Force
git status --short
git add -A; git commit -m "expenses: amounts in paise"; git push
Write-Host "expenses pushed" -ForegroundColor Green
```

## Not built, and why
See the notes at the end of the app's own README. The short version: each of these is a working
first version of one screen, not a finished app.
