# Перезапуск приложения: остановка, сборка, запуск
$ErrorActionPreference = "Stop"

Get-CimInstance Win32_Process -Filter "Name='java.exe'" |
    Where-Object { $_.CommandLine -like "*autosalon-1.0.0.jar*" } |
    ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }

mvn -B -q -DskipTests package

# Запуск в отдельном процессе; журнал пишется самим приложением в run.log
Start-Process -FilePath "java" `
    -ArgumentList "-Dfile.encoding=UTF-8", "-Dspring.main.banner-mode=off", `
                  "-jar", "target\autosalon-1.0.0.jar", "--logging.file.name=run.log" `
    -WindowStyle Hidden

$ready = $false
for ($i = 0; $i -lt 40; $i++) {
    Start-Sleep -Seconds 2
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:8084/login" -UseBasicParsing -TimeoutSec 3
        if ($response.StatusCode -eq 200) { $ready = $true; break }
    } catch { }
}

if ($ready) { "Приложение запущено: http://localhost:8084" } else { "Приложение не ответило, см. run.log" }
