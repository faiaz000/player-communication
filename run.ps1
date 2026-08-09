param(
    [Parameter(Position = 0, Mandatory = $true)]
    [ValidateSet("same", "multi")]
    [string]$Mode,

    [Parameter(Position = 1)]
    [string]$InitialMessage = "Hello"
)

$ErrorActionPreference = "Stop"

function Compile-Project {
    Write-Host "Compiling project..."

    & mvn clean compile

    if ($LASTEXITCODE -ne 0) {
        throw "Maven compilation failed."
    }
}

function Start-SameProcess {
    param(
        [string]$Message
    )

    Write-Host ""
    Write-Host "Starting both players in the same Java process..."

    & java `
        -cp "target/classes" `
        "com.faiaz.player.application.SameProcessMain" `
        $Message

    if ($LASTEXITCODE -ne 0) {
        throw "Same-process application failed."
    }
}

function Start-MultiProcess {
    param(
        [string]$Message
    )

    Write-Host ""
    Write-Host "Starting Player-2..."

    $player2Arguments = @(
        "-cp"
        "target/classes"
        "com.faiaz.player.multiprocess.Player2Process"
    )

    $player2Process = Start-Process `
        -FilePath "java" `
        -ArgumentList $player2Arguments `
        -NoNewWindow `
        -PassThru

    try {
        Start-Sleep -Seconds 1

        if ($player2Process.HasExited) {
            throw "Player-2 stopped before Player-1 could connect."
        }

        Write-Host "Starting Player-1..."

        & java `
            -cp "target/classes" `
            "com.faiaz.player.multiprocess.Player1Process" `
            $Message

        if ($LASTEXITCODE -ne 0) {
            throw "Player-1 failed."
        }

        $player2Process.WaitForExit()

    }
    finally {
        if (-not $player2Process.HasExited) {
            Write-Host "Stopping Player-2..."
            Stop-Process -Id $player2Process.Id -Force
        }
    }
}

Compile-Project

switch ($Mode) {
    "same" {
        Start-SameProcess -Message $InitialMessage
    }

    "multi" {
        Start-MultiProcess -Message $InitialMessage
    }
}