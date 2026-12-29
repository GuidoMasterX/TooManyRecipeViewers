param(
	# Defaults to the final (plain-name) jar of the active 21.1-neoforge preset.
	[string] $JarPath = (Get-ChildItem -Path "$PSScriptRoot\..\versions\21.1-neoforge\build\libs" -Filter "toomanyrecipeviewers-*.jar" |
		Where-Object { $_.Name -notmatch '-(dev|sources|unremapped|remapped|downgraded|downgraded-shaded)\.jar$' } |
		Sort-Object LastWriteTime -Descending |
		Select-Object -First 1).FullName
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem

if (-not (Test-Path -LiteralPath $JarPath)) {
	throw "Jar not found: $JarPath"
}

$archive = [System.IO.Compression.ZipFile]::OpenRead($JarPath)
$failures = [System.Collections.Generic.List[string]]::new()

function Get-Entry([string] $name) {
	$archive.Entries | Where-Object { $_.FullName -eq $name } | Select-Object -First 1
}

function Get-EntryBytes([string] $name) {
	$entry = Get-Entry $name
	if ($null -eq $entry) { return $null }
	
	$stream = $entry.Open()
	$memory = New-Object System.IO.MemoryStream
	$stream.CopyTo($memory)
	$stream.Close()
	$bytes = $memory.ToArray()
	$memory.Dispose()
	return $bytes
}

function Assert-True([bool] $condition, [string] $message) {
	if ($condition) {
		Write-Host "  ok    $message"
	} else {
		Write-Host "  FAIL  $message"
		$failures.Add($message)
	}
}

Write-Host "Auditing $JarPath"

$names = @($archive.Entries | ForEach-Object { $_.FullName })

Write-Host "essential classes"
foreach ($required in @(
	'dev/nolij/toomanyrecipeviewers/TooManyRecipeViewersMod.class',
	'dev/nolij/toomanyrecipeviewers/impl/jei/common/ingredients/ItemStackHelper.class',
	'dev/nolij/toomanyrecipeviewers/impl/jei/api/gui/ingredient/TMRVTagKeys.class',
	'dev/nolij/toomanyrecipeviewers/impl/widget/TMRVScrollBoxWidget.class',
	# vendored JEI classes TMRV links against
	'mezz/jei/common/Internal.class',
	'mezz/jei/common/ingredients/TypedIngredient.class',
	'mezz/jei/common/ingredients/itemStacks/TypedItemStack.class',
	'mezz/jei/common/util/PlaceableUtil.class',
	'mezz/jei/common/util/TagUtil.class',
	# relocated external library JEI 19.57 needs at runtime
	'net/mezzdev/deduplicatingrunner/DelayedTaskScheduler.class'
)) {
	Assert-True ($names -contains $required) $required
}

Write-Host "no MezzConfig"
$mezzConfigClasses = @($names | Where-Object { $_ -like 'net/mezzdev/config/*' })
Assert-True ($mezzConfigClasses.Count -eq 0) "no net/mezzdev/config classes ($($mezzConfigClasses.Count) found)"

$mezzConfigRefs = [System.Collections.Generic.List[string]]::new()
foreach ($entry in $archive.Entries) {
	if (-not $entry.FullName.EndsWith('.class')) { continue }
	
	$stream = $entry.Open()
	$memory = New-Object System.IO.MemoryStream
	$stream.CopyTo($memory)
	$stream.Close()
	$text = [System.Text.Encoding]::GetEncoding(28591).GetString($memory.ToArray())
	$memory.Dispose()
	
	if ($text.Contains('net/mezzdev/config')) { $mezzConfigRefs.Add($entry.FullName) }
}
Assert-True ($mezzConfigRefs.Count -eq 0) "no net/mezzdev/config references ($($mezzConfigRefs.Count) found: $($mezzConfigRefs -join ', '))"

Write-Host "class file version"
$probe = Get-EntryBytes 'dev/nolij/toomanyrecipeviewers/TooManyRecipeViewersMod.class'
$major = if ($null -ne $probe) { [int] $probe[6] * 256 + [int] $probe[7] } else { 0 }
Assert-True ($major -eq 65) "class major version is 65 / Java 21 (found $major)"

Write-Host "jei stub metadata"
$modsToml = Get-EntryBytes 'META-INF/neoforge.mods.toml'
$modsTomlText = if ($null -ne $modsToml) { [System.Text.Encoding]::UTF8.GetString($modsToml) } else { '' }
$stubVersion = ([regex]::Match($modsTomlText, 'modId\s*=\s*"jei"[\s\S]{0,200}?version\s*=\s*"([^"]+)"')).Groups[1].Value
Assert-True ($stubVersion -match '^\d+\.\d+\.\d+\.\d+$') "jei stub has an expanded version (found '$stubVersion')"

Write-Host "no stale mixin targets"
$staleTargets = @('mezz/jei/library/ingredients/itemStacks/FullTypedItemStack.class',
	'mezz/jei/library/ingredients/itemStacks/NormalizedTypedItemStack.class',
	'mezz/jei/library/ingredients/itemStacks/NormalizedTypedItem.class')
foreach ($stale in $staleTargets) {
	Assert-True ($names -notcontains $stale) "absent: $stale"
}

# Every JEI type named by a shipped mixin must exist in the jar. A missing target only logs a
# warning when the mixin has no injections, but with defaultRequire: 1 it is a startup crash.
# Listing targets by hand is what missed the 19.51 and 19.57 moves.
$knownAbsentMixinTargets = @('mezz/jei/library/recipes/ExtendableRecipeCategoryHelper')
$mixinRefPattern = [regex]'mezz/jei(?:/[A-Za-z0-9$_]+)*/[A-Z][A-Za-z0-9$_]*'
$mixinRefs = [System.Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
foreach ($entry in $names) {
	if (-not $entry.StartsWith('dev/nolij/toomanyrecipeviewers/mixin/')) { continue }
	$bytes = Get-EntryBytes $entry
	if ($null -eq $bytes) { continue }
	$text = [System.Text.Encoding]::GetEncoding(28591).GetString($bytes)
	foreach ($match in $mixinRefPattern.Matches($text)) { [void] $mixinRefs.Add($match.Value) }
}
$missingMixinTargets = @($mixinRefs | Where-Object {
	$knownAbsentMixinTargets -notcontains $_ -and $names -notcontains ($_ + '.class')
})
Assert-True ($missingMixinTargets.Count -eq 0) "every JEI type used by a mixin is present ($($missingMixinTargets -join ', '))"
Write-Host "  note  $($mixinRefs.Count) JEI types referenced by mixins, $($knownAbsentMixinTargets.Count) reviewed absent"

Write-Host "mixin config"
# Mixin 0.8.7 (the version NeoForge 21.1 ships) parses the mixin lists as List<String>;
# the per-mixin {"class": ..., "required": false} form crashes the game at launch.
$mixinConfig = Get-EntryBytes 'toomanyrecipeviewers.mixins.json'
$mixinConfigText = if ($null -ne $mixinConfig) { [System.Text.Encoding]::UTF8.GetString($mixinConfig) } else { '' }
try {
	$mixinConfigJson = $mixinConfigText | ConvertFrom-Json
	$nonStringEntries = @()
	foreach ($list in @($mixinConfigJson.mixins, $mixinConfigJson.client, $mixinConfigJson.server)) {
		foreach ($entry in @($list)) {
			if ($null -ne $entry -and $entry -isnot [string]) { $nonStringEntries += $entry }
		}
	}
	Assert-True ($mixinConfigText.Length -gt 0) 'toomanyrecipeviewers.mixins.json is present and valid JSON'
	Assert-True ($nonStringEntries.Count -eq 0) "every mixin entry is a plain string ($($nonStringEntries.Count) object form found)"
} catch {
	Assert-True $false "toomanyrecipeviewers.mixins.json is valid JSON ($($_.Exception.Message))"
}

Write-Host "link completeness"
# Every mezz/jei + net/mezzdev class referenced by a shipped class must be present, or the
# reference must be on the reviewed allowlist below (missing classes fail at runtime with a
# ClassNotFoundException, lazily, at the first code path that touches them).
# NOTE: this scan under-reports reachability - callers through an interface (IDrawable) do not
# show up as references, so a missing class can still be reached dynamically.
$allowedMissing = @{
	'mezz/jei/common/config/IClientConfigs' = 'field type of Internal.getOptionalClientConfigs, only ever read through that Optional'
	'mezz/jei/common/util/LazyMappedList' = 'used by library/gui/ingredients/TagContentTooltipComponent, itself only reachable from library/gui/ingredients/RecipeSlot (absent)'
	'mezz/jei/common/util/QuadUtil' = 'only used by item model baking (NeoForgeLimitedQuadItemModel)'
	'mezz/jei/common/util/ServerCommandUtil' = 'JEI-server-only packets, never constructed client-side'
	'mezz/jei/common/util/TimeUtil' = 'only used by JEI own library PluginManager, never instantiated on 21.1'
	'mezz/jei/library/config/ModIdFormatConfig' = 'only used by JEI own library ModIdHelper, TMRV has its own ModIDHelper'
	'mezz/jei/library/config/StyledTextHelper' = 'same as ModIdFormatConfig: only used by JEI own library ModIdHelper'
	'mezz/jei/library/gui/ingredients/RecipeSlot' = 'JEI internal RecipeLayout path, TMRV implements its own RecipeLayoutBuilder'
	'mezz/jei/library/plugins/vanilla/ingredients/ItemStackHelper' = 'the vendored VanillaPlugin is never instantiated on 21.1, TMRV has its own ItemStackHelper'
	'mezz/jei/library/recipes/RecipeSerializers' = 'JEI own vanilla recipe classes'
	'mezz/jei/library/config/RecipeCategorySortingConfig$Snapshot' = 'only referenced by RecipeManagerInternal, which TMRV never instantiates'
}

$present = [System.Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
foreach ($name in $names) { [void] $present.Add($name) }
$missing = [System.Collections.Generic.SortedSet[string]]::new([StringComparer]::Ordinal)
$referencePattern = [regex]'(?<![A-Za-z0-9_$/\-])(?:mezz/jei|net/mezzdev)[A-Za-z0-9_$/*\-]*/?[A-Za-z0-9_$*\-]+'
foreach ($entry in $archive.Entries) {
	if (-not $entry.FullName.EndsWith('.class')) { continue }

	$stream = $entry.Open()
	$memory = New-Object System.IO.MemoryStream
	$stream.CopyTo($memory)
	$stream.Close()
	$text = [System.Text.Encoding]::GetEncoding(28591).GetString($memory.ToArray())
	$memory.Dispose()

	foreach ($match in $referencePattern.Matches($text)) {
		$target = $match.Value
		if ($target.EndsWith('.class')) { $target = $target.Substring(0, $target.Length - 6) }
		if ($target.Contains('*')) { continue }
		if ($present.Contains("$target.class")) { continue }
		[void] $missing.Add($target)
	}
}
$unexpectedMissing = @($missing | Where-Object { -not $allowedMissing.ContainsKey($_) })
Assert-True ($unexpectedMissing.Count -eq 0) "every referenced mezz/jei class is present ($($unexpectedMissing.Count) unexpected: $($unexpectedMissing -join ', '))"
$presentAllowlist = @($allowedMissing.Keys | Where-Object { $missing.Contains($_) })
Write-Host "  note  $($presentAllowlist.Count) reviewed allowlist entries are still missing: $($presentAllowlist -join ', ')"

$archive.Dispose()

if ($failures.Count -gt 0) {
	Write-Host ''
	Write-Host "AUDIT FAILED: $($failures.Count) problem(s)"
	exit 1
}

Write-Host ''
Write-Host 'AUDIT PASSED'
