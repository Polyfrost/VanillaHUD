"""Checks a running dev client over MMCP: Edit HUD must draw every HUD, with and without a world.

usage: check-hud-previews.py <mmcp url> <screenshot dir>
"""
import base64
import json
import os
import sys
import time
import urllib.request

URL, SHOTS = sys.argv[1:3]
START_TIMEOUT = 900
DRAW_TIMEOUT = 30
OVERLAY_TIMEOUT = 120

HUDS = "org.polyfrost.vanillahud.hud.Huds.INSTANCE.getAll()"
DRAWS = "org.polyfrost.vanillahud.render.HudCapture.INSTANCE.layer(%s[%d].getClass()).shown.size()"
TAB_LIST = "org.polyfrost.vanillahud.hud.Huds.INSTANCE.getTabList()"
DISPLAY = "org.polyfrost.oneconfig.api.platform.v1.Platform.screen().display(%s)"
OPEN_EDITOR = DISPLAY % "org.polyfrost.oneconfig.internal.ui.compose.impls.HudEditorUIScreen.open(false)"


def post(payload, session=None):
    headers = {"Content-Type": "application/json", "Accept": "application/json, text/event-stream"}
    if session:
        headers["Mcp-Session-Id"] = session
    request = urllib.request.Request(URL, json.dumps({"jsonrpc": "2.0", **payload}).encode(), headers)
    with urllib.request.urlopen(request, timeout=180) as response:
        body = response.read().decode()
        session = response.headers.get("Mcp-Session-Id") or session
    events = [line[5:] for line in body.splitlines() if line.startswith("data:")]
    body = events[-1] if events else body
    return session, json.loads(body) if body.strip() else None


def connect():
    deadline = time.time() + START_TIMEOUT
    while True:
        try:
            session, _ = post({"id": 1, "method": "initialize", "params": {
                "protocolVersion": "2025-06-18", "capabilities": {},
                "clientInfo": {"name": "check-hud-previews", "version": "1"},
            }})
            post({"method": "notifications/initialized"}, session)
            return session
        except OSError:
            if time.time() > deadline:
                raise
            time.sleep(2)


def call(tool, **arguments):
    _, response = post({"id": 2, "method": "tools/call", "params": {"name": tool, "arguments": arguments}}, session)
    if "result" not in response or response["result"].get("isError"):
        sys.exit(f"{tool} {arguments} failed: {response}")
    return response["result"]["content"]


def evaluate(code):
    return json.loads(call("eval", code=code)[0]["text"]).get("value")


def screenshot(name):
    for item in call("screenshot"):
        if item["type"] == "image":
            with open(os.path.join(SHOTS, name + ".png"), "wb") as file:
                file.write(base64.b64decode(item["data"]))


def draws():
    return {name: evaluate(DRAWS % (HUDS, i)) for i, name in enumerate(names)}


def wait_for_loading_overlay():
    # a first launch reloads resources a second time at the title screen, which covers the editor
    if version == "1.8.9":
        return
    overlay = "mc.getOverlay()" if version.startswith(("1.21", "26.1")) else "mc.gui.overlay()"
    deadline = time.time() + OVERLAY_TIMEOUT
    while json.loads(call("eval", code=overlay)[0]["text"])["type"] != "null":
        if time.time() > deadline:
            sys.exit("the loading overlay never closed")
        time.sleep(0.5)


def expect(name, wrong):
    """Waits until no HUD is wrong, since the editor and item models take a few frames to load."""
    wait_for_loading_overlay()
    deadline = time.time() + DRAW_TIMEOUT
    while bad := [hud for hud, count in draws().items() if wrong(count)]:
        if time.time() > deadline:
            break
        time.sleep(1)
    screenshot(name)
    print(f"{'FAIL' if bad else 'ok'}: {name}", *bad)
    failures.extend(bad)


def open_editor():
    evaluate(OPEN_EDITOR)
    # a first launch can put its own screen over the editor
    time.sleep(3)
    evaluate(OPEN_EDITOR)
    # the tab list only shows a placeholder until it is held
    evaluate(TAB_LIST + ".onEditorDragStart()")


def close_editor():
    evaluate(TAB_LIST + ".onEditorDragEnd()")
    # not the escape key, which the loading overlay swallows
    evaluate(DISPLAY % "null")


failures = []
os.makedirs(SHOTS, exist_ok=True)
session = connect()
call("wait_for", condition="screen", pattern="Title|Accessibility", timeout_ms=120000)
version = json.loads(call("game_info")[0]["text"])["minecraft"]
names = [evaluate(f"{HUDS}[{i}].getClass().getSimpleName()") for i in range(evaluate(f"{HUDS}.length"))]

open_editor()
expect("editor-without-world", lambda count: count == 0)
close_editor()
expect("closed-without-world", lambda count: count != 0)
# without heads, vanilla can go on to ask the missing connection if it is encrypted
evaluate(TAB_LIST + ".setShowHead(false)")
open_editor()
expect("editor-without-world-or-heads", lambda count: count == 0)
close_editor()
evaluate(TAB_LIST + ".setShowHead(true)")
call("world_create")
open_editor()
expect("editor-in-world", lambda count: count == 0)
close_editor()
call("world_leave")
call("game_quit")
sys.exit(1 if failures else 0)
