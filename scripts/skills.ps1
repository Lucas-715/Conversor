param([switch]$Install)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$dest = Join-Path $root '.agents/skills'
$homeDir = if ($env:CODEX_HOME) { $env:CODEX_HOME } else { Join-Path $HOME '.codex' }
$helper = Join-Path $homeDir 'skills/.system/skill-installer/scripts/install-skill-from-github.py'
$catalog = Get-Content -Raw -LiteralPath (Join-Path $root 'docs/skills-lock.json') | ConvertFrom-Json
$count = 0
foreach ($entry in $catalog.PSObject.Properties) {
    $repo = $entry.Name
    $ref = $entry.Value.ref
    if ($repo -notmatch '^[a-z0-9][a-z0-9_.-]*/[a-z0-9][a-z0-9_.-]*$' -or $ref -notmatch '^[0-9a-f]{40}$') {
        throw "Invalid source: $repo"
    }
    $missing = @()
    foreach ($path in $entry.Value.paths) {
        if ($path -notmatch '^(?:[.]?[a-z0-9][a-z0-9_-]*/)*[a-z0-9][a-z0-9_-]*$') { throw "Invalid path: $path" }
        $name = Split-Path -Leaf $path
        if (!(Test-Path -LiteralPath (Join-Path $dest $name))) { $missing += $path }
    }
    if ($Install -and $missing.Count) {
        if (!(Test-Path -LiteralPath $helper)) { throw "Missing Codex installer: $helper" }
        & python $helper --repo $repo --ref $ref --method download --dest $dest --path @missing
        if ($LASTEXITCODE) { throw "Installation failed: $repo" }
    }
    foreach ($path in $entry.Value.paths) {
        $name = Split-Path -Leaf $path
        $file = Join-Path $dest "$name/SKILL.md"
        if (!(Test-Path -LiteralPath $file -PathType Leaf)) { throw "Missing: $name" }
        $metadata = (Get-Content -Raw -Encoding UTF8 -LiteralPath $file) -split '(?m)^---\s*$', 3
        if ($metadata.Count -ne 3 -or $metadata[1] -notmatch "(?m)^name:\s*$name\s*$") { throw "Invalid metadata: $name" }
        $count++
    }
    Write-Output "$repo OK"
}
Write-Output "$count skills verified"
