param([string]$docx, [string]$pdf)
$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0
try {
  $d = $word.Documents.Open($docx, $false, $false)
  $d.TablesOfContents | ForEach-Object { $_.Update() }
  $d.Fields.Update() | Out-Null
  $d.Save()
  $d.ExportAsFixedFormat($pdf, 17)
  "paginas: " + $d.ComputeStatistics(2)
  $d.Close()
} finally { $word.Quit() }
