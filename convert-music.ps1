# Windows PowerShell 5.1, conversion locale avec le transcodeur Windows.
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Runtime.WindowsRuntime
$fileType=[Windows.Storage.StorageFile,Windows.Storage,ContentType=WindowsRuntime]
$resultType=[Windows.Media.Transcoding.PrepareTranscodeResult,Windows.Media.Transcoding,ContentType=WindowsRuntime]
$transcoder=[Windows.Media.Transcoding.MediaTranscoder,Windows.Media.Transcoding,ContentType=WindowsRuntime]::new()
$profile=[Windows.Media.MediaProperties.MediaEncodingProfile,Windows.Media.MediaProperties,ContentType=WindowsRuntime]::CreateWav(0)
$profile.Audio=[Windows.Media.MediaProperties.AudioEncodingProperties,Windows.Media.MediaProperties,ContentType=WindowsRuntime]::CreatePcm(16000,1,16)
function Wait-TarotOperation($op,$type,$pattern) {
    $method=[System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object {
        $_.Name -eq 'AsTask' -and $_.GetParameters().Length -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq $pattern
    } | Select-Object -First 1
    $task=$method.MakeGenericMethod($type).Invoke($null,@($op))
    $task.GetAwaiter().GetResult()
}
$src=Wait-TarotOperation ($fileType::GetFileFromPathAsync("$PSScriptRoot\art\wasteland.mp3")) $fileType 'IAsyncOperation`1'
$path="$PSScriptRoot\build\converted.wav"
if (!(Test-Path $path)) {New-Item -ItemType File -Path $path | Out-Null}
$dest=Wait-TarotOperation ($fileType::GetFileFromPathAsync($path)) $fileType 'IAsyncOperation`1'
$result=Wait-TarotOperation ($transcoder.PrepareFileTranscodeAsync($src,$dest,$profile)) $resultType 'IAsyncOperation`1'
if (!$result.CanTranscode) {throw $result.FailureReason}
Wait-TarotOperation ($result.TranscodeAsync()) ([double]) 'IAsyncActionWithProgress`1'
# En-tête PCM minimal, sans blocs auxiliaires du transcodeur.
$raw=[IO.File]::ReadAllBytes($path)
$p=12
while($p+8 -le $raw.Length) {
    $name=[Text.Encoding]::ASCII.GetString($raw,$p,4)
    $size=[BitConverter]::ToInt32($raw,$p+4)
    if ($name -eq 'data') {break}
    $p+=8+$size+($size%2)
}
if ($name -ne 'data' -or $size -lt 3900000 -or $p+8+$size -gt $raw.Length) {throw 'PCM incomplet'}
$out=[IO.BinaryWriter]::new([IO.File]::Create("$PSScriptRoot\art\wasteland.wav"))
try {
    $out.Write([Text.Encoding]::ASCII.GetBytes('RIFF'))
    $out.Write([int](36+$size))
    $out.Write([Text.Encoding]::ASCII.GetBytes('WAVEfmt '))
    $out.Write([int]16)
    $out.Write([int16]1)
    $out.Write([int16]1)
    $out.Write([int]16000)
    $out.Write([int]32000)
    $out.Write([int16]2)
    $out.Write([int16]16)
    $out.Write([Text.Encoding]::ASCII.GetBytes('data'))
    $out.Write([int]$size)
    $out.Write($raw,($p+8),$size)
} finally {$out.Close()}
