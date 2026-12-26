#!/usr/bin/env python3
"""Plays Time Control in a real Minecraft client: runs commands, gives and uses items.

    python3 e2e/run.py --minecraft 26.4.1 --jar build/libs

See e2e/README.md for the requirements.
"""
import argparse
import os
import pathlib
import re
import shutil
import time

from launcher import Launcher, fabric_api
from screen import Font, Screen, WIDTH, HEIGHT

HOST = "E2EHost"


def check(what, actual, expected):
    if actual != expected:
        raise AssertionError(f"{what}: expected {expected!r}, got {actual!r}")
    print(f"  ok  {what}", flush=True)


class Host:
    def __init__(self, launcher, screen, minecraft):
        self.launcher, self.screen, self.minecraft = launcher, screen, minecraft
        self.directory = launcher.work / "players" / HOST
        self.game = None

    def start(self):
        self.game = self.launcher.launch(HOST, "fabric", self.minecraft)
        self.screen.wait("Singleplayer", timeout=300, process=self.game.process)
        time.sleep(3)  # the title screen fades in and ignores clicks at first
        self.screen.focus()
        self.screen.click_text("Singleplayer")

    def joined(self):
        self.game.wait_for(f"{HOST} joined the game", 180)
        time.sleep(5)

    def create_world(self):
        screen = self.screen
        # Without worlds, newer versions skip the world list.
        if screen.wait("Select World", "World Name")[0] == "Select World":
            screen.click_text("Create New World")
            screen.wait("Game Mode: Survival")
        for _ in range(3):
            if screen.find("Game Mode: Creative"):
                break
            screen.click_text("Game Mode: Survival", "Game Mode: Hardcore")
        screen.wait("Game Mode: Creative")
        # Commands need cheats enabled in the singleplayer world.
        if screen.find("Allow Commands: OFF"):
            screen.click_text("Allow Commands: OFF")
            screen.wait("Allow Commands: ON")
        screen.click_text("Create New World", last=True)
        self.joined()

    def command(self, text, expected=None):
        screen = self.screen
        if screen.find("Friends List"):
            screen.key("Escape")
        screen.key("slash")
        time.sleep(1.0)  # let the chat screen open before typing
        screen._xdotool("type", "--clearmodifiers", "--delay", 35, text)
        time.sleep(0.2)
        before = len(self.game.log())
        screen.key("Return")
        if expected is not None:
            self.wait_log(f"[CHAT] {expected}", before, timeout=15)
            print(f"  ok  command: {text} -> {expected}", flush=True)

    def wait_log(self, text, start=0, timeout=15):
        end = time.monotonic() + timeout
        while time.monotonic() < end:
            if self.game.process.poll() is not None:
                raise AssertionError(f"game exited with {self.game.process.returncode} waiting for {text!r}")
            if text in self.game.log()[start:]:
                return
            time.sleep(0.2)
        self.screen.shot("missing-log")
        raise AssertionError(f"{text!r} did not appear in the game log within {timeout}s")

    def wait_log_regex(self, pattern, start=0, timeout=15):
        end = time.monotonic() + timeout
        while time.monotonic() < end:
            if self.game.process.poll() is not None:
                raise AssertionError(f"game exited with {self.game.process.returncode} waiting for {pattern!r}")
            match = re.search(pattern, self.game.log()[start:])
            if match:
                return match
            time.sleep(0.2)
        self.screen.shot("missing-log")
        raise AssertionError(f"{pattern!r} did not appear in the game log within {timeout}s")

    def gametime(self):
        screen = self.screen
        if screen.find("Friends List"):
            screen.key("Escape")
        before = len(self.game.log())
        screen.key("slash")
        time.sleep(1.0)
        screen._xdotool("type", "--clearmodifiers", "--delay", 35, "time query gametime")
        time.sleep(0.2)
        screen.key("Return")
        match = self.wait_log_regex(r"\[CHAT\] The game time is (\d+) tick\(s\)", before)
        return int(match.group(1))

    def time_advance(self, seconds=2):
        before = self.gametime()
        time.sleep(seconds)
        return self.gametime() - before

    def use_held_item(self):
        screen = self.screen
        screen.focus()
        screen._xdotool("click", "3")
        time.sleep(0.5)

    def wait_absent(self, text, timeout=10):
        end = time.monotonic() + timeout
        while time.monotonic() < end:
            if not self.screen.find(text):
                return
            time.sleep(0.4)
        self.screen.shot("still-visible")
        raise AssertionError(f"{text!r} stayed on screen for {timeout}s")


