
## A39 主题三态与跟随系统 · 未通过

- ❌ 切到深色 — 11-29 13:03:17.798 25539 25539 I MANAGER : 13:03:17 theme mode=DARK
- ✅ 深色已落盘 — <?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <string name="mode">DARK</string>
</map>

- ✅ 重启后仍是深色 — 启动日志
- ❌ 切到浅色 — 11-29 13:03:46.447 25714 25714 I MANAGER : 13:03:46 theme mode=LIGHT
- ✅ 切到跟随系统 — 11-29 13:04:09.616 25714 25714 I MANAGER : 13:04:09 theme mode=SYSTEM
- ❌ 系统深色时跟随 — 超时
- ❌ 系统浅色时跟随 — 超时

## A39 主题三态与跟随系统 · 通过

- ✅ 切到深色 — 11-29 13:07:21.910 26007 26007 I MANAGER : 13:07:21 theme mode=DARK
- ✅ 深色已落盘 — <?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <string name="mode">DARK</string>
</map>

- ✅ 重启后仍是深色 — 启动日志
- ✅ 切到浅色 — 11-29 13:07:30.082 26008 26008 I MANAGER : 13:07:30 theme mode=LIGHT
- ✅ 切到跟随系统 — 11-29 13:07:33.922 26008 26008 I MANAGER : 13:07:33 theme mode=SYSTEM
- ✅ 系统深色时跟随 — 11-29 13:07:34.424 26008 26008 I MANAGER : 13:07:34 theme dark=true
- ✅ 系统浅色时跟随 — 11-29 13:07:36.522 26008 26008 I MANAGER : 13:07:36 theme dark=false
