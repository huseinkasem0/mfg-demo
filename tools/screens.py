"""Walks through the demo on an Android emulator and saves a picture of every screen."""
import pathlib
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

OUT = pathlib.Path("screens")
OUT.mkdir(exist_ok=True)
problems = []


def adb(*args, binary=False):
    result = subprocess.run(["adb", *args], capture_output=True, timeout=90)
    return result.stdout if binary else result.stdout.decode("utf-8", "replace")


def nodes():
    for _ in range(6):
        adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
        text = adb("exec-out", "cat", "/sdcard/ui.xml")
        try:
            return list(ET.fromstring(text).iter("node"))
        except ET.ParseError:
            time.sleep(1)
    return []


def bounds(label, last=False, exact=False):
    """The first or last node whose text or description contains the label."""
    def fits(text):
        return text == label if exact else label in text

    hits = [n for n in nodes() if fits(n.get("text", "")) or fits(n.get("content-desc", ""))]
    return tuple(map(int, re.findall(r"\d+", hits[-1 if last else 0].get("bounds")))) if hits else None


def find(label, last=False, exact=False):
    box = bounds(label, last, exact)
    return ((box[0] + box[2]) // 2, (box[1] + box[3]) // 2) if box else None


def tap(label, last=False, exact=False):
    for _ in range(5):
        point = find(label, last, exact)
        if point:
            adb("shell", "input", "tap", *map(str, point))
            time.sleep(1.5)
            return
        time.sleep(1)
    stop(f"not found: {label}")


def stop(problem):
    """Saves what is on the screen and gives up, since every later step would fail too."""
    problems.append(problem)
    shot("99-stopped")
    finish()


def finish():
    crash = adb("logcat", "-d", "-b", "crash")
    if "com.hk.mfgdemo" in crash:
        problems.append("crash:\n" + crash[-4000:])
    (OUT / "report.txt").write_text("\n".join(problems) or "no problems", encoding="utf-8")
    print("\n".join(problems) or "no problems")
    sys.exit(0)


def write(label, text, last=False):
    tap(label, last)
    adb("shell", "input", "text", text.replace(" ", "%s"))
    adb("shell", "input", "keyevent", "111")  # Escape hides the keyboard.
    time.sleep(1)


def keys(text):
    for key in text:
        tap(key, exact=True)


def slide(label="مرّر للتأكيد"):
    """Drags the thumb from the right, the way Arabic reads."""
    box = bounds(label)
    if not box:
        stop(f"not found: {label}")
    left, top, right, bottom = box
    y = (top + bottom) // 2
    adb("shell", "input", "swipe", str(right - 90), str(y), str(left + 40), str(y), "600")
    time.sleep(1.5)


def shot(name):
    time.sleep(1)
    (OUT / f"{name}.png").write_bytes(adb("exec-out", "screencap", "-p", binary=True))


def expect(label):
    for _ in range(6):
        if find(label):
            return
        time.sleep(1)
    problems.append(f"expected to see: {label}")


adb("install", "-r", sys.argv[1])
adb("logcat", "-c")
adb("shell", "am", "start", "-W", "-n", "com.hk.mfgdemo/.MainActivity")
time.sleep(6)

shot("01-login")
write("رقم الحساب أو البريد", "100234", last=True)
write("كلمة السر", "demo", last=True)
shot("02-login-filled")
tap("دخول", last=True)
expect("1,250.00")
shot("03-home")

adb("shell", "input", "swipe", "540", "1900", "540", "700", "500")
shot("03b-home-scrolled")
adb("shell", "input", "swipe", "540", "700", "540", "2000", "400")
time.sleep(1)

tap("إيداع")
shot("04-deposit-empty")
keys("100")
shot("05-deposit")
tap("حساب MT5")
shot("05b-accounts")
tap("حساب MT5", last=True)
tap("متابعة")
shot("05c-review")
slide()
expect("وصل طلبك")
shot("06-deposit-sent")
adb("shell", "input", "keyevent", "4")
shot("07-home-pending")
tap("الحركات", last=True)
shot("07b-history-pending")
tap("الرئيسية", last=True)
time.sleep(12)
expect("1,350")
shot("08-home-after-deposit")

tap("سحب", exact=True)
tap("50%")
shot("09-withdraw")
tap("متابعة")
shot("10-withdraw-review")
tap("رقم الموبايل على Whish", last=True)
adb("shell", "input", "text", "70000000")
shot("11-withdraw-phone")
slide()
expect("وصل طلبك")
shot("12-withdraw-sent")
tap("عرض الحركات")
tap("الرئيسية", last=True)

tap("تحويل", exact=True)
tap("اعكس الاتجاه")
tap("25%")
shot("13-internal")
tap("رجوع")

tap("لزبون", exact=True)
shot("14-client-pick")
tap("زبون تجريبي 2")
tap("25%")
tap("متابعة")
shot("15-client-review")
slide()
expect("تم التحويل")
tap("عرض الحركات")
tap("تحويل إلى")
shot("16-history")
tap("الرئيسية", last=True)

tap("إشعار", exact=True)
write("العنوان", "MFG Invest", last=True)
write("نص الإشعار", "New offer today", last=True)
tap("أرسل إلى")
shot("17-notice")
tap("رجوع")

tap("السوق", last=True)
shot("18-market-news")
settings = find("الإعدادات", last=True)
tap("الأسعار")
shot("19-market-prices")
# Prices keep moving, so the screen cannot be searched for labels. Use the place found before.
adb("shell", "input", "tap", *map(str, settings))
time.sleep(2)
shot("20-settings")
tap("ليلي")
shot("20b-settings-night")
tap("الرئيسية", last=True)
shot("20c-home-night")
tap("الإعدادات", last=True)
tap("English")
shot("21-settings-english")
tap("Home", last=True)
shot("22-home-english")
tap("Deposit")
shot("23-deposit-english")

finish()
