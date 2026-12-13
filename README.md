# Ui Tools

App Android terpisah (Kotlin + Jetpack Compose, offline) berisi generator UI fase 1:

Gradient, Mesh Gradient, Box Shadow, Border Radius, Glassmorphism,
Neumorphism, Clip-Path, Blob, Wave, Pattern, Color Picker/Converter,
Palette, Contrast Checker.

Setiap tool: preview langsung + slider/preset + output CSS & Kotlin Compose
yang bisa disalin. Ditulis dari nol (clean-room) berdasarkan studi referensi
ui-layouts/ui-tools, ToolsAid, Open Jellykit, CSS Toolkit, AllTools.

Package `com.tools.ui`, minSdk 26, targetSdk 34.
Build: GitHub Actions `gradle assembleRelease`, artefak
`ui-tools-release-unsigned`, ditandatangani keystore EC Muse Multi.