def scenario(host, screen):
    print("A new creative world has command access", flush=True)
    host.start()
    host.create_world()
    screen.shot("world")

    print("Commands change the time rate", flush=True)
    host.command("timecontrol accelerate", "Time rate is now 150%")
    host.command("timecontrol accelerate", "Time rate is now 200%")
    host.command("timecontrol decelerate", "Time rate is now 150%")
    host.command("timecontrol decelerate", "Time rate is now 100%")
    host.command("timecontrol decelerate", "Time rate is now 50%")
    host.command("timecontrol decelerate", "Time rate is now 25%")
    host.command("timecontrol accelerate", "Time rate is now 50%")
    host.command("timecontrol set 0.03125", "Time rate is now 3.125%")
    host.command("timecontrol set 8", "Time rate is now 800%")
    host.command("timecontrol set 1", "Time rate is now 100%")
    normal_advance = host.time_advance()
    host.command("timecontrol set 8", "Time rate is now 800%")
    fast_advance = host.time_advance()
    if fast_advance <= normal_advance * 2:
        raise AssertionError(f"800% advanced {fast_advance} ticks, 100% advanced {normal_advance} ticks")
    print(f"  ok  time runs faster: {normal_advance} ticks at 100%, {fast_advance} ticks at 800%", flush=True)
    host.command("timecontrol set 1", "Time rate is now 100%")
    screen.shot("commands")

    print("The Time Stopper command and overlay work", flush=True)
    host.command("timecontrol stop", "Time rate is now 100% (stopped)")
    host.command("give @s timecontrol:accelerator")
    screen.key("1")
    screen.wait("Time rate: 100% (stopped)", timeout=15)
    print("  ok  holding an item shows the stopped overlay", flush=True)

    print("Items change the time rate and toggle stopping", flush=True)
    host.use_held_item()
    screen.wait("Time rate: 150% (stopped)", timeout=15)
    print("  ok  using the accelerator changes the time rate", flush=True)

    host.command("give @s timecontrol:stopper")
    screen.key("2")
    screen.wait("Time rate: 150% (stopped)", timeout=15)
    host.use_held_item()
    host.wait_absent("Time rate: 150% (stopped)")
    screen.wait("Time rate: 150%", timeout=15)
    print("  ok  using the stopper resumes time", flush=True)

    host.use_held_item()
    screen.wait("Time rate: 150% (stopped)", timeout=15)
    print("  ok  using the stopper stops time again", flush=True)
    frozen = host.time_advance()
    check("game time is frozen while stopped", frozen, 0)
    host.use_held_item()
    host.wait_absent("Time rate: 150% (stopped)")
    screen.wait("Time rate: 150%", timeout=15)
    resumed = host.time_advance()
    if resumed <= 0:
        raise AssertionError("game time did not advance after resuming")
    print(f"  ok  game time advances after resuming ({resumed} ticks)", flush=True)

    host.command("give @s timecontrol:decelerator")
    screen.key("3")
    screen.wait("Time rate: 150%", timeout=15)
    host.use_held_item()
    screen.wait("Time rate: 100%", timeout=15)
    print("  ok  using the decelerator changes the time rate", flush=True)
    host.use_held_item()
    screen.wait("Time rate: 50%", timeout=15)
    host.command("timecontrol set 1", "Time rate is now 100%")
    screen.key("2")
    screen.wait("Time rate: 100%", timeout=15)
    host.use_held_item()
    screen.wait("Time rate: 100% (stopped)", timeout=15)
    screen.shot("items")

    print("The stopped state follows further rate changes", flush=True)
    host.command("timecontrol set 2", "Time rate is now 200% (stopped)")
    screen.wait("Time rate: 200% (stopped)", timeout=15)
    print("  ok  the overlay keeps the stopped marker", flush=True)
    host.command("timecontrol stop", "Time rate is now 200%")
    screen.key("1")
    screen.wait("Time rate: 200%", timeout=15)
    host.wait_absent("(stopped)")
    print("  ok  the command resumes time", flush=True)
    screen.shot("final")


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--minecraft", required=True)
    parser.add_argument("--jar", required=True, type=pathlib.Path, help="the mod jar, or a directory with one jar")
    parser.add_argument("--work", type=pathlib.Path, default=pathlib.Path("build/e2e"), help="downloads, logs and screenshots")
    parser.add_argument("--java", default="java", help="Java 25 or newer for HeadlessMC")
    parser.add_argument("--game-java", action="append", default=[], help="a Java home the game may use, repeatable")
    args = parser.parse_args()

    jars = [args.jar] if args.jar.is_file() else [
        jar for jar in args.jar.glob("timecontrol-*.jar") if not jar.name.endswith("-sources.jar")
    ]
    matching = [jar for jar in jars if jar.name.endswith(f"+{args.minecraft}.jar")]
    if matching:
        jars = matching
    if len(jars) != 1:
        parser.error(f"expected one timecontrol jar in {args.jar}, found {[jar.name for jar in jars]}")
    work = args.work.resolve()
    shots = work / "screenshots" / f"fabric-{args.minecraft}"
    shutil.rmtree(shots, ignore_errors=True)
    # GitHub's runners list their JDKs as JAVA_HOME_17_X64 and so on.
    javas = args.game_java + [home for name, home in os.environ.items() if name.startswith("JAVA_HOME_")]

    print(f"fabric {args.minecraft} with {jars[0].name}", flush=True)
    screen = Screen(shots)
    host = None
    try:
        launcher = Launcher(work, screen.env, args.java, javas)
        mods = [jars[0].resolve(), fabric_api(args.minecraft, work / "downloads")]
        launcher.add_player(HOST, mods)
        launcher.install(HOST, "fabric", args.minecraft)
        screen.font = Font(launcher.client_jar(args.minecraft))
        host = Host(launcher, screen, args.minecraft)
        scenario(host, screen)
        print("passed", flush=True)
    except BaseException:
        screen.shot("failure")
        raise
    finally:
        if host and host.game:
            host.game.stop()
        screen.close()


if __name__ == "__main__":
    main()
