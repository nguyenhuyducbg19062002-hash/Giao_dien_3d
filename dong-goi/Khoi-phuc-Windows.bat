@echo off
chcp 65001 >nul
rem Tra lai thanh tac vu va hinh nen goc cua Windows. Chay duoc ca khi Nhip Ngay da hong.
taskkill /im NhipNgay.exe /f >nul 2>&1
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0Khoi-phuc-Windows.ps1"
if /i not "%~1"=="im-lang" pause
