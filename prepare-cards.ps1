param([string]$Source = "$PSScriptRoot\build\rws-source\cards")
$ErrorActionPreference='Stop'
Add-Type -AssemblyName PresentationCore
foreach($id in 0..77){
    $index=$id
    if($id -eq 8){$index=11}
    if($id -eq 11){$index=8}
    $name='ar{0:00}' -f $index
    if($id -ge 22){
        $prefix=@('wa','cu','sw','pe')[[Math]::Floor(($id-22)/14)]
        $name='{0}{1:00}' -f $prefix,(($id-22)%14+1)
    }
    $path=(Resolve-Path "$Source\$name.jpg").Path
    foreach($h in 254,116){
        $img=[Windows.Media.Imaging.BitmapImage]::new()
        $img.BeginInit()
        $img.CacheOption=[Windows.Media.Imaging.BitmapCacheOption]::OnLoad
        $img.DecodePixelHeight=$h
        $img.UriSource=[Uri]::new($path)
        $img.EndInit()
        $palette=[Windows.Media.Imaging.BitmapPalette]::new($img,256)
        $converted=[Windows.Media.Imaging.FormatConvertedBitmap]::new($img,[Windows.Media.PixelFormats]::Indexed8,$palette,0)
        $enc=[Windows.Media.Imaging.PngBitmapEncoder]::new()
        $enc.Frames.Add([Windows.Media.Imaging.BitmapFrame]::Create($converted))
        $prefix=if($h -eq 254){'face'}else{'mini'}
        $out=[IO.File]::Create("$PSScriptRoot\art\$prefix$id.png")
        try{$enc.Save($out)}finally{$out.Dispose()}
    }
}
