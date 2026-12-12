' Runs the AI inbox checker without opening a window (used by Windows Task Scheduler).
CreateObject("WScript.Shell").Run """C:\Program Files\nodejs\node.exe"" ""C:\Users\User\israel-events\tools\inbox.js""", 0, False
