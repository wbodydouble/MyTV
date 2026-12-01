# MyTV — лаунчер для HI VHIX-55U169MSY (этап 1)

Пакет: com.mytv.launcher. Сборка: GitHub Actions (вкладка Actions -> Build APK -> Artifacts -> MyTV-apk).

Установка (cmd, из папки platform-tools):
    adb connect 192.168.0.144:5555
    adb install -r C:\Users\root\Downloads\app-debug.apk
    adb shell am start -n com.mytv.launcher/.MainActivity

Назначить главным:
    adb shell cmd package set-home-activity com.mytv.launcher/.MainActivity

Откат на заводской экран:
    adb shell cmd package set-home-activity com.yandex.tv.home/.HomeActivity

Откат на FLauncher:
    adb shell cmd package set-home-activity me.efesser.flauncher/.MainActivity
