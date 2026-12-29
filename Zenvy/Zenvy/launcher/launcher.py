import json, os, shutil, sys, threading, urllib.parse, urllib.request
import tkinter as tk
from pathlib import Path

MC, LOADER = "1.21.4", "0.16.10"
HERE = Path(__file__).resolve().parent
if sys.platform == "win32":
    ROOT = Path(os.environ["APPDATA"]) / ".minecraft"
elif sys.platform == "darwin":
    ROOT = Path.home() / "Library/Application Support/minecraft"
else:
    ROOT = Path.home() / ".minecraft"

def get(url):
    req = urllib.request.Request(url, headers={"User-Agent": "ZenvyLauncher/1.0"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return r.read()

def install(status):
    profiles = [p for p in (ROOT / "launcher_profiles.json", ROOT / "launcher_profiles_microsoft_store.json") if p.exists()]
    if not profiles:
        raise RuntimeError("Сначала один раз запусти официальный лаунчер Minecraft")
    jars = [j for j in (HERE.parent / "mod/build/libs").glob("zenvy-*.jar") if "sources" not in j.name]
    jars += list(HERE.glob("zenvy-*.jar"))
    if not jars:
        raise RuntimeError("Не найден jar мода: сначала собери его")

    status("Ставлю Fabric...")
    data = get(f"https://meta.fabricmc.net/v2/versions/loader/{MC}/{LOADER}/profile/json")
    vid = json.loads(data)["id"]
    (ROOT / "versions" / vid).mkdir(parents=True, exist_ok=True)
    (ROOT / "versions" / vid / f"{vid}.json").write_bytes(data)

    status("Качаю Fabric API...")
    mods = ROOT / "zenvy" / "mods"
    mods.mkdir(parents=True, exist_ok=True)
    query = urllib.parse.urlencode({"game_versions": json.dumps([MC]), "loaders": '["fabric"]'})
    files = json.loads(get(f"https://api.modrinth.com/v2/project/fabric-api/version?{query}"))[0]["files"]
    api = next((f for f in files if f["primary"]), files[0])
    for old in list(mods.glob("fabric-api-*.jar")) + list(mods.glob("zenvy-*.jar")):
        old.unlink()
    (mods / api["filename"]).write_bytes(get(api["url"]))
    shutil.copy(jars[0], mods)

    status("Создаю профиль...")
    for path in profiles:
        shutil.copy(path, path.with_suffix(".json.bak"))
        cfg = json.loads(path.read_text(encoding="utf-8"))
        cfg.setdefault("profiles", {})["zenvy"] = {
            "name": "Zenvy Client", "type": "custom", "icon": "Diamond_Block",
            "lastVersionId": vid, "gameDir": str(ROOT / "zenvy"),
        }
        path.write_text(json.dumps(cfg, indent=2), encoding="utf-8")
    status("Готово! Открой лаунчер Minecraft\nи выбери профиль Zenvy Client")

def main():
    app = tk.Tk()
    app.title("Zenvy Launcher")
    app.geometry("420x300")
    app.configure(bg="#101018")
    tk.Label(app, text="Z", font=("Segoe UI", 40, "bold"), bg="#8b5cf6", fg="white", width=2).pack(pady=(24, 8))
    tk.Label(app, text="Zenvy Client · 1.21.4", font=("Segoe UI", 14), bg="#101018", fg="white").pack()
    info = tk.Label(app, text="Закрой лаунчер Minecraft перед установкой", bg="#101018", fg="#aaaacc", wraplength=390)

    def status(text):
        app.after(0, lambda: info.config(text=text))

    def work():
        try:
            install(status)
        except Exception as e:
            status(f"Ошибка: {e}")
        app.after(0, lambda: button.config(state="normal"))

    def start():
        button.config(state="disabled")
        threading.Thread(target=work, daemon=True).start()

    button = tk.Button(app, text="УСТАНОВИТЬ", command=start, bg="#8b5cf6", fg="white", relief="flat", font=("Segoe UI", 12, "bold"), padx=30, pady=6)
    button.pack(pady=16)
    info.pack()
    app.mainloop()

if __name__ == "__main__":
    main()
